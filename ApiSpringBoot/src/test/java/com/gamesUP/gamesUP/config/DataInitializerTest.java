package com.gamesUP.gamesUP.config;

import com.gamesUP.config.DataInitializer;
import com.gamesUP.model.*;
import com.gamesUP.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Tests de configuration - DataInitializer")
class DataInitializerTest {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private PublisherRepository publisherRepository;
    @Autowired private AuthorRepository authorRepository;
    @Autowired private GameRepository gameRepository;
    @Autowired private PurchaseRepository purchaseRepository;
    @Autowired private RatingRepository ratingRepository;

    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() {
        // Nettoyage dans l'ordre des dépendances
        ratingRepository.deleteAll();
        purchaseRepository.deleteAll();
        gameRepository.deleteAll();
        authorRepository.deleteAll();
        publisherRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        dataInitializer = new DataInitializer(
            userRepository,
            passwordEncoder,
            categoryRepository,
            publisherRepository,
            authorRepository,
            gameRepository,
            purchaseRepository,
            ratingRepository
        );

        ReflectionTestUtils.setField(dataInitializer, "adminDefaultPassword", "admin123");
    }

    @Test
    @DisplayName("Devrait créer un utilisateur admin par défaut")
    void shouldCreateDefaultAdminUser() throws Exception {
        dataInitializer.run();

        User admin = userRepository.findByUsername("admin").orElseThrow();
        assertThat(admin.getEmail()).isEqualTo("admin@gamesup.com");
        assertThat(admin.getRole()).isEqualTo(Role.ROLE_ADMIN);
    }

    @Test
    @DisplayName("Devrait créer 5 clients de test")
    void shouldCreateDefaultClients() throws Exception {
        dataInitializer.run();

        assertThat(userRepository.findByUsername("IrisDubois0")).isPresent();
        assertThat(userRepository.findByUsername("GraceRichard1")).isPresent();
        assertThat(userRepository.findByUsername("GraceRobert2")).isPresent();
        assertThat(userRepository.findByUsername("BobBernard3")).isPresent();
        assertThat(userRepository.findByUsername("BobRobert4")).isPresent();

        // 1 admin + 5 clients
        assertThat(userRepository.count()).isEqualTo(6);
    }

    @Test
    @DisplayName("Devrait créer 10 catégories")
    void shouldCreateCategories() throws Exception {
        dataInitializer.run();

        assertThat(categoryRepository.count()).isEqualTo(10);
        assertThat(categoryRepository.findByName("Stratégie")).isPresent();
        assertThat(categoryRepository.findByName("Coopératif")).isPresent();
        assertThat(categoryRepository.findByName("Gestion")).isPresent();
    }

    @Test
    @DisplayName("Devrait créer 5 éditeurs")
    void shouldCreatePublishers() throws Exception {
        dataInitializer.run();

        assertThat(publisherRepository.count()).isEqualTo(5);
        assertThat(publisherRepository.findByName("Asmodee")).isPresent();
        assertThat(publisherRepository.findByName("Gigamic")).isPresent();
        assertThat(publisherRepository.findByName("Stonemaier")).isPresent();
    }

    @Test
    @DisplayName("Devrait créer 5 auteurs")
    void shouldCreateAuthors() throws Exception {
        dataInitializer.run();

        assertThat(authorRepository.count()).isEqualTo(5);
        assertThat(authorRepository.findByName("Reiner Knizia")).isPresent();
        assertThat(authorRepository.findByName("Antoine Bauza")).isPresent();
        assertThat(authorRepository.findByName("Matt Leacock")).isPresent();
    }

    @Test
    @DisplayName("Devrait créer 30 jeux cohérents avec les CSV Python")
    void shouldCreate30Games() throws Exception {
        dataInitializer.run();

        assertThat(gameRepository.count()).isEqualTo(30);
        assertThat(gameRepository.findByName("Pandemic")).isPresent();
        assertThat(gameRepository.findByName("7 Wonders")).isPresent();
        assertThat(gameRepository.findByName("Kingdomino")).isPresent();
    }

    @Test
    @DisplayName("Devrait créer des achats et des notes pour les clients")
    void shouldCreatePurchasesAndRatings() throws Exception {
        dataInitializer.run();

        assertThat(purchaseRepository.count()).isGreaterThan(0);
        assertThat(ratingRepository.count()).isGreaterThan(0);

        // Vérifier que les notes sont dans la bonne plage
        List<Rating> ratings = ratingRepository.findAll();
        for (Rating rating : ratings) {
            assertThat(rating.getScore()).isBetween(0.0, 10.0);
            assertThat(rating.getUser()).isNotNull();
            assertThat(rating.getGame()).isNotNull();
        }
    }

    @Test
    @DisplayName("Devrait être idempotent - pas de doublons au second lancement")
    void shouldBeIdempotent() throws Exception {
        dataInitializer.run();
        long usersAfterFirst    = userRepository.count();
        long gamesAfterFirst    = gameRepository.count();
        long ratingsAfterFirst  = ratingRepository.count();

        dataInitializer.run();

        assertThat(userRepository.count()).isEqualTo(usersAfterFirst);
        assertThat(gameRepository.count()).isEqualTo(gamesAfterFirst);
        assertThat(ratingRepository.count()).isEqualTo(ratingsAfterFirst);
    }
}