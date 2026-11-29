import { Routes } from '@angular/router';
import { clientGuard } from './core/client.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/service-search-page.component').then(module => module.ServiceSearchPageComponent)
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/auth-page.component').then(module => module.AuthPageComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/auth-page.component').then(module => module.AuthPageComponent)
  },
  {
    path: 'services/:serviceId',
    loadComponent: () => import('./pages/service-detail-page.component').then(module => module.ServiceDetailPageComponent)
  },
  {
    path: 'bookings',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/appointments-page.component').then(module => module.AppointmentsPageComponent)
  },
  {
    path: 'notifications',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/notifications-page.component').then(module => module.NotificationsPageComponent)
  },
  {
    path: 'profile',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/profile-page.component').then(module => module.ProfilePageComponent)
  },
  {
    path: 'chatbot',
    loadComponent: () => import('./pages/chatbot-page.component').then(module => module.ChatbotPageComponent)
  },
  {
    path: 'reset-password',
    loadComponent: () => import('./pages/reset-password-page.component').then(module => module.ResetPasswordPageComponent)
  },
  { path: '**', redirectTo: '' }
];
