import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { INVENTORY_URL, ORDERS_URL } from '../services/ecom.service';

/** Le jeton n'est envoyé qu'aux deux microservices. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(INVENTORY_URL) && !req.url.startsWith(ORDERS_URL)) {
    return next(req);
  }
  return from(inject(AuthService).getToken()).pipe(
    switchMap((token) => next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }))),
  );
};
