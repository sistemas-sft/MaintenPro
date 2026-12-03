
import { Routes } from '@angular/router';

import { Mantenimientos } from './pages/mantenimientos/mantenimientos';
import { Inicio } from './pages/mantenimientos/inicio/inicio';
import { authGuard } from './core/guards/auth.guard';
import { Login } from './pages/login/login';

export const routes: Routes = [

  {
    path: 'login',
    component: Login
  },

  {
    path: '',
    redirectTo: 'inicio',
    pathMatch: 'full'
  },

  {
    path: 'inicio',
    component: Inicio,
    canActivate: [authGuard]
  },

  {
    path: 'mantenimientos',
    component: Mantenimientos,
    canActivate: [authGuard]
  },

  {
    path: '**',
    redirectTo: 'inicio'
  }

];
