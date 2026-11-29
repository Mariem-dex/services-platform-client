# Arborescence des projets Client

Arborescence des sources et fichiers de configuration au 29 novembre 2026. Les sorties générées (`backend/target/`, `frontend/node_modules/`, `frontend/dist/`, `frontend/.angular/`) sont exclues.

```text
backend/
├── Dockerfile
├── pom.xml
└── src/
    ├── main/
    │   ├── java/tn/services/client/
    │   │   ├── ServicesApplication.java
    │   │   ├── api/
    │   │   │   ├── ApiExceptionHandler.java
    │   │   │   ├── AppointmentController.java
    │   │   │   ├── AuthController.java
    │   │   │   ├── BusinessException.java
    │   │   │   ├── ChatbotController.java
    │   │   │   ├── ClientModerationController.java
    │   │   │   ├── ClientProfileController.java
    │   │   │   ├── NotificationController.java
    │   │   │   ├── PasswordResetController.java
    │   │   │   ├── ProviderAppointmentStubController.java
    │   │   │   ├── PublicProviderController.java
    │   │   │   ├── RegistrationApprovalController.java
    │   │   │   ├── ReviewController.java
    │   │   │   ├── ServiceCatalogController.java
    │   │   │   └── dto/
    │   │   │       ├── ApiError.java
    │   │   │       ├── AppointmentResponse.java
    │   │   │       ├── AppointmentStatusRequest.java
    │   │   │       ├── AuthResponse.java
    │   │   │       ├── ChangePasswordRequest.java
    │   │   │       ├── ChatbotRequest.java
    │   │   │       ├── ChatbotResponse.java
    │   │   │       ├── ClientProfileResponse.java
    │   │   │       ├── CreateAppointmentRequest.java
    │   │   │       ├── CreateReviewRequest.java
    │   │   │       ├── CurrentUserResponse.java
    │   │   │       ├── LoginRequest.java
    │   │   │       ├── ModerationAppealRequest.java
    │   │   │       ├── ModerationAppealResponse.java
    │   │   │       ├── ModerationIncidentResponse.java
    │   │   │       ├── ModerationReportRequest.java
    │   │   │       ├── ModerationReportResponse.java
    │   │   │       ├── NotificationResponse.java
    │   │   │       ├── PasswordResetConfirmRequest.java
    │   │   │       ├── PasswordResetRequest.java
    │   │   │       ├── ProviderSummaryResponse.java
    │   │   │       ├── RegisterRequest.java
    │   │   │       ├── RegistrationDecisionRequest.java
    │   │   │       ├── RegistrationResponse.java
    │   │   │       ├── ReviewResponse.java
    │   │   │       ├── ReviewSubmissionResponse.java
    │   │   │       ├── ServiceCardResponse.java
    │   │   │       └── UpdateClientProfileRequest.java
    │   │   ├── domain/
    │   │   │   ├── Appointment.java
    │   │   │   ├── AppointmentStatus.java
    │   │   │   ├── ChatbotConfig.java
    │   │   │   ├── Conversation.java
    │   │   │   ├── ModerationAppeal.java
    │   │   │   ├── ModerationIncident.java
    │   │   │   ├── ModerationTargetType.java
    │   │   │   ├── Notification.java
    │   │   │   ├── PasswordResetToken.java
    │   │   │   └── Review.java
    │   │   ├── repository/
    │   │   │   ├── AppointmentRepository.java
    │   │   │   ├── ChatbotConfigRepository.java
    │   │   │   ├── ConversationRepository.java
    │   │   │   ├── ModerationAppealRepository.java
    │   │   │   ├── ModerationIncidentRepository.java
    │   │   │   ├── NotificationRepository.java
    │   │   │   ├── PasswordResetTokenRepository.java
    │   │   │   └── ReviewRepository.java
    │   │   ├── security/
    │   │   │   ├── ApiAccessDeniedHandler.java
    │   │   │   ├── ApiAuthenticationEntryPoint.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   ├── JwtService.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── service/
    │   │   │   ├── AppointmentService.java
    │   │   │   ├── AuthService.java
    │   │   │   ├── ChatbotResponseProvider.java
    │   │   │   ├── ChatbotService.java
    │   │   │   ├── ClientProfileService.java
    │   │   │   ├── ContentModerationService.java
    │   │   │   ├── ModerationIncidentService.java
    │   │   │   ├── NotificationService.java
    │   │   │   ├── PasswordResetMailService.java
    │   │   │   ├── PasswordResetService.java
    │   │   │   ├── PredefinedChatbotResponseProvider.java
    │   │   │   ├── RegistrationApprovalService.java
    │   │   │   ├── ReviewService.java
    │   │   │   └── ServiceCatalogService.java
    │   │   ├── sharedstub/
    │   │   │   ├── DemoDataSeeder.java
    │   │   │   ├── domain/
    │   │   │   │   ├── AccountStatus.java
    │   │   │   │   ├── ClientProfile.java
    │   │   │   │   ├── ProviderAvailability.java
    │   │   │   │   ├── ProviderProfile.java
    │   │   │   │   ├── ServiceCategory.java
    │   │   │   │   ├── ServiceOffering.java
    │   │   │   │   ├── UserAccount.java
    │   │   │   │   └── UserRole.java
    │   │   │   └── repository/
    │   │   │       ├── ClientProfileRepository.java
    │   │   │       ├── ProviderAvailabilityRepository.java
    │   │   │       ├── ProviderProfileRepository.java
    │   │   │       ├── ServiceCategoryRepository.java
    │   │   │       ├── ServiceOfferingRepository.java
    │   │   │       └── UserAccountRepository.java
    │   │   └── resources/
    │   │       ├── application.yml
    │   │       ├── application-dev.yml
    │   │       └── db/migration/V1__create_client_domain.sql
    │   └── test/
    │       ├── java/tn/services/client/
    │       │   ├── ClientFlowIntegrationTest.java
    │       │   ├── ContentModerationServiceTest.java
    │       │   ├── ModerationIncidentServiceTest.java
    │       │   ├── MySqlSchemaIntegrationTest.java
    │       │   └── ReviewServiceTest.java
    │       └── resources/
    │           ├── application-mysql-test.yml
    │           └── application-test.yml
frontend/
├── .editorconfig
├── .gitignore
├── .vscode/
│   ├── extensions.json
│   ├── launch.json
│   └── tasks.json
├── angular.json
├── Dockerfile
├── nginx.conf
├── package.json
├── package-lock.json
├── proxy.conf.json
├── README.md
├── tsconfig.app.json
├── tsconfig.json
├── tsconfig.spec.json
├── public/
│   ├── app-config.js
│   ├── favicon.ico
│   ├── favicon.svg
│   └── i18n/
│       ├── ar.json
│       └── fr.json
└── src/
    ├── index.html
    ├── main.ts
    ├── styles.scss
    └── app/
        ├── app.config.ts
        ├── app.html
        ├── app.routes.ts
        ├── app.scss
        ├── app.spec.ts
        ├── app.ts
        ├── components/
        │   └── service-map.component.ts
        ├── core/
        │   ├── api.service.spec.ts
        │   ├── api.service.ts
        │   ├── app-config.ts
        │   ├── auth.interceptor.ts
        │   ├── auth.service.ts
        │   ├── error-translation.ts
        │   ├── error-translation.spec.ts
        │   ├── client.guard.spec.ts
        │   ├── client.guard.ts
        │   └── models.ts
        └── pages/
            ├── appointment-detail-page.component.ts
            ├── appointments-page.component.scss
            ├── appointments-page.component.ts
            ├── auth-page.component.scss
            ├── auth-page.component.spec.ts
            ├── auth-page.component.ts
            ├── booking-create-page.component.ts
            ├── chatbot-page.component.scss
            ├── chatbot-page.component.ts
            ├── client-dashboard-page.component.ts
            ├── client-reviews-page.component.ts
            ├── home-page.component.ts
            ├── notifications-page.component.scss
            ├── notifications-page.component.ts
            ├── profile-edit-page.component.ts
            ├── profile-page.component.scss
            ├── profile-page.component.ts
            ├── provider-detail-page.component.ts
            ├── report-page.component.ts
            ├── reset-password-page.component.scss
            ├── reset-password-page.component.ts
            ├── review-create-page.component.ts
            ├── service-detail-page.component.scss
            ├── service-detail-page.component.ts
            ├── service-map-page.component.ts
            ├── service-search-form-page.component.ts
            ├── service-search-page.component.scss
            └── service-search-page.component.ts
```

Le backend suit les packages réels `api`, `domain`, `repository`, `security`, `service` et `sharedstub`; il ne contient pas de packages séparés nommés `entities`, `mapper` ou `config`. Les objets de réponse sont convertis en DTO dans les services/contrôleurs, sans exposition d'entités JPA. Le frontend utilise des composants standalone dans `pages/`, des modèles dans `core/models.ts` et des services/guards/interceptors dans `core/`; il n'a pas de répertoires `features/` ni `shared/` distincts.

Le répertoire `mobile/` est absent : le mobile Flutter est explicitement postérieur au Web. Les fichiers racine, documentation, diagrammes et workflows sont recensés dans le dépôt; cette vue détaille les deux projets applicatifs demandés.
