import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import {
  JwtPayloadClaims,
  LoginRequest,
  RoleUsuario,
  SessaoUsuario,
  TokenResponse,
  UsuarioResponse
} from '../models/auth.models';

const CHAVE_STORAGE_AUTH = 'unibiblioteca.auth';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly sessaoSignal = signal<SessaoUsuario | null>(this.restaurarSessaoInicial());
  private readonly avisoPermissaoSignal = signal<string | null>(null);

  readonly sessao = this.sessaoSignal.asReadonly();
  readonly avisoPermissao = this.avisoPermissaoSignal.asReadonly();

  readonly estaAutenticado = computed<boolean>(() => {
    const atual = this.sessaoSignal();
    if (!atual || !atual.accessToken) {
      return false;
    }
    return Date.now() < atual.expiraEmEpochMs;
  });

  readonly perfilAtual = computed<RoleUsuario | null>(() => {
    return this.estaAutenticado() ? (this.sessaoSignal()?.perfil ?? null) : null;
  });

  readonly rotuloPerfilAtual = computed<string>(() => {
    switch (this.perfilAtual()) {
      case 'ROLE_ALUNO':
        return 'Aluno(a)';
      case 'ROLE_PROFESSOR':
        return 'Professor(a)';
      case 'ROLE_FUNCIONARIO':
        return 'Funcionário(a)';
      case 'ROLE_ADMIN':
        return 'Administrador(a)';
      default:
        return 'Visitante';
    }
  });

  readonly iniciaisUsuario = computed<string>(() => {
    const nome = this.sessaoSignal()?.nome?.trim();
    if (!nome) {
      return 'UB';
    }
    const partes = nome.split(/\s+/).filter(Boolean);
    if (partes.length === 1) {
      return partes[0].slice(0, 2).toUpperCase();
    }
    return `${partes[0][0]}${partes[partes.length - 1][0]}`.toUpperCase();
  });

  readonly primeiroNomeUsuario = computed<string>(() => {
    const nome = this.sessaoSignal()?.nome?.trim();
    if (!nome) {
      return 'Leitor';
    }
    return nome.split(/\s+/)[0];
  });

  login(credenciais: LoginRequest): Observable<TokenResponse> {
    const payload: LoginRequest = {
      email: credenciais.email.trim(),
      senha: credenciais.senha
    };

    return this.http.post<TokenResponse>('/api/auth/token', payload).pipe(
      tap((resposta) => {
        const sessaoNova = this.construirSessao(resposta);
        this.salvarSessao(sessaoNova);
        this.limparAvisoPermissao();
      })
    );
  }

  carregarPerfilAtual(): Observable<UsuarioResponse> {
    return this.http.get<UsuarioResponse>('/api/auth/me').pipe(
      tap((perfilRemoto) => {
        const atual = this.sessaoSignal();
        if (!atual) {
          return;
        }
        const enriquecida: SessaoUsuario = {
          ...atual,
          idUsuario: perfilRemoto.idUsuario,
          nome: perfilRemoto.nome,
          email: perfilRemoto.email,
          matricula: perfilRemoto.matricula,
          perfil: `ROLE_${perfilRemoto.tipoUsuario}` as RoleUsuario
        };
        this.salvarSessao(enriquecida);
      })
    );
  }

  obterAccessToken(): string | null {
    const atual = this.sessaoSignal();
    if (!atual) {
      return null;
    }
    if (Date.now() >= atual.expiraEmEpochMs) {
      this.encerrarSessaoLocal();
      return null;
    }
    return atual.accessToken;
  }

  possuiRole(role: RoleUsuario): boolean {
    return this.perfilAtual() === role;
  }

  possuiAlgumaRole(rolesPermitidas: readonly RoleUsuario[]): boolean {
    const atual = this.perfilAtual();
    if (!atual) {
      return false;
    }
    return rolesPermitidas.includes(atual);
  }

  rotaInicialPorPerfil(_perfil: RoleUsuario | null = this.perfilAtual()): string {
    return '/inicio';
  }

  registrarAvisoPermissao(mensagem: string): void {
    this.avisoPermissaoSignal.set(mensagem);
  }

  limparAvisoPermissao(): void {
    this.avisoPermissaoSignal.set(null);
  }

  logout(redirecionarParaLogin = true): void {
    this.encerrarSessaoLocal();
    this.limparAvisoPermissao();
    if (redirecionarParaLogin) {
      void this.router.navigate(['/login']);
    }
  }

  private construirSessao(resposta: TokenResponse): SessaoUsuario {
    const claims = this.decodificarClaimsJwt(resposta.accessToken);
    const expiraEmEpochMs = claims?.exp
      ? claims.exp * 1000
      : Date.now() + Math.max(resposta.expiresIn || 3600, 60) * 1000;

    const perfilResolvido = this.normalizarRole(
      resposta.perfil ?? claims?.roles?.[0] ?? 'ROLE_ALUNO'
    );

    return {
      accessToken: resposta.accessToken,
      tokenType: resposta.tokenType || 'Bearer',
      expiraEmEpochMs,
      idUsuario: resposta.idUsuario ?? claims?.idUsuario ?? 0,
      nome: resposta.nome || claims?.nome || 'Usuário Acadêmico',
      email: claims?.sub ?? null,
      matricula: claims?.matricula ?? null,
      perfil: perfilResolvido
    };
  }

  private normalizarRole(valor: string): RoleUsuario {
    const limpo = valor.trim().toUpperCase();
    const comPrefixo = limpo.startsWith('ROLE_') ? limpo : `ROLE_${limpo}`;
    if (
      comPrefixo === 'ROLE_ADMIN' ||
      comPrefixo === 'ROLE_FUNCIONARIO' ||
      comPrefixo === 'ROLE_PROFESSOR' ||
      comPrefixo === 'ROLE_ALUNO'
    ) {
      return comPrefixo;
    }
    return 'ROLE_ALUNO';
  }

  private decodificarClaimsJwt(token: string): JwtPayloadClaims | null {
    try {
      const segmentos = token.split('.');
      if (segmentos.length < 2) {
        return null;
      }
      const base64Padrao = segmentos[1].replace(/-/g, '+').replace(/_/g, '/');
      const preenchido = base64Padrao.padEnd(
        base64Padrao.length + ((4 - (base64Padrao.length % 4)) % 4),
        '='
      );
      const binario = atob(preenchido);
      const bytes = Uint8Array.from(binario, (caractere) => caractere.charCodeAt(0));
      const jsonTexto = new TextDecoder('utf-8').decode(bytes);
      return JSON.parse(jsonTexto) as JwtPayloadClaims;
    } catch {
      return null;
    }
  }

  private salvarSessao(sessao: SessaoUsuario): void {
    this.sessaoSignal.set(sessao);
    try {
      globalThis.localStorage?.setItem(CHAVE_STORAGE_AUTH, JSON.stringify(sessao));
    } catch {
      // Ignora indisponibilidade de storage em ambientes restritos
    }
  }

  private encerrarSessaoLocal(): void {
    this.sessaoSignal.set(null);
    try {
      globalThis.localStorage?.removeItem(CHAVE_STORAGE_AUTH);
    } catch {
      // Ignora indisponibilidade de storage
    }
  }

  private restaurarSessaoInicial(): SessaoUsuario | null {
    try {
      const bruto = globalThis.localStorage?.getItem(CHAVE_STORAGE_AUTH);
      if (!bruto) {
        return null;
      }
      const restaurada = JSON.parse(bruto) as SessaoUsuario;
      if (!restaurada?.accessToken || Date.now() >= restaurada.expiraEmEpochMs) {
        globalThis.localStorage?.removeItem(CHAVE_STORAGE_AUTH);
        return null;
      }
      return restaurada;
    } catch {
      return null;
    }
  }
}
