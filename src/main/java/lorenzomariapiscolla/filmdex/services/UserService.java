package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.users.*;
import lorenzomariapiscolla.filmdex.entities.StreamingProvider;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.UserList;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.EditorialCollectionsRepository;
import lorenzomariapiscolla.filmdex.repositories.UserListsRepository;
import lorenzomariapiscolla.filmdex.repositories.UsersRepository;
import lorenzomariapiscolla.filmdex.repositories.WatchProgressRepository;
import lorenzomariapiscolla.filmdex.tools.CloudinaryUploader;
import lorenzomariapiscolla.filmdex.tools.MailgunSender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class UserService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("registrationDate", "email", "firstName", "lastName");

    private final UsersRepository usersRepository;
    private final StreamingProviderService streamingProviderService;
    private final WatchProgressRepository watchProgressRepository;
    private final UserListsRepository userListsRepository;
    private final EditorialCollectionsRepository editorialCollectionsRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryUploader cloudinaryUploader;
    private final MailgunSender mailgunSender;

    public UserService(UsersRepository usersRepository, StreamingProviderService streamingProviderService, WatchProgressRepository watchProgressRepository, UserListsRepository userListsRepository, EditorialCollectionsRepository editorialCollectionsRepository, PasswordEncoder passwordEncoder, CloudinaryUploader cloudinaryUploader, MailgunSender mailgunSender) {
        this.usersRepository = usersRepository;
        this.streamingProviderService = streamingProviderService;
        this.watchProgressRepository = watchProgressRepository;
        this.userListsRepository = userListsRepository;
        this.editorialCollectionsRepository = editorialCollectionsRepository;
        this.passwordEncoder = passwordEncoder;
        this.cloudinaryUploader = cloudinaryUploader;
        this.mailgunSender = mailgunSender;
    }

    public User findById(UUID id) {
        return usersRepository.findById(id).orElseThrow(() -> new NotFoundException(id));
    }

    public User findByEmail(String email) {
        return usersRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new NotFoundException("Utente con email " + email + " non trovato"));
    }

    public UserResponseDTO getMe(UUID userId) {
        User user = findByIdWithProvidersOrThrow(userId);
        return toResponseDTO(user);
    }

    public UserResponseDTO updateMe(UUID userId, UpdateProfileDTO body) {
        User user = findByIdWithProvidersOrThrow(userId);
        user.setFirstName(body.firstName().trim());
        user.setLastName(body.lastName().trim());
        user.setDateOfBirth(body.dateOfBirth());
        user.setPreferredCountry(body.preferredCountry().trim().toUpperCase());
        return toResponseDTO(usersRepository.save(user));
    }

    @Transactional
    public UserResponseDTO updateMyProviders(UUID userId, UpdateProvidersDTO body) {
        User user = findByIdWithProvidersOrThrow(userId);
        Set<StreamingProvider> providers = streamingProviderService.findByIds(body.providerIds());
        user.getSubscribedProviders().clear();
        user.getSubscribedProviders().addAll(providers);
        return toResponseDTO(usersRepository.save(user));
    }

    public UserResponseDTO uploadMyAvatar(UUID userId, MultipartFile file) {
        User user = findByIdWithProvidersOrThrow(userId);
        String avatarUrl = cloudinaryUploader.uploadAvatar(file);
        user.setAvatarUrl(avatarUrl);
        return toResponseDTO(usersRepository.save(user));
    }

    public UserResponseDTO changeMyPassword(UUID userId, ChangePasswordDTO body) {
        User user = findByIdWithProvidersOrThrow(userId);
        if (!passwordEncoder.matches(body.currentPassword(), user.getPassword())) {
            throw new BadRequestException("La password attuale non è corretta");
        }
        if (passwordEncoder.matches(body.newPassword(), user.getPassword())) {
            throw new BadRequestException("La nuova password deve essere diversa da quella attuale");
        }
        user.setPassword(passwordEncoder.encode(body.newPassword()));
        User savedUser = usersRepository.save(user);
        mailgunSender.sendPasswordChangedEmail(savedUser);
        return toResponseDTO(savedUser);
    }

    // @Transactional mantiene aperta la sessione Hibernate durante page.map per leggere subscribedProviders (LAZY)
    @Transactional
    public Page<UserResponseDTO> findAll(int page, int size, String sortBy, String direction) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new BadRequestException("Parametro direction non valido: usa 'asc' oppure 'desc'");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Parametro sortBy non valido");
        }

        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        return usersRepository.findAll(pageable).map(this::toResponseDTO);
    }

    public UserResponseDTO getById(UUID userId) {
        User user = findByIdWithProvidersOrThrow(userId);
        return toResponseDTO(user);
    }

    public UserResponseDTO updateRole(UUID userId, UpdateRoleDTO body, UUID currentAdminId) {
        if (userId.equals(currentAdminId)) {
            throw new BadRequestException("Non puoi modificare il tuo stesso ruolo");
        }
        User user = findByIdWithProvidersOrThrow(userId);
        user.setRole(body.role());
        return toResponseDTO(usersRepository.save(user));
    }

    // Pulizia esplicita delle dipendenze prima dell'eliminazione (nessun CascadeType.REMOVE sulle entità)
    @Transactional
    public void findByIdAndDelete(UUID userId, UUID currentAdminId) {
        User user = findByIdWithProvidersOrThrow(userId);
        if (userId.equals(currentAdminId)) {
            throw new BadRequestException("Non puoi eliminare il tuo stesso account amministratore");
        }
        if (editorialCollectionsRepository.existsByCreatedById(userId)) {
            throw new BadRequestException("Impossibile eliminare un curator con collezioni editoriali attive: rimuovere prima le collezioni");
        }
        watchProgressRepository.deleteAll(watchProgressRepository.findAllByUserId(userId));

        List<UserList> userLists = userListsRepository.findAllByCreatedByIdWithMovies(userId);
        for (UserList list : userLists) {
            list.getMovies().clear();
        }
        userListsRepository.deleteAll(userLists);

        user.getSubscribedProviders().clear();
        usersRepository.delete(user);
    }

    private User findByIdWithProvidersOrThrow(UUID userId) {
        return usersRepository.findByIdWithProviders(userId)
                .orElseThrow(() -> new NotFoundException(userId));
    }

    public UserResponseDTO toResponseDTO(User user) {
        List<ProviderResponseDTO> providers = user.getSubscribedProviders().stream()
                .map(streamingProviderService::toResponseDTO)
                .toList();
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getDateOfBirth(),
                user.getPreferredCountry(),
                user.getRegistrationDate(),
                user.getRole(),
                providers
        );
    }
}
