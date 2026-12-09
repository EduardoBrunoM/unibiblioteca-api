import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { ErroResposta } from '../../../core/models/common.models';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly senhaVisivel = signal<boolean>(false);
  readonly autenticando = signal<boolean>(false);
  readonly erroAutenticacao = signal<string | null>(null);
  readonly exibirAjudaSenha = signal<boolean>(false);

  readonly formularioLogin = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.minLength(3)]],
    senha: ['', [Validators.required, Validators.minLength(3)]]
  });

  alternarVisibilidadeSenha(): void {
    this.senhaVisivel.update((atual) => !atual);
  }

  alternarAjudaRecuperacao(): void {
    this.exibirAjudaSenha.update((atual) => !atual);
  }

  campoInvalido(nomeCampo: 'email' | 'senha'): boolean {
    const controle = this.formularioLogin.controls[nomeCampo];
    return controle.invalid && (controle.touched || controle.dirty);
  }

  submeterLogin(): void {
    if (this.formularioLogin.invalid || this.autenticando()) {
      this.formularioLogin.markAllAsTouched();
      return;
    }

    this.erroAutenticacao.set(null);
    this.autenticando.set(true);

    const { email, senha } = this.formularioLogin.getRawValue();

    this.authService
      .login({ email, senha })
      .pipe(finalize(() => this.autenticando.set(false)))
      .subscribe({
        next: () => {
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          const destino =
            returnUrl && returnUrl.startsWith('/') && !returnUrl.startsWith('/login')
              ? returnUrl
              : this.authService.rotaInicialPorPerfil();
          void this.router.navigateByUrl(destino);
        },
        error: (erroHttp: HttpErrorResponse) => {
          this.formularioLogin.controls.senha.reset('');
          this.erroAutenticacao.set(this.extrairMensagemErroLogin(erroHttp));
        }
      });
  }

  private extrairMensagemErroLogin(erroHttp: HttpErrorResponse): string {
    const corpo = erroHttp.error as Partial<ErroResposta> | null;

    if (erroHttp.status === 0) {
      return 'Não foi possível conectar à API da UniBiblioteca (http://localhost:8081). Verifique se o servidor Spring Boot está em execução.';
    }

    if (erroHttp.status === 401) {
      return corpo?.mensagem || 'Matrícula/e-mail ou senha inválidos. Confira suas credenciais e tente novamente.';
    }

    if (erroHttp.status === 400) {
      if (corpo?.camposInvalidos && corpo.camposInvalidos.length > 0) {
        return corpo.camposInvalidos.map((c) => c.mensagem).join(' ');
      }
      return corpo?.mensagem || 'Preencha corretamente sua matrícula/e-mail e senha.';
    }

    return corpo?.mensagem || 'Ocorreu uma falha inesperada ao realizar a autenticação.';
  }
}
