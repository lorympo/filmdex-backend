package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.stats.*;
import lorenzomariapiscolla.filmdex.entities.*;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class StatsService {

    private final WatchProgressRepository watchProgressRepository;
    private final EditorialCollectionsRepository editorialCollectionsRepository;
    private final UsersRepository usersRepository;
    private final MoviesRepository moviesRepository;
    private final FilmListsRepository filmListsRepository;
    private final MovieAvailabilitiesRepository movieAvailabilitiesRepository;

    public StatsService(
            WatchProgressRepository watchProgressRepository,
            EditorialCollectionsRepository editorialCollectionsRepository,
            UsersRepository usersRepository,
            MoviesRepository moviesRepository,
            FilmListsRepository filmListsRepository,
            MovieAvailabilitiesRepository movieAvailabilitiesRepository
    ) {
        this.watchProgressRepository = watchProgressRepository;
        this.editorialCollectionsRepository = editorialCollectionsRepository;
        this.usersRepository = usersRepository;
        this.moviesRepository = moviesRepository;
        this.filmListsRepository = filmListsRepository;
        this.movieAvailabilitiesRepository = movieAvailabilitiesRepository;
    }

    public UserStatsResponseDTO getMyStats(UUID userId) {
        long planToWatchCount = watchProgressRepository.countByUserIdAndStatus(userId, WatchStatus.PLAN_TO_WATCH);
        long completedCount = watchProgressRepository.countByUserIdAndStatus(userId, WatchStatus.COMPLETED);

        Long watchedMinutes = watchProgressRepository.sumWatchedMinutesByUser(userId, WatchStatus.COMPLETED);
        long totalWatchedMinutes = watchedMinutes == null ? 0L : watchedMinutes;

        List<GenreMinutesStatDTO> minutesByGenre = watchProgressRepository
                .sumMinutesByGenreForUser(userId, WatchStatus.COMPLETED).stream()
                .map(row -> new GenreMinutesStatDTO(
                        (String) row[0],
                        toLong(row[1]),
                        toLong(row[2])
                ))
                .toList();

        return new UserStatsResponseDTO(planToWatchCount, completedCount, totalWatchedMinutes, minutesByGenre);
    }

    public CollectionStatsResponseDTO getCollectionStats(UUID collectionId) {
        EditorialCollection collection = editorialCollectionsRepository.findById(collectionId)
                .orElseThrow(() -> new NotFoundException(collectionId));

        List<Object[]> rows = editorialCollectionsRepository.getCollectionAggregatedStats(collectionId);
        Object[] row = rows.isEmpty() ? new Object[]{0L, null, null, null} : rows.get(0);

        return new CollectionStatsResponseDTO(
                collection.getId(),
                collection.getTitle(),
                toLong(row[0]),
                toRoundedDouble(row[1]),
                toRoundedDouble(row[2]),
                toRoundedDouble(row[3])
        );
    }

    public AdminStatsResponseDTO getAdminStats() {
        long totalUsers = usersRepository.count();
        long totalMovies = moviesRepository.count();

        long totalUserLists = 0L;
        long totalEditorialCollections = 0L;
        for (Object[] row : filmListsRepository.countByListType()) {
            if (UserList.class.equals(row[0])) {
                totalUserLists = toLong(row[1]);
            } else if (EditorialCollection.class.equals(row[0])) {
                totalEditorialCollections = toLong(row[1]);
            }
        }

        List<RoleCountStatDTO> usersByRole = usersRepository.countUsersByRole().stream()
                .map(row -> new RoleCountStatDTO((Role) row[0], toLong(row[1])))
                .toList();

        List<TopMovieStatDTO> mostTrackedMovies = watchProgressRepository.findMostTrackedMovies().stream()
                .limit(10)
                .map(row -> new TopMovieStatDTO((UUID) row[0], (String) row[1], toLong(row[2])))
                .toList();

        List<ProviderHighRatedStatDTO> topProvidersByHighRatedMovies = movieAvailabilitiesRepository
                .countHighRatedMoviesByProvider(70.0, "IT", AvailabilityType.FLATRATE).stream()
                .limit(10)
                .map(row -> new ProviderHighRatedStatDTO((String) row[0], toLong(row[1])))
                .toList();

        List<ProviderSubscribersStatDTO> mostSubscribedProviders = usersRepository
                .countSubscribersByProvider().stream()
                .limit(10)
                .map(row -> new ProviderSubscribersStatDTO((String) row[0], toLong(row[1])))
                .toList();

        return new AdminStatsResponseDTO(
                totalUsers,
                totalMovies,
                totalUserLists,
                totalEditorialCollections,
                usersByRole,
                mostTrackedMovies,
                topProvidersByHighRatedMovies,
                mostSubscribedProviders
        );
    }

    private long toLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private Double toRoundedDouble(Object value) {
        return value == null ? null : Math.round(((Number) value).doubleValue() * 10.0) / 10.0;
    }
}