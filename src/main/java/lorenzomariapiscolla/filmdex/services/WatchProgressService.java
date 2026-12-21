package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.progress.UpdateWatchProgressDTO;
import lorenzomariapiscolla.filmdex.dto.progress.WatchProgressResponseDTO;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.WatchProgress;
import lorenzomariapiscolla.filmdex.entities.WatchStatus;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.WatchProgressRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class WatchProgressService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("updatedAt", "status");

    private final WatchProgressRepository watchProgressRepository;
    private final MovieService movieService;

    public WatchProgressService(WatchProgressRepository watchProgressRepository, MovieService movieService) {
        this.watchProgressRepository = watchProgressRepository;
        this.movieService = movieService;
    }

    @Transactional
    public Page<WatchProgressResponseDTO> getMyProgress(
            UUID userId,
            WatchStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new BadRequestException("Parametro direction non valido: usa 'asc' oppure 'desc'");
        }
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Parametro sortBy non valido");
        }

        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<WatchProgress> result = (status != null)
                ? watchProgressRepository.findByUserIdAndStatus(userId, status, pageable)
                : watchProgressRepository.findByUserId(userId, pageable);

        return result.map(this::toResponseDTO);
    }

    @Transactional
    public WatchProgressResponseDTO upsertProgress(User currentUser, UUID movieId, UpdateWatchProgressDTO body) {
        Optional<WatchProgress> existing = watchProgressRepository.findByUserIdAndMovieId(currentUser.getId(), movieId);
        if (existing.isPresent()) {
            WatchProgress progress = existing.get();
            progress.setStatus(body.status());
            progress.setUpdatedAt(LocalDateTime.now());
            return toResponseDTO(watchProgressRepository.save(progress));
        }

        Movie movie = movieService.findById(movieId);
        WatchProgress progress = new WatchProgress(currentUser, movie, body.status(), LocalDateTime.now());
        return toResponseDTO(watchProgressRepository.save(progress));
    }

    @Transactional
    public WatchProgressResponseDTO upsertProgressByTmdbId(User currentUser, Long tmdbId, UpdateWatchProgressDTO body) {
        Movie movie = movieService.importOrGetEntityByTmdbId(tmdbId);
        return upsertProgress(currentUser, movie.getId(), body);
    }

    @Transactional
    public void deleteProgress(UUID userId, UUID movieId) {
        WatchProgress progress = watchProgressRepository.findByUserIdAndMovieId(userId, movieId)
                .orElseThrow(() -> new NotFoundException("Progresso non trovato per il film con id " + movieId));
        watchProgressRepository.delete(progress);
    }

    public List<WatchProgress> findAllEntitiesByUserId(UUID userId) {
        return watchProgressRepository.findAllByUserIdWithMovieOrderByUpdatedAtDesc(userId);
    }

    private WatchProgressResponseDTO toResponseDTO(WatchProgress progress) {
        Movie movie = progress.getMovie();
        return new WatchProgressResponseDTO(
                progress.getId(),
                movie.getId(),
                movie.getTmdbId(),
                movie.getTitle(),
                movie.getPosterUrl(),
                movie.getRuntimeMinutes(),
                progress.getStatus(),
                progress.getUpdatedAt()
        );
    }
}
