package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.auth.LoginDTO;
import lorenzomariapiscolla.filmdex.dto.auth.LoginResponseDTO;
import lorenzomariapiscolla.filmdex.dto.auth.NewUserDTO;
import lorenzomariapiscolla.filmdex.dto.users.UserResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Role;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.UnauthorizedException;
import lorenzomariapiscolla.filmdex.repositories.UsersRepository;
import lorenzomariapiscolla.filmdex.security.JWTTools;
import lorenzomariapiscolla.filmdex.tools.MailgunSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Service
public class AuthService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTTools jwtTools;
    private final UserListService userListService;
    private final UserService userService;
    private final MailgunSender mailgunSender;

    public AuthService(UsersRepository usersRepository, PasswordEncoder passwordEncoder, JWTTools jwtTools, UserListService userListService, UserService userService, MailgunSender mailgunSender) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTools = jwtTools;
        this.userListService = userListService;
        this.userService = userService;
        this.mailgunSender = mailgunSender;
    }

    public LoginResponseDTO checkCredentialsAndGenerateToken(LoginDTO body) {
        String normalizedEmail = body.email().trim().toLowerCase();
        // 401 diretto sia su email inesistente sia su password errata (evita di esporre se l'email esiste)
        User user = usersRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Credenziali non valide"));

        if (!passwordEncoder.matches(body.password(), user.getPassword())) {
            throw new UnauthorizedException("Credenziali non valide");
        }

        String accessToken = jwtTools.createToken(user);
        return new LoginResponseDTO(accessToken);
    }

    @Transactional
    public UserResponseDTO register(NewUserDTO body) {
        String normalizedEmail = body.email().trim().toLowerCase();
        if (usersRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("L'email " + normalizedEmail + " è già in uso");
        }

        String firstName = body.firstName().trim();
        String lastName = body.lastName().trim();
        String preferredCountry = (body.preferredCountry() != null && !body.preferredCountry().isBlank())
                ? body.preferredCountry().trim().toUpperCase()
                : "IT";
        String avatarUrl = "https://ui-avatars.com/api/?name="
                + URLEncoder.encode(firstName + " " + lastName, StandardCharsets.UTF_8);

        User newUser = new User(
                firstName,
                lastName,
                normalizedEmail,
                passwordEncoder.encode(body.password()),
                avatarUrl,
                body.dateOfBirth(),
                preferredCountry,
                LocalDate.now(),
                Role.USER
        );

        User savedUser = usersRepository.save(newUser);
        userListService.createDefaultWatchlist(savedUser);
        mailgunSender.sendRegistrationEmail(savedUser);
        return userService.toResponseDTO(savedUser);
    }
}
