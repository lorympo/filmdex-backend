package lorenzomariapiscolla.filmdex.runners;

import lorenzomariapiscolla.filmdex.entities.EditorialCollection;
import lorenzomariapiscolla.filmdex.entities.Role;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.repositories.EditorialCollectionsRepository;
import lorenzomariapiscolla.filmdex.repositories.MoviesRepository;
import lorenzomariapiscolla.filmdex.repositories.UsersRepository;
import lorenzomariapiscolla.filmdex.services.MovieService;
import lorenzomariapiscolla.filmdex.services.UserListService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsersRepository usersRepository;
    private final MoviesRepository moviesRepository;
    private final EditorialCollectionsRepository editorialCollectionsRepository;
    private final UserListService userListService;
    private final MovieService movieService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsersRepository usersRepository, MoviesRepository moviesRepository, EditorialCollectionsRepository editorialCollectionsRepository, UserListService userListService, MovieService movieService, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.moviesRepository = moviesRepository;
        this.editorialCollectionsRepository = editorialCollectionsRepository;
        this.userListService = userListService;
        this.movieService = movieService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            seedUsers();
            seedMovies();
            seedCollections();
        } catch (Exception ex) {
            System.out.println("Errore durante il DataSeeder: " + ex.getMessage());
        }
    }

    private void seedUsers() {
        if (usersRepository.count() != 0) {
            return;
        }
        createDemoUser("Mario", "Rossi", "user@demo.it", "DemoUser1!", LocalDate.of(1995, 5, 10), Role.USER);
        createDemoUser("Giulia", "Bianchi", "curator@demo.it", "DemoCurator1!", LocalDate.of(1990, 8, 22), Role.CURATOR);
        createDemoUser("Admin", "Sistema", "admin@demo.it", "DemoAdmin1!", LocalDate.of(1985, 3, 15), Role.ADMIN);
        System.out.println("DataSeeder: utenti demo creati");
    }

    private void createDemoUser(String firstName, String lastName, String email, String rawPassword, LocalDate dateOfBirth, Role role) {
        String avatarUrl = "https://ui-avatars.com/api/?name=" + firstName + "+" + lastName;
        User user = new User(
                firstName,
                lastName,
                email,
                passwordEncoder.encode(rawPassword),
                avatarUrl,
                dateOfBirth,
                "IT",
                LocalDate.now(),
                role
        );
        User saved = usersRepository.save(user);
        userListService.createDefaultWatchlist(saved);
    }

    private void seedMovies() {
        if (moviesRepository.count() != 0) {
            return;
        }
        List<Long> seedTmdbIds = List.of(
                911430L, 980489L, 522924L,
                1368337L, 335787L, 950396L,
                300671L, 969492L, 190859L
        );
        for (Long tmdbId : seedTmdbIds) {
            try {
                movieService.importOrGetEntityByTmdbId(tmdbId);
            } catch (Exception ex) {
                System.out.println("DataSeeder: import film tmdbId " + tmdbId + " non riuscito");
            }
        }
        System.out.println("DataSeeder: import film iniziali completato");
    }

    private void seedCollections() {
        if (editorialCollectionsRepository.count() != 0 || moviesRepository.count() == 0) {
            return;
        }
        Optional<User> curatorOpt = usersRepository.findByEmail("curator@demo.it");
        if (curatorOpt.isEmpty()) {
            return;
        }
        User curator = curatorOpt.get();

        createCollection(
                "Storie di Pista & Motorsport",
                curator,
                "Velocità, competizione e storie umane ambientate nel mondo delle corse automobilistiche.",
                "Motorsport",
                true,
                List.of(911430L, 980489L, 522924L)
        );

        createCollection(
                "Avventura & Sopravvivenza",
                curator,
                "Viaggi epici, cacce al tesoro e sfide estreme in luoghi sconosciuti e pericolosi.",
                "Adventure",
                true,
                List.of(1368337L, 335787L, 950396L)
        );

        createCollection(
                "Operazioni Speciali",
                curator,
                "Missioni ad alta tensione e operazioni militari moderne tra strategia sul campo e sopravvivenza.",
                "War",
                false,
                List.of(300671L, 969492L, 190859L)
        );

        System.out.println("DataSeeder: collezioni editoriali create");
    }

    private void createCollection(String title, User curator, String description, String themeCategory, boolean featured, List<Long> tmdbIds) {
        EditorialCollection collection = new EditorialCollection(
                title,
                curator,
                LocalDateTime.now(),
                description,
                null,
                themeCategory,
                featured
        );
        for (Long tmdbId : tmdbIds) {
            moviesRepository.findByTmdbId(tmdbId).ifPresent(movie -> collection.getMovies().add(movie));
        }
        editorialCollectionsRepository.save(collection);
    }
}
