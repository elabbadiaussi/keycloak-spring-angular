import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Order, STATE_LABELS } from '../models/ecom';
import { EcomService } from '../services/ecom.service';

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink],
  template: `
    @if (error()) {
      <div class="alert alert-danger">Impossible de charger la commande.</div>
    }
    @if (order(); as order) {
      <h1 class="h3 mb-1">Commande n° {{ order.id }}</h1>
      <p class="text-secondary">{{ order.date | date: 'dd/MM/yyyy' }}, {{ labels[order.state] }}</p>
      <div class="card table-responsive mb-3">
        <table class="table mb-0">
          <thead>
            <tr><th>Produit</th><th class="text-end">Prix</th><th class="text-end">Quantité</th><th class="text-end">Montant</th></tr>
          </thead>
          <tbody>
            @for (item of order.items; track item.product.id) {
              <tr>
                <td>{{ item.product.name }}</td>
                <td class="text-end">{{ item.price | number: '1.2-2' }}</td>
                <td class="text-end">{{ item.quantity }}</td>
                <td class="text-end">{{ item.price * item.quantity | number: '1.2-2' }}</td>
              </tr>
            }
          </tbody>
          <tfoot>
            <tr><th colspan="3">Total</th><th class="text-end">{{ order.total | number: '1.2-2' }}</th></tr>
          </tfoot>
        </table>
      </div>
    }
    <a routerLink="/orders">Retour aux commandes</a>
  `,
})
export class OrderDetails implements OnInit {
  private ecom = inject(EcomService);
  /** Identifiant lu dans l'adresse de la page. */
  readonly id = input.required<string>();
  protected readonly labels = STATE_LABELS;
  protected order = signal<Order | null>(null);
  protected error = signal(false);

  ngOnInit() {
    this.ecom
      .getOrder(this.id())
      .subscribe({ next: (order) => this.order.set(order), error: () => this.error.set(true) });
  }
}
