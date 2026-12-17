import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

export type Role = 'USER' | 'ADMIN';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak({
    url: 'http://localhost:8085',
    realm: 'bdcc-realm',
    clientId: 'ecom-client-ang',
  });

  /** check-sso : reprend la session Keycloak si elle existe, sans obliger à se connecter. */
  init() {
    return this.keycloak.init({
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });
  }

  get isLoggedIn(): boolean {
    return !!this.keycloak.authenticated;
  }

  get claims() {
    return this.keycloak.tokenParsed;
  }

  get roles(): string[] {
    return this.claims?.realm_access?.roles ?? [];
  }

  /** Sert seulement à l'affichage : les droits sont vérifiés par les microservices. */
  hasRole(role: Role) {
    return this.roles.includes(role);
  }

  login(path = '/') {
    return this.keycloak.login({ redirectUri: window.location.origin + path });
  }

  logout() {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }

  /** Jeton valable encore au moins 30 secondes, renouvelé avec le Refresh Token si besoin. */
  async getToken(): Promise<string> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.login(window.location.pathname);
    }
    return this.keycloak.token!;
  }
}
