import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AuthService } from '../services/auth.service';

@Component({
  imports: [DatePipe],
  template: `
    <h1 class="h3 mb-3">Accueil</h1>
    @if (auth.claims; as claims) {
      <div class="card card-body">
        <dl class="row mb-0">
          <dt class="col-sm-3">Utilisateur</dt>
          <dd class="col-sm-9">{{ claims['preferred_username'] }}</dd>
          <dt class="col-sm-3">Email</dt>
          <dd class="col-sm-9">{{ claims['email'] }}</dd>
          <dt class="col-sm-3">Rôles</dt>
          <dd class="col-sm-9">{{ auth.roles.join(', ') }}</dd>
          <dt class="col-sm-3">Jeton valable jusqu'à</dt>
          <dd class="col-sm-9">{{ claims.exp! * 1000 | date: 'HH:mm:ss' }}</dd>
        </dl>
      </div>
    } @else {
      <p>Connectez-vous pour consulter les commandes et les produits.</p>
    }
  `,
})
export class Home {
  protected auth = inject(AuthService);
}
