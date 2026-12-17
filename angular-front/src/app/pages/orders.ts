import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Order, STATE_LABELS } from '../models/ecom';
import { EcomService } from '../services/ecom.service';

@Component({
  imports: [DatePipe, DecimalPipe, RouterLink],
  template: `
    <h1 class="h3 mb-3">Commandes</h1>
    @if (error()) {
      <div class="alert alert-danger">Impossible de charger les commandes.</div>
    }
    @if (orders(); as list) {
      <div class="card table-responsive">
        <table class="table mb-0">
          <thead>
            <tr><th>N°</th><th>Date</th><th>État</th><th class="text-end">Total</th><th></th></tr>
          </thead>
          <tbody>
            @for (order of list; track order.id) {
              <tr>
                <td>{{ order.id }}</td>
                <td>{{ order.date | date: 'dd/MM/yyyy' }}</td>
                <td>{{ labels[order.state] }}</td>
                <td class="text-end">{{ order.total | number: '1.2-2' }}</td>
                <td class="text-end"><a [routerLink]="['/orders', order.id]">Détails</a></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Orders {
  protected readonly labels = STATE_LABELS;
  protected orders = signal<Order[] | null>(null);
  protected error = signal(false);

  constructor() {
    inject(EcomService)
      .getOrders()
      .subscribe({ next: (orders) => this.orders.set(orders), error: () => this.error.set(true) });
  }
}
