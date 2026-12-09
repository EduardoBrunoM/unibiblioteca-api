import {
  Directive,
  TemplateRef,
  ViewContainerRef,
  effect,
  inject,
  input
} from '@angular/core';
import { RoleUsuario } from '../../core/models/auth.models';
import { AuthService } from '../../core/services/auth.service';

@Directive({
  selector: '[appHasRole]',
  standalone: true
})
export class HasRoleDirective {
  private readonly templateRef = inject(TemplateRef<unknown>);
  private readonly viewContainer = inject(ViewContainerRef);
  private readonly authService = inject(AuthService);

  readonly appHasRole = input.required<readonly RoleUsuario[]>();
  private renderizado = false;

  constructor() {
    effect(() => {
      const rolesPermitidas = this.appHasRole();
      const autorizado = this.authService.possuiAlgumaRole(rolesPermitidas);

      if (autorizado && !this.renderizado) {
        this.viewContainer.createEmbeddedView(this.templateRef);
        this.renderizado = true;
      } else if (!autorizado && this.renderizado) {
        this.viewContainer.clear();
        this.renderizado = false;
      }
    });
  }
}
