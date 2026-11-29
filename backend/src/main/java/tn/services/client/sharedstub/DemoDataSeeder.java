package tn.services.client.sharedstub;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.domain.ChatbotConfig;
import tn.services.client.repository.ChatbotConfigRepository;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.domain.ProviderAvailability;
import tn.services.client.sharedstub.domain.ServiceCategory;
import tn.services.client.sharedstub.domain.ServiceOffering;
import tn.services.client.sharedstub.domain.UserAccount;
import tn.services.client.sharedstub.domain.UserRole;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;
import tn.services.client.sharedstub.repository.ServiceCategoryRepository;
import tn.services.client.sharedstub.repository.ServiceOfferingRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Component
public class DemoDataSeeder {
    private final boolean enabled;
    private final String adminEmail;
    private final String adminPassword;
    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userAccounts;
    private final ClientProfileRepository clients;
    private final ProviderProfileRepository providers;
    private final ProviderAvailabilityRepository availabilityWindows;
    private final ServiceOfferingRepository services;
    private final ServiceCategoryRepository categories;
    private final ChatbotConfigRepository chatbots;

    public DemoDataSeeder(
            @Value("${app.seed-demo-data}") boolean enabled,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword,
            PasswordEncoder passwordEncoder,
            UserAccountRepository userAccounts,
            ClientProfileRepository clients,
            ProviderProfileRepository providers,
            ProviderAvailabilityRepository availabilityWindows,
            ServiceOfferingRepository services,
            ServiceCategoryRepository categories,
            ChatbotConfigRepository chatbots) {
        this.enabled = enabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.passwordEncoder = passwordEncoder;
        this.userAccounts = userAccounts;
        this.clients = clients;
        this.providers = providers;
        this.availabilityWindows = availabilityWindows;
        this.services = services;
        this.categories = categories;
        this.chatbots = chatbots;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (!enabled) {
            return;
        }
        UserAccount admin = findOrCreateUser(adminEmail, null, "Demo administrator",
                adminPassword, UserRole.ADMIN, AccountStatus.APPROVED);
        UserAccount client = findOrCreateUser("client@example.test", "+21620000001", "Demo client",
                "local-demo-client-password", UserRole.CLIENT, AccountStatus.APPROVED);
        if (clients.findByUser_Id(client.getId()).isEmpty()) {
            ClientProfile profile = new ClientProfile();
            profile.setUser(client);
            profile.setAddress("Tunis");
            clients.save(profile);
        }

        UserAccount provider = findOrCreateUser("provider@example.test", "+21620000002", "Prestataire de démonstration",
                "local-demo-provider-password", UserRole.PROVIDER, AccountStatus.APPROVED);
        ProviderProfile providerProfile = providers.findByUser_Id(provider.getId()).orElseGet(() -> {
            ProviderProfile profile = new ProviderProfile();
            profile.setUser(provider);
            profile.setDomain("Services à domicile");
            profile.setZone("Tunis");
            profile.setLatitude(36.8065);
            profile.setLongitude(10.1815);
            return providers.save(profile);
        });
        ServiceCategory plumbingCategory = categories.findByNameIgnoreCase("Plomberie").orElseGet(() -> {
            ServiceCategory category = new ServiceCategory();
            category.setName("Plomberie");
            return categories.save(category);
        });
        if (services.count() == 0) {
            ServiceOffering service = new ServiceOffering();
            service.setProvider(providerProfile);
            service.setTitle("Dépannage de plomberie");
            service.setDescription("Prestation de démonstration pour des travaux courants de plomberie.");
            service.setCategory(plumbingCategory);
            service.setZone(providerProfile.getZone());
            service.setPrice(new BigDecimal("45.00"));
            service.setAvailable(true);
            services.save(service);
        }
        if (availabilityWindows.count() == 0) {
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            for (int day = 0; day < 14; day++) {
                var date = today.plusDays(day);
                ProviderAvailability window = new ProviderAvailability();
                window.setProvider(providerProfile);
                window.setStartsAt(date.atTime(8, 0).toInstant(ZoneOffset.UTC));
                window.setEndsAt(date.atTime(18, 0).toInstant(ZoneOffset.UTC));
                availabilityWindows.save(window);
            }
        }
        if (chatbots.findFirstByLocale("fr").isEmpty()) {
            ChatbotConfig chatbot = new ChatbotConfig();
            chatbot.setName("Assistant Services");
            chatbot.setLocale("fr");
            chatbots.save(chatbot);
        }
        if (chatbots.findFirstByLocale("ar").isEmpty()) {
            ChatbotConfig chatbot = new ChatbotConfig();
            chatbot.setName("مساعد Services");
            chatbot.setLocale("ar");
            chatbots.save(chatbot);
        }
        if (userAccounts.findById(admin.getId()).isEmpty()) {
            throw new IllegalStateException("Seeded administrator was not persisted.");
        }
    }

    private UserAccount findOrCreateUser(
            String email, String phone, String name, String password, UserRole role, AccountStatus status) {
        return userAccounts.findByEmailIgnoreCase(email).orElseGet(() -> {
            UserAccount account = new UserAccount();
            account.setName(name);
            account.setEmail(email);
            account.setPhone(phone);
            account.setPasswordHash(passwordEncoder.encode(password));
            account.setRole(role);
            account.setAccountStatus(status);
            return userAccounts.save(account);
        });
    }
}
