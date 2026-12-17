import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Order, Product } from '../models/ecom';

export const INVENTORY_URL = 'http://localhost:8087';
export const ORDERS_URL = 'http://localhost:8088';

@Injectable({ providedIn: 'root' })
export class EcomService {
  private http = inject(HttpClient);

  getProducts() {
    return this.http.get<Product[]>(`${INVENTORY_URL}/api/products`);
  }

  getOrders() {
    return this.http.get<Order[]>(`${ORDERS_URL}/api/orders`);
  }

  getOrder(id: string) {
    return this.http.get<Order>(`${ORDERS_URL}/api/orders/${id}`);
  }
}
