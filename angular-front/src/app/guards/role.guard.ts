import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Role } from '../services/auth.service';

/** Envoie vers Keycloak si personne n'est connecté, vers la page de refus si le rôle manque. */
export const roleGuard =
  (role: Role): CanActivateFn =>
  async (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.isLoggedIn) {
      await auth.login(state.url);
      return false;
    }
    return auth.hasRole(role) || router.parseUrl('/forbidden');
  };
