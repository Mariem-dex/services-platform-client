import { Routes } from '@angular/router';
import { clientGuard } from './core/client.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/home-page.component').then(module => module.HomePageComponent)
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
    path: 'dashboard',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/client-dashboard-page.component').then(module => module.ClientDashboardPageComponent)
  },
  {
    path: 'search',
    loadComponent: () => import('./pages/service-search-form-page.component').then(module => module.ServiceSearchFormPageComponent)
  },
  {
    path: 'search/results',
    loadComponent: () => import('./pages/service-search-page.component').then(module => module.ServiceSearchPageComponent)
  },
  {
    path: 'map',
    loadComponent: () => import('./pages/service-map-page.component').then(module => module.ServiceMapPageComponent)
  },
  {
    path: 'providers/:providerId',
    loadComponent: () => import('./pages/provider-detail-page.component').then(module => module.ProviderDetailPageComponent)
  },
  {
    path: 'services/:serviceId',
    loadComponent: () => import('./pages/service-detail-page.component').then(module => module.ServiceDetailPageComponent)
  },
  {
    path: 'bookings/new/:serviceId',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/booking-create-page.component').then(module => module.BookingCreatePageComponent)
  },
  {
    path: 'bookings',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/appointments-page.component').then(module => module.AppointmentsPageComponent)
  },
  {
    path: 'bookings/:appointmentId',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/appointment-detail-page.component').then(module => module.AppointmentDetailPageComponent)
  },
  {
    path: 'reviews',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/client-reviews-page.component').then(module => module.ClientReviewsPageComponent)
  },
  {
    path: 'reviews/new/:appointmentId',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/review-create-page.component').then(module => module.ReviewCreatePageComponent)
  },
  {
    path: 'report/:targetType/:targetId',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/report-page.component').then(module => module.ReportPageComponent)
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
    path: 'profile/edit',
    canActivate: [clientGuard],
    loadComponent: () => import('./pages/profile-edit-page.component').then(module => module.ProfileEditPageComponent)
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
