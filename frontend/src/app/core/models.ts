export type UserRole = 'VISITOR' | 'CLIENT' | 'PROVIDER' | 'ADMIN' | 'ADMIN_SAAS';
export type AppointmentStatus = 'PENDING' | 'ACCEPTED' | 'REFUSED' | 'CANCELLED' | 'COMPLETED';
export type LanguageCode = 'fr' | 'ar';

export interface ServiceCard {
  id: string;
  title: string;
  description: string;
  category: string;
  zone: string;
  price: number;
  available: boolean;
  providerId: string;
  providerName: string;
  providerDomain: string;
  latitude: number | null;
  longitude: number | null;
  averageRating: number;
}

export interface ProviderSummary {
  id: string;
  name: string;
  domain: string;
  zone: string;
  latitude: number | null;
  longitude: number | null;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresAt: string;
  userId: string;
  name: string;
  role: UserRole;
}

export interface CurrentUser {
  id: string;
  name: string;
  email: string | null;
  phone: string | null;
  role: UserRole;
  status: string;
}

export interface ClientProfile {
  id: string;
  name: string;
  email: string | null;
  phone: string | null;
  address: string | null;
  preferredLanguage: LanguageCode;
  theme: 'light' | 'dark' | 'system';
  appointmentReminders: boolean;
  accountStatus: string;
}

export interface Appointment {
  id: string;
  serviceId: string;
  serviceTitle: string;
  providerId: string;
  providerName: string;
  scheduledAt: string;
  status: AppointmentStatus;
  canCancel: boolean;
  reviewSubmitted: boolean;
}

export interface NotificationItem {
  id: string;
  appointmentId: string | null;
  type: string;
  message: string;
  read: boolean;
  createdAt: string;
}

export interface Review {
  id: string;
  appointmentId: string;
  clientId: string;
  providerId: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export interface ReviewSubmission {
  published: boolean;
  review: Review | null;
  moderationIncidentId: string | null;
  message: string;
}

export interface ChatbotReply {
  reply: string;
  suggestedCategory: string | null;
  services: ServiceCard[];
  blocked: boolean;
  moderationIncidentId: string | null;
}

export interface ApiError {
  code: string;
  message: string;
}
