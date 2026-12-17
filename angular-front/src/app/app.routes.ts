import { Routes } from '@angular/router';
import { roleGuard } from './guards/role.guard';
import { Forbidden } from './pages/forbidden';
import { Home } from './pages/home';
import { OrderDetails } from './pages/order-details';
import { Orders } from './pages/orders';
import { Products } from './pages/products';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: Home },
  { path: 'products', component: Products, canActivate: [roleGuard('ADMIN')] },
  { path: 'orders', component: Orders, canActivate: [roleGuard('USER')] },
  { path: 'orders/:id', component: OrderDetails, canActivate: [roleGuard('USER')] },
  { path: 'forbidden', component: Forbidden },
];
