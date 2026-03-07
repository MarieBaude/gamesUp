package com.gamesUP.config;

import com.gamesUP.model.*;
import com.gamesUP.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final AuthorRepository authorRepository;
    private final GameRepository gameRepository;
    private final PurchaseRepository purchaseRepository;
    private final RatingRepository ratingRepository;

    @Value("${admin.default.password}")
    private String adminDefaultPassword;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
            CategoryRepository categoryRepository, PublisherRepository publisherRepository,
            AuthorRepository authorRepository, GameRepository gameRepository,
            PurchaseRepository purchaseRepository, RatingRepository ratingRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoryRepository = categoryRepository;
        this.publisherRepository = publisherRepository;
        this.authorRepository = authorRepository;
        this.gameRepository = gameRepository;
        this.purchaseRepository = purchaseRepository;
        this.ratingRepository = ratingRepository;
    }

    @Override
    public void run(String... args) {

        // ===================== USERS =====================
        User admin = null;
        if (!userRepository.existsByUsername("admin")) {
            admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@gamesup.com");
            admin.setPassword(passwordEncoder.encode(adminDefaultPassword));
            admin.setRole(Role.ROLE_ADMIN);
            admin = userRepository.save(admin);
            System.out.println("✅ Admin créé");
        } else {
            admin = userRepository.findByUsername("admin").orElseThrow();
        }

        // Créer 5 clients de test cohérents avec les CSV Python (user_id 1 à 5)
        String[][] clientsData = {
            {"IrisDubois0",     "iris.dubois@test.com"},
            {"GraceRichard1",   "grace.richard@test.com"},
            {"GraceRobert2",    "grace.robert@test.com"},
            {"BobBernard3",     "bob.bernard@test.com"},
            {"BobRobert4",      "bob.robert@test.com"}
        };

        List<User> clients = new ArrayList<>();
        for (int i = 0; i < clientsData.length; i++) {
            String username = clientsData[i][0];
            if (!userRepository.existsByUsername(username)) {
                User client = new User();
                client.setUsername(username);
                client.setEmail(clientsData[i][1]);
                client.setPassword(passwordEncoder.encode("client123"));
                client.setRole(Role.ROLE_CLIENT);
                clients.add(userRepository.save(client));
            } else {
                clients.add(userRepository.findByUsername(username).orElseThrow());
            }
        }
        System.out.println("✅ " + clients.size() + " clients créés");

        // ===================== CATEGORIES =====================
        if (categoryRepository.count() == 0) {
            for (String[] cat : new String[][]{
                {"Stratégie",                "Jeux de réflexion et de planification"},
                {"Famille",                  "Jeux pour toute la famille"},
                {"Ambiance",                 "Jeux festifs et rapides"},
                {"Expert",                   "Jeux complexes pour joueurs expérimentés"},
                {"Coopératif",               "Jeux où les joueurs jouent ensemble"},
                {"Deck Building",            "Construction de deck de cartes"},
                {"Gestion",                  "Jeux de gestion de ressources"},
                {"Placement d'ouvriers",     "Jeux de placement d'ouvriers"},
                {"Contrôle de territoire",   "Jeux de conquête et contrôle"},
                {"Party Game",               "Jeux de soirée"}
            }) {
                Category c = new Category();
                c.setName(cat[0]);
                c.setDescription(cat[1]);
                categoryRepository.save(c);
            }
            System.out.println("✅ Catégories créées");
        }

        // ===================== PUBLISHERS =====================
        if (publisherRepository.count() == 0) {
            for (String[] pub : new String[][]{
                {"Asmodee",      "contact@asmodee.com"},
                {"Gigamic",      "contact@gigamic.com"},
                {"Z-Man Games",  "contact@zmangames.com"},
                {"Stonemaier",   "contact@stonemaiergames.com"},
                {"CMON",         "contact@cmon.com"}
            }) {
                Publisher p = new Publisher();
                p.setName(pub[0]);
                p.setContactInfo(pub[1]);
                publisherRepository.save(p);
            }
            System.out.println("✅ Éditeurs créés");
        }

        // ===================== AUTHORS =====================
        if (authorRepository.count() == 0) {
            for (String[] auth : new String[][]{
                {"Reiner Knizia",    "Auteur prolifique de jeux de société"},
                {"Antoine Bauza",    "Créateur de 7 Wonders"},
                {"Uwe Rosenberg",    "Créateur d'Agricola et Wingspan"},
                {"Jamey Stegmaier",  "Créateur de Scythe et Viticulture"},
                {"Matt Leacock",     "Créateur de Pandemic"}
            }) {
                Author a = new Author();
                a.setName(auth[0]);
                a.setBiography(auth[1]);
                authorRepository.save(a);
            }
            System.out.println("✅ Auteurs créés");
        }

        if (gameRepository.count() == 0) {
            Publisher asmodee  = publisherRepository.findByName("Asmodee").orElseThrow();
            Publisher gigamic  = publisherRepository.findByName("Gigamic").orElseThrow();
            Publisher zman     = publisherRepository.findByName("Z-Man Games").orElseThrow();
            Publisher stone    = publisherRepository.findByName("Stonemaier").orElseThrow();

            Category strategie = categoryRepository.findByName("Stratégie").orElseThrow();
            Category famille   = categoryRepository.findByName("Famille").orElseThrow();
            Category expert    = categoryRepository.findByName("Expert").orElseThrow();
            Category coop      = categoryRepository.findByName("Coopératif").orElseThrow();
            Category gestion   = categoryRepository.findByName("Gestion").orElseThrow();
            Category placement = categoryRepository.findByName("Placement d'ouvriers").orElseThrow();
            Category controle  = categoryRepository.findByName("Contrôle de territoire").orElseThrow();
            Category party     = categoryRepository.findByName("Party Game").orElseThrow();

            Author knizia   = authorRepository.findByName("Reiner Knizia").orElseThrow();
            Author bauza    = authorRepository.findByName("Antoine Bauza").orElseThrow();
            Author uwe      = authorRepository.findByName("Uwe Rosenberg").orElseThrow();
            Author jamey    = authorRepository.findByName("Jamey Stegmaier").orElseThrow();
            Author leacock  = authorRepository.findByName("Matt Leacock").orElseThrow();

            // Les 30 jeux correspondent exactement aux game_id 1-30 des CSV Python
            Object[][] gamesData = {
                {"Pandemic",                39.99, 2, 4, 120, coop,      zman,    leacock},
                {"Catan",                   34.99, 3, 6, 120, strategie, asmodee, knizia},
                {"Ticket to Ride",          44.99, 2, 5,  90, famille,   asmodee, knizia},
                {"Carcassonne",             29.99, 2, 5,  45, strategie, asmodee, knizia},
                {"Azul",                    34.99, 2, 4,  45, expert,    gigamic, knizia},
                {"7 Wonders",               39.99, 2, 7,  30, strategie, asmodee, bauza},
                {"Splendor",                29.99, 2, 4,  30, expert,    asmodee, knizia},
                {"Dominion",                34.99, 2, 4,  30, expert,    asmodee, knizia},
                {"Terraforming Mars",       54.99, 1, 5, 120, strategie, asmodee, knizia},
                {"Wingspan",               44.99, 1, 5,  70, placement, stone,   uwe},
                {"Gloomhaven",             99.99, 1, 4, 120, coop,      zman,    leacock},
                {"Spirit Island",          69.99, 1, 4, 120, coop,      zman,    leacock},
                {"Brass Birmingham",       54.99, 2, 4, 120, strategie, asmodee, knizia},
                {"Root",                   49.99, 2, 4,  90, controle,  asmodee, knizia},
                {"Scythe",                 69.99, 1, 5, 115, gestion,   stone,   jamey},
                {"Ark Nova",               59.99, 1, 4, 150, gestion,   asmodee, knizia},
                {"Everdell",               54.99, 1, 4,  80, placement, asmodee, knizia},
                {"Cascadia",               39.99, 1, 4,  30, famille,   asmodee, knizia},
                {"Lost Ruins of Arnak",    54.99, 1, 4,  90, placement, asmodee, knizia},
                {"Dune Imperium",          54.99, 1, 4,  90, gestion,   asmodee, knizia},
                {"Marvel Champions",       54.99, 1, 4,  60, coop,      asmodee, leacock},
                {"Flamme Rouge",           34.99, 2, 6,  45, strategie, gigamic, knizia},
                {"Viticulture",            54.99, 1, 6,  90, gestion,   stone,   jamey},
                {"Puerto Rico",            39.99, 2, 5,  90, gestion,   asmodee, knizia},
                {"Agricola",               44.99, 1, 5,  90, gestion,   asmodee, uwe},
                {"Power Grid",             39.99, 2, 6, 120, strategie, asmodee, knizia},
                {"El Grande",              44.99, 2, 5,  90, controle,  asmodee, knizia},
                {"Tigris & Euphrates",     39.99, 2, 4,  90, controle,  asmodee, knizia},
                {"Ra",                     34.99, 2, 5,  60, strategie, asmodee, knizia},
                {"Kingdomino",             24.99, 2, 4,  15, famille,   gigamic, knizia}
            };

            for (Object[] g : gamesData) {
                Game game = new Game();
                game.setName((String) g[0]);
                game.setPrice((Double) g[1]);
                game.setMinPlayers((Integer) g[2]);
                game.setMaxPlayers((Integer) g[3]);
                game.setPlayingTime((Integer) g[4]);
                game.setCategory((Category) g[5]);
                game.setPublisher((Publisher) g[6]);
                game.getAuthors().add((Author) g[7]);
                game.setDescription("Jeu de société : " + g[0]);
                gameRepository.save(game);
            }
            System.out.println("✅ 30 jeux créés");
        }

        // ===================== PURCHASES & RATINGS =====================
        // Basés sur purchases.csv Python pour cohérence avec le modèle KNN
        // On crée les achats/notes pour les 5 clients (user_id 1-5)
        if (purchaseRepository.count() == 0) {

            // Données issues du CSV Python filtrées pour user_id 1 à 5
            // Format : {userId, gameId, rating}
            int[][] purchaseData = {
                {1, 29, 4}, {1, 7, 3},  {1, 21, 6}, {1, 20, 7}, {1, 12, 3},
                {2, 2,  7}, {2, 13, 7},
                {3, 6,  10},{3, 7,  3},  {3, 5,  7},
                {4, 16, 6}, {4, 20, 7},  {4, 5,  9}, {4, 30, 6}, {4, 2,  6},
                {5, 6,  7}, {5, 16, 6},  {5, 11, 7}, {5, 14, 5}, {5, 19, 9}
            };

            List<Game> allGames = gameRepository.findAll();
            // Map game par position (index 0 = game_id 1 dans CSV)
            Map<Integer, Game> gameMap = new HashMap<>();
            for (int i = 0; i < allGames.size(); i++) {
                gameMap.put(i + 1, allGames.get(i));
            }

            for (int[] pd : purchaseData) {
                User user   = clients.get(pd[0] - 1);
                Game game   = gameMap.get(pd[1]);
                double score = pd[2];

                if (game == null) continue;

                // Créer la commande
                Purchase purchase = new Purchase();
                purchase.setUser(user);
                purchase.setPurchaseDate(LocalDateTime.now().minusDays((long)(Math.random() * 30)));
                purchase.setStatus(PurchaseStatus.DELIVERED);

                PurchaseLine line = new PurchaseLine();
                line.setPurchase(purchase);
                line.setGame(game);
                line.setQuantity(1);
                line.setUnitPrice(game.getPrice());
                purchase.getPurchaseLines().add(line);
                purchase.setTotalAmount(game.getPrice());
                purchaseRepository.save(purchase);

                // Créer la note correspondante
                if (!ratingRepository.existsByUserIdAndGameId(user.getId(), game.getId())) {
                    Rating rating = Rating.builder()
                            .user(user)
                            .game(game)
                            .score(score)
                            .comment("Note initiale")
                            .build();
                    ratingRepository.save(rating);
                }
            }
            System.out.println("✅ Achats et notes créés pour les 5 clients");
        }

        System.out.println("✅ Initialisation terminée. Compte test : client=IrisDubois0 / client123");
    }
}