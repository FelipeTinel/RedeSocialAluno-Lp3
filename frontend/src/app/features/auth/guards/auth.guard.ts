import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

// protege rotas que exigem login
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // libera acesso se autenticado
  if (authService.isAuthenticated()) {
    return true;
  }

  // redireciona para tela de login
  return router.createUrlTree(['/login']);
};
