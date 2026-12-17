import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Product } from '../models/ecom';
import { EcomService } from '../services/ecom.service';

@Component({
  imports: [DecimalPipe],
  template: `
    <h1 class="h3 mb-3">Produits</h1>
    @if (error()) {
      <div class="alert alert-danger">Impossible de charger les produits.</div>
    }
    @if (products(); as list) {
      <div class="card table-responsive">
        <table class="table mb-0">
          <thead>
            <tr><th>Id</th><th>Nom</th><th class="text-end">Prix</th><th class="text-end">Stock</th></tr>
          </thead>
          <tbody>
            @for (product of list; track product.id) {
              <tr>
                <td>{{ product.id }}</td>
                <td>{{ product.name }}</td>
                <td class="text-end">{{ product.price | number: '1.2-2' }}</td>
                <td class="text-end">{{ product.quantity }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Products {
  protected products = signal<Product[] | null>(null);
  protected error = signal(false);

  constructor() {
    inject(EcomService)
      .getProducts()
      .subscribe({ next: (products) => this.products.set(products), error: () => this.error.set(true) });
  }
}
