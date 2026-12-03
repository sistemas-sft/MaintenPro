
import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  const token = authService.getToken();

  const request = token
    ? req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      })
    : req;

  return next(request).pipe(

    catchError((error: HttpErrorResponse) => {

      // Error 401: sesión no válida o expirada
      if (error.status === 401) {

        authService.logout();

        if (!router.url.startsWith('/login')) {
          router.navigate(['/login']);
        }
      }

      // Error 403: usuario sin permisos
      if (error.status === 403) {
        console.warn(
          'Acceso denegado: no tienes permisos para realizar esta acción.'
        );
      }

      return throwError(() => error);
    })

  );
};