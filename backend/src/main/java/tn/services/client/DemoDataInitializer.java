package tn.services.client;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.ProviderAvailability;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.domain.ServiceCategory;
import tn.services.client.sharedstub.domain.ServiceOffering;
import tn.services.client.sharedstub.domain.UserAccount;
import tn.services.client.sharedstub.domain.UserRole;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.ServiceCategoryRepository;
import tn.services.client.sharedstub.repository.ServiceOfferingRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Component
public class DemoDataInitializer {

    private final ServiceCategoryRepository categoryRepo;
    private final UserAccountRepository userRepo;
    private final ClientProfileRepository clientProfileRepo;
    private final ProviderProfileRepository providerRepo;
    private final ServiceOfferingRepository serviceRepo;
    private final ProviderAvailabilityRepository availabilityRepo;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            ServiceCategoryRepository categoryRepo,
            UserAccountRepository userRepo,
            ClientProfileRepository clientProfileRepo,
            ProviderProfileRepository providerRepo,
            ServiceOfferingRepository serviceRepo,
            ProviderAvailabilityRepository availabilityRepo,
            PasswordEncoder passwordEncoder) {
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
        this.clientProfileRepo = clientProfileRepo;
        this.providerRepo = providerRepo;
        this.serviceRepo = serviceRepo;
        this.availabilityRepo = availabilityRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    @Transactional
    public void seed() {
        if (categoryRepo.count() == 0) {
            ServiceCategory plomberie = createCategory("Plomberie");
            ServiceCategory electricite = createCategory("Électricité");
            ServiceCategory jardinage = createCategory("Jardinage");
            ServiceCategory menage = createCategory("Ménage");
            ServiceCategory securite = createCategory("Sécurité");
            categoryRepo.saveAll(List.of(plomberie, electricite, jardinage, menage, securite));

            // Seed a provider
            UserAccount providerUser = new UserAccount();
            providerUser.setName("Karim Plombier");
            providerUser.setEmail("karim.plombier@example.com");
            providerUser.setPhone("+21620111222");
            providerUser.setPasswordHash(passwordEncoder.encode("Password123!"));
            providerUser.setRole(UserRole.PROVIDER);
            providerUser.setAccountStatus(AccountStatus.APPROVED);
            providerUser.setTokenVersion(0);
            userRepo.save(providerUser);

            ProviderProfile providerProfile = new ProviderProfile();
            providerProfile.setUser(providerUser);
            providerProfile.setDomain("Plomberie & Chauffage");
            providerProfile.setZone("Tunis");
            providerProfile.setLatitude(36.8065);
            providerProfile.setLongitude(10.1815);
            providerRepo.save(providerProfile);

            // Seed a second provider
            UserAccount providerUser2 = new UserAccount();
            providerUser2.setName("Sami Électricien");
            providerUser2.setEmail("sami.electricien@example.com");
            providerUser2.setPhone("+21620333444");
            providerUser2.setPasswordHash(passwordEncoder.encode("Password123!"));
            providerUser2.setRole(UserRole.PROVIDER);
            providerUser2.setAccountStatus(AccountStatus.APPROVED);
            providerUser2.setTokenVersion(0);
            userRepo.save(providerUser2);

            ProviderProfile providerProfile2 = new ProviderProfile();
            providerProfile2.setUser(providerUser2);
            providerProfile2.setDomain("Installation Électrique");
            providerProfile2.setZone("Ariana");
            providerProfile2.setLatitude(36.8665);
            providerProfile2.setLongitude(10.1956);
            providerRepo.save(providerProfile2);

            // Seed Services
            ServiceOffering s1 = new ServiceOffering();
            s1.setProvider(providerProfile);
            s1.setCategory(plomberie);
            s1.setTitle("Dépannage plomberie d'urgence");
            s1.setDescription("Intervention rapide pour fuites d'eau, débouchage canalisations et remplacement robinetterie.");
            s1.setZone("Tunis");
            s1.setPrice(new BigDecimal("50.00"));
            s1.setAvailable(true);

            ServiceOffering s2 = new ServiceOffering();
            s2.setProvider(providerProfile);
            s2.setCategory(plomberie);
            s2.setTitle("Installation chauffe-eau");
            s2.setDescription("Pose et raccordement de chauffe-eau électrique ou à gaz avec garantie.");
            s2.setZone("Tunis");
            s2.setPrice(new BigDecimal("120.00"));
            s2.setAvailable(true);

            ServiceOffering s3 = new ServiceOffering();
            s3.setProvider(providerProfile2);
            s3.setCategory(electricite);
            s3.setTitle("Diagnostic et mise aux normes électriques");
            s3.setDescription("Contrôle du tableau électrique, recherche de pannes et sécurisation des circuits.");
            s3.setZone("Ariana");
            s3.setPrice(new BigDecimal("80.00"));
            s3.setAvailable(true);

            ServiceOffering s4 = new ServiceOffering();
            s4.setProvider(providerProfile2);
            s4.setCategory(electricite);
            s4.setTitle("Installation luminaires et prises");
            s4.setDescription("Pose soignée d'éclairages LED, prises murales et interrupteurs.");
            s4.setZone("Ariana");
            s4.setPrice(new BigDecimal("40.00"));
            s4.setAvailable(true);

            serviceRepo.saveAll(List.of(s1, s2, s3, s4));

            // Seed availability for 30 days (24h/24)
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            for (ProviderProfile p : List.of(providerProfile, providerProfile2)) {
                for (int day = 0; day < 30; day++) {
                    var date = today.plusDays(day);
                    ProviderAvailability window = new ProviderAvailability();
                    window.setProvider(p);
                    window.setStartsAt(date.atStartOfDay().toInstant(ZoneOffset.UTC));
                    window.setEndsAt(date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
                    availabilityRepo.save(window);
                }
            }

            // Seed client accounts with approved ClientProfile
            UserAccount clientUser = new UserAccount();
            clientUser.setName("Client Test");
            clientUser.setEmail("client@example.com");
            clientUser.setPhone("+21620999888");
            clientUser.setPasswordHash(passwordEncoder.encode("Password123!"));
            clientUser.setRole(UserRole.CLIENT);
            clientUser.setAccountStatus(AccountStatus.APPROVED);
            clientUser.setTokenVersion(0);
            userRepo.save(clientUser);

            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setUser(clientUser);
            clientProfile.setAddress("Tunis");
            clientProfileRepo.save(clientProfile);

            UserAccount mariemUser = new UserAccount();
            mariemUser.setName("Mariem Merghni");
            mariemUser.setEmail("merghnimariem064@gmail.com");
            mariemUser.setPhone("+21620999000");
            mariemUser.setPasswordHash(passwordEncoder.encode("Password123!"));
            mariemUser.setRole(UserRole.CLIENT);
            mariemUser.setAccountStatus(AccountStatus.APPROVED);
            mariemUser.setTokenVersion(0);
            userRepo.save(mariemUser);

            ClientProfile mariemProfile = new ClientProfile();
            mariemProfile.setUser(mariemUser);
            mariemProfile.setAddress("Tunis");
            clientProfileRepo.save(mariemProfile);

            System.out.println("🔧 Données de démonstration (catégories, prestataires, services, disponibilités 24/7, clients avec profils) insérées avec succès !");
        }
    }

    private ServiceCategory createCategory(String name) {
        ServiceCategory c = new ServiceCategory();
        c.setName(name);
        return c;
    }
}
