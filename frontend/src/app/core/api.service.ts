import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { apiBaseUrl } from './app-config';
import {
  Appointment,
  ChatbotReply,
  ClientProfile,
  CurrentUser,
  NotificationItem,
  AuthResponse,
  ProviderSummary,
  Review,
  ReviewSubmission,
  ServiceCard
} from './models';

export interface ServiceSearch {
  category?: string;
  zone?: string;
  available?: boolean | null;
  minRating?: number | null;
  sort?: 'relevance' | 'rating' | 'proximity';
  latitude?: number | null;
  longitude?: number | null;
  availableOn?: string | null;
  providerId?: string | null;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = apiBaseUrl;

  searchServices(filters: ServiceSearch = {}): Observable<ServiceCard[]> {
    let params = new HttpParams();
    if (filters.category?.trim()) params = params.set('category', filters.category.trim());
    if (filters.zone?.trim()) params = params.set('zone', filters.zone.trim());
    if (filters.available !== null && filters.available !== undefined) {
      params = params.set('available', filters.available);
    }
    if (filters.minRating !== null && filters.minRating !== undefined) {
      params = params.set('minRating', filters.minRating);
    }
    if (filters.sort) params = params.set('sort', filters.sort);
    if (filters.latitude !== null && filters.latitude !== undefined) {
      params = params.set('latitude', filters.latitude);
    }
    if (filters.longitude !== null && filters.longitude !== undefined) {
      params = params.set('longitude', filters.longitude);
    }
    if (filters.availableOn?.trim()) params = params.set('availableOn', filters.availableOn.trim());
    if (filters.providerId?.trim()) params = params.set('providerId', filters.providerId.trim());
    return this.http.get<ServiceCard[]>(`${this.apiUrl}/services`, { params });
  }

  getService(serviceId: string): Observable<ServiceCard> {
    return this.http.get<ServiceCard>(`${this.apiUrl}/services/${encodeURIComponent(serviceId)}`);
  }

  getProvider(providerId: string): Observable<ProviderSummary> {
    return this.http.get<ProviderSummary>(`${this.apiUrl}/providers/${encodeURIComponent(providerId)}`);
  }

  getProviderReviews(providerId: string): Observable<Review[]> {
    return this.http.get<Review[]>(
      `${this.apiUrl}/reviews/provider/${encodeURIComponent(providerId)}`
    );
  }

  getCategories(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}/services/categories`);
  }

  login(identifier: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/auth/login`, { identifier, password });
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/logout`, {});
  }

  register(payload: {
    name: string;
    email: string | null;
    phone: string | null;
    password: string;
    accountType: 'CLIENT' | 'PROVIDER';
    address?: string;
    domain?: string;
    zone?: string;
  }): Observable<{ userId: string; status: string; message: string }> {
    return this.http.post<{ userId: string; status: string; message: string }>(
      `${this.apiUrl}/auth/register`,
      payload
    );
  }

  getCurrentUser(): Observable<CurrentUser> {
    return this.http.get<CurrentUser>(`${this.apiUrl}/auth/me`);
  }

  getProfile(): Observable<ClientProfile> {
    return this.http.get<ClientProfile>(`${this.apiUrl}/client/profile`);
  }

  updateProfile(
    profile: Pick<ClientProfile, 'name' | 'email' | 'phone' | 'address' | 'preferredLanguage' | 'theme' | 'appointmentReminders'>
  ): Observable<ClientProfile> {
    return this.http.put<ClientProfile>(`${this.apiUrl}/client/profile`, profile);
  }

  changePassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/client/profile/password`, {
      currentPassword,
      newPassword
    });
  }

  getAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.apiUrl}/client/appointments`);
  }

  getAppointment(appointmentId: string): Observable<Appointment> {
    return this.http.get<Appointment>(
      `${this.apiUrl}/client/appointments/${encodeURIComponent(appointmentId)}`
    );
  }

  createAppointment(serviceId: string, scheduledAt: string): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.apiUrl}/client/appointments`, {
      serviceId,
      scheduledAt
    });
  }

  cancelAppointment(id: string): Observable<Appointment> {
    return this.http.patch<Appointment>(
      `${this.apiUrl}/client/appointments/${encodeURIComponent(id)}/cancel`,
      {}
    );
  }

  createReview(appointmentId: string, rating: number, comment: string): Observable<ReviewSubmission> {
    return this.http.post<ReviewSubmission>(`${this.apiUrl}/client/reviews`, {
      appointmentId,
      rating,
      comment
    });
  }

  getMyReviews(): Observable<Review[]> {
    return this.http.get<Review[]>(`${this.apiUrl}/client/reviews`);
  }

  createModerationAppeal(incidentId: string, reason: string): Observable<{ id: string; status: string }> {
    return this.http.post<{ id: string; status: string }>(
      `${this.apiUrl}/client/moderation/appeals`,
      { incidentId, reason }
    );
  }

  reportModerationTarget(
    targetType: 'PROVIDER' | 'REVIEW' | 'USER' | 'APPOINTMENT',
    targetId: string,
    details: string
  ): Observable<{ id: string; status: string; message: string }> {
    return this.http.post<{ id: string; status: string; message: string }>(
      `${this.apiUrl}/client/moderation/reports`,
      { targetType, targetId, details }
    );
  }

  getModerationIncidents(): Observable<Array<{
    id: string;
    source: string;
    contentType: string;
    targetType: string;
    targetId: string;
    status: string;
    decisionReason: string | null;
    createdAt: string;
  }>> {
    return this.http.get<Array<{
      id: string;
      source: string;
      contentType: string;
      targetType: string;
      targetId: string;
      status: string;
      decisionReason: string | null;
      createdAt: string;
    }>>(`${this.apiUrl}/client/moderation/incidents`);
  }

  getNotifications(): Observable<NotificationItem[]> {
    return this.http.get<NotificationItem[]>(`${this.apiUrl}/client/notifications`);
  }

  markNotificationRead(id: string): Observable<NotificationItem> {
    return this.http.patch<NotificationItem>(
      `${this.apiUrl}/client/notifications/${encodeURIComponent(id)}/read`,
      {}
    );
  }

  chat(message: string, locale: string): Observable<ChatbotReply> {
    return this.http.post<ChatbotReply>(`${this.apiUrl}/chatbot/messages`, { message, locale });
  }

  requestPasswordReset(email: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/password-reset/request`, { email });
  }

  confirmPasswordReset(token: string, newPassword: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/password-reset/confirm`, {
      token,
      newPassword
    });
  }
}
