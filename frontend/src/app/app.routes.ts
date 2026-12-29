import { Routes } from '@angular/router';
import { authGuard } from './auth/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./auth/pages/login-page/login-page')
        .then(m => m.LoginPage),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./auth/pages/register-page/register-page')
        .then(m => m.RegisterPage),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./tasks/pages/tasks-page/tasks-page')
        .then(m => m.TasksPage),
  },
  {
    path: '**',
    redirectTo: '',
  },
];