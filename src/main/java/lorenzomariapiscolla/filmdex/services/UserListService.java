package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.lists.NewUserListDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UpdateUserListDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UserListDetailResponseDTO;
import lorenzomariapiscolla.filmdex.dto.lists.UserListSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.MovieSummaryResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.UserList;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.ForbiddenException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.UserListsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserListService {

    private final UserListsRepository userListsRepository;
    private final MovieService movieService;

    public UserListService(UserListsRepository userListsRepository, MovieService movieService) {
        this.userListsRepository = userListsRepository;
        this.movieService = movieService;
    }

    public UserList createDefaultWatchlist(User user) {
        UserList watchlist = new UserList("Watchlist", user, LocalDateTime.now(), true, null);
        return userListsRepository.save(watchlist);
    }

    @Transactional
    public List<UserListSummaryResponseDTO> getMyLists(UUID userId) {
        return userListsRepository.findAllByCreatedByIdWithMovies(userId).stream()
                .map(this::toSummaryResponseDTO)
                .toList();
    }

    @Transactional
    public UserListDetailResponseDTO getById(UUID listId, User currentUser) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);
        return toDetailResponseDTO(list);
    }

    public UserListDetailResponseDTO createList(User currentUser, NewUserListDTO body) {
        String normalizedNotes = (body.personalNotes() != null && !body.personalNotes().isBlank())
                ? body.personalNotes().trim()
                : null;
        UserList list = new UserList(body.title().trim(), currentUser, LocalDateTime.now(), false, normalizedNotes);
        return toDetailResponseDTO(userListsRepository.save(list));
    }

    @Transactional
    public UserListDetailResponseDTO findByIdAndUpdate(UUID listId, User currentUser, UpdateUserListDTO body) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);

        list.setTitle(body.title().trim());
        String normalizedNotes = (body.personalNotes() != null && !body.personalNotes().isBlank())
                ? body.personalNotes().trim()
                : null;
        list.setPersonalNotes(normalizedNotes);

        return toDetailResponseDTO(userListsRepository.save(list));
    }

    @Transactional
    public UserListDetailResponseDTO addMovie(UUID listId, UUID movieId, User currentUser) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);

        boolean alreadyPresent = list.getMovies().stream().anyMatch(m -> m.getId().equals(movieId));
        if (alreadyPresent) {
            throw new BadRequestException("Il film è già presente nella lista");
        }

        Movie movie = movieService.findById(movieId);
        list.getMovies().add(movie);
        return toDetailResponseDTO(userListsRepository.save(list));
    }

    @Transactional
    public UserListDetailResponseDTO addMovieByTmdbId(UUID listId, Long tmdbId, User currentUser) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);

        Movie movie = movieService.importOrGetEntityByTmdbId(tmdbId);
        boolean alreadyPresent = list.getMovies().stream().anyMatch(m -> m.getId().equals(movie.getId()));
        if (alreadyPresent) {
            throw new BadRequestException("Il film è già presente nella lista");
        }

        list.getMovies().add(movie);
        return toDetailResponseDTO(userListsRepository.save(list));
    }

    @Transactional
    public void removeMovie(UUID listId, UUID movieId, User currentUser) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);

        boolean removed = list.getMovies().removeIf(m -> m.getId().equals(movieId));
        if (!removed) {
            throw new NotFoundException("Film non presente nella lista");
        }
        userListsRepository.save(list);
    }

    @Transactional
    public void findByIdAndDelete(UUID listId, User currentUser) {
        UserList list = userListsRepository.findByIdWithMovies(listId)
                .orElseThrow(() -> new NotFoundException(listId));
        verifyOwnership(list, currentUser);

        if (list.isDefaultWatchlist()) {
            throw new BadRequestException("Non è possibile eliminare la Watchlist predefinita");
        }

        list.getMovies().clear();
        userListsRepository.delete(list);
    }

    private void verifyOwnership(UserList list, User currentUser) {
        if (!list.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Non hai i permessi per accedere a questa lista");
        }
    }

    private UserListSummaryResponseDTO toSummaryResponseDTO(UserList list) {
        return new UserListSummaryResponseDTO(
                list.getId(),
                list.getTitle(),
                list.isDefaultWatchlist(),
                list.getPersonalNotes(),
                list.getCreatedAt(),
                list.getMovies().size()
        );
    }

    private UserListDetailResponseDTO toDetailResponseDTO(UserList list) {
        List<MovieSummaryResponseDTO> movies = list.getMovies().stream()
                .map(movieService::toSummaryResponseDTO)
                .toList();
        return new UserListDetailResponseDTO(
                list.getId(),
                list.getTitle(),
                list.isDefaultWatchlist(),
                list.getPersonalNotes(),
                list.getCreatedAt(),
                movies
        );
    }
}
