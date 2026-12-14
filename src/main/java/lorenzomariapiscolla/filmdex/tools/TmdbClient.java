package lorenzomariapiscolla.filmdex.tools;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import kong.unirest.core.UnirestException;
import kong.unirest.core.json.JSONArray;
import kong.unirest.core.json.JSONObject;
import lorenzomariapiscolla.filmdex.dto.external.TmdbGenreData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbMovieData;
import lorenzomariapiscolla.filmdex.dto.external.TmdbProviderItemData;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchItemResponseDTO;
import lorenzomariapiscolla.filmdex.dto.movies.TmdbSearchPageResponseDTO;
import lorenzomariapiscolla.filmdex.entities.AvailabilityType;
import lorenzomariapiscolla.filmdex.exceptions.ExternalApiException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class TmdbClient {

    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String IMAGE_W500 = "https://image.tmdb.org/t/p/w500";
    private static final String IMAGE_ORIGINAL = "https://image.tmdb.org/t/p/original";
    private static final List<String> SUPPORTED_COUNTRIES = List.of("IT", "US", "GB", "FR", "DE", "ES");

    private final String tmdbToken;

    public TmdbClient(@Value("${tmdb.token}") String tmdbToken) {
        this.tmdbToken = tmdbToken;
    }

    public TmdbSearchPageResponseDTO searchMovies(String query, int page) {
        HttpResponse<JsonNode> response;
        try {
            response = Unirest.get(BASE_URL + "/search/movie")
                    .header("Authorization", "Bearer " + tmdbToken)
                    .header("Accept", "application/json")
                    .queryString("query", query)
                    .queryString("language", "it-IT")
                    .queryString("page", page)
                    .asJson();
        } catch (UnirestException ex) {
            throw new ExternalApiException("Errore di rete verso TMDB");
        }

        if (!response.isSuccess()) {
            throw new ExternalApiException("Errore risposta TMDB: HTTP " + response.getStatus());
        }
        if (response.getBody() == null || response.getBody().getObject() == null) {
            throw new ExternalApiException("Risposta vuota da TMDB");
        }

        JSONObject root = response.getBody().getObject();
        int currentPage = root.optInt("page", page);
        int totalPages = root.optInt("total_pages", 0);
        int totalResults = root.optInt("total_results", 0);

        List<TmdbSearchItemResponseDTO> items = new ArrayList<>();
        JSONArray resultsArray = root.optJSONArray("results");
        if (resultsArray != null) {
            for (int i = 0; i < resultsArray.length(); i++) {
                JSONObject item = resultsArray.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                long id = item.optLong("id", 0L);
                if (id <= 0) {
                    continue;
                }
                String title = safeString(item, "title");
                String originalTitle = safeString(item, "original_title");
                String overview = safeString(item, "overview");
                String releaseDate = safeString(item, "release_date");
                String posterPath = safeString(item, "poster_path");
                String posterUrl = posterPath != null ? IMAGE_W500 + posterPath : null;

                items.add(new TmdbSearchItemResponseDTO(
                        id, title, originalTitle, overview, releaseDate, posterUrl, false
                ));
            }
        }

        return new TmdbSearchPageResponseDTO(currentPage, totalPages, totalResults, items);
    }

    public TmdbMovieData getMovieDetails(Long tmdbId) {
        HttpResponse<JsonNode> response;
        try {
            response = Unirest.get(BASE_URL + "/movie/" + tmdbId)
                    .header("Authorization", "Bearer " + tmdbToken)
                    .header("Accept", "application/json")
                    .queryString("language", "it-IT")
                    .queryString("include_video_language", "it,en,null")
                    .queryString("append_to_response", "videos,watch/providers,external_ids,credits")
                    .asJson();
        } catch (UnirestException ex) {
            throw new ExternalApiException("Errore di rete verso TMDB");
        }

        if (response.getStatus() == 404) {
            throw new NotFoundException("Film con tmdbId " + tmdbId + " non trovato su TMDB");
        }
        if (!response.isSuccess()) {
            throw new ExternalApiException("Errore risposta TMDB: HTTP " + response.getStatus());
        }
        if (response.getBody() == null || response.getBody().getObject() == null) {
            throw new ExternalApiException("Risposta vuota da TMDB");
        }

        JSONObject root = response.getBody().getObject();

        String originalTitle = truncate(safeString(root, "original_title"), 255);
        String rawTitle = safeString(root, "title");
        if (rawTitle == null) {
            rawTitle = originalTitle != null ? originalTitle : "Titolo sconosciuto";
        }
        String title = truncate(rawTitle, 255);
        String overview = truncate(safeString(root, "overview"), 2000);

        String posterPath = safeString(root, "poster_path");
        String posterUrl = posterPath != null ? IMAGE_W500 + posterPath : null;

        String backdropPath = safeString(root, "backdrop_path");
        String backdropUrl = backdropPath != null ? IMAGE_ORIGINAL + backdropPath : null;

        String imdbId = safeString(root, "imdb_id");
        if (imdbId == null) {
            imdbId = safeString(root.optJSONObject("external_ids"), "imdb_id");
        }

        LocalDate releaseDate = null;
        String rawDate = safeString(root, "release_date");
        if (rawDate != null) {
            try {
                releaseDate = LocalDate.parse(rawDate);
            } catch (DateTimeParseException ignored) {
            }
        }

        Integer runtimeMinutes = null;
        if (!root.isNull("runtime") && root.optInt("runtime", 0) > 0) {
            runtimeMinutes = root.getInt("runtime");
        }

        List<TmdbGenreData> genres = extractGenres(root);
        String trailerUrl = extractTrailerUrl(root);
        String director = extractDirector(root);
        List<TmdbProviderItemData> availabilities = extractAvailabilities(root);

        return new TmdbMovieData(
                tmdbId,
                imdbId,
                title,
                originalTitle,
                overview,
                releaseDate,
                runtimeMinutes,
                director,
                posterUrl,
                backdropUrl,
                trailerUrl,
                genres,
                availabilities
        );
    }

    private List<TmdbGenreData> extractGenres(JSONObject root) {
        List<TmdbGenreData> genres = new ArrayList<>();
        JSONArray genresArray = root.optJSONArray("genres");
        if (genresArray == null) {
            return genres;
        }
        for (int i = 0; i < genresArray.length(); i++) {
            JSONObject g = genresArray.optJSONObject(i);
            if (g == null) {
                continue;
            }
            int id = g.optInt("id", 0);
            String name = safeString(g, "name");
            if (id > 0 && name != null) {
                genres.add(new TmdbGenreData(id, truncate(name, 100)));
            }
        }
        return genres;
    }

    private String extractTrailerUrl(JSONObject root) {
        JSONObject videos = root.optJSONObject("videos");
        if (videos == null) {
            return null;
        }
        JSONArray results = videos.optJSONArray("results");
        if (results == null) {
            return null;
        }

        String italianTrailerKey = null;
        String anyTrailerKey = null;
        String anyTeaserKey = null;

        for (int i = 0; i < results.length(); i++) {
            JSONObject v = results.optJSONObject(i);
            if (v == null) {
                continue;
            }
            String site = safeString(v, "site");
            String key = safeString(v, "key");
            String type = safeString(v, "type");
            String lang = safeString(v, "iso_639_1");

            if (!"YouTube".equalsIgnoreCase(site) || key == null) {
                continue;
            }

            if ("Trailer".equalsIgnoreCase(type)) {
                if ("it".equalsIgnoreCase(lang) && italianTrailerKey == null) {
                    italianTrailerKey = key;
                }
                if (anyTrailerKey == null) {
                    anyTrailerKey = key;
                }
            } else if ("Teaser".equalsIgnoreCase(type) && anyTeaserKey == null) {
                anyTeaserKey = key;
            }
        }

        String chosenKey = italianTrailerKey != null ? italianTrailerKey
                : (anyTrailerKey != null ? anyTrailerKey : anyTeaserKey);
        return chosenKey != null ? "https://www.youtube.com/watch?v=" + chosenKey : null;
    }

    private String extractDirector(JSONObject root) {
        JSONObject credits = root.optJSONObject("credits");
        if (credits == null) {
            return null;
        }
        JSONArray crew = credits.optJSONArray("crew");
        if (crew == null) {
            return null;
        }

        List<String> directors = new ArrayList<>();
        for (int i = 0; i < crew.length(); i++) {
            JSONObject c = crew.optJSONObject(i);
            if (c == null) {
                continue;
            }
            if ("Director".equalsIgnoreCase(safeString(c, "job"))) {
                String name = safeString(c, "name");
                if (name != null) {
                    directors.add(name);
                }
            }
        }

        List<String> uniqueDirectors = directors.stream().distinct().toList();
        if (uniqueDirectors.isEmpty()) {
            return null;
        }
        return truncate(String.join(", ", uniqueDirectors), 255);
    }

    private List<TmdbProviderItemData> extractAvailabilities(JSONObject root) {
        List<TmdbProviderItemData> availabilities = new ArrayList<>();
        JSONObject watchProviders = root.optJSONObject("watch/providers");
        if (watchProviders == null) {
            return availabilities;
        }
        JSONObject results = watchProviders.optJSONObject("results");
        if (results == null) {
            return availabilities;
        }

        Set<String> seen = new HashSet<>();
        for (String countryCode : SUPPORTED_COUNTRIES) {
            JSONObject countryObj = results.optJSONObject(countryCode);
            if (countryObj == null) {
                continue;
            }
            String providerLink = safeString(countryObj, "link");
            addProvidersForType(countryObj.optJSONArray("flatrate"), countryCode, AvailabilityType.FLATRATE, providerLink, seen, availabilities);
            addProvidersForType(countryObj.optJSONArray("rent"), countryCode, AvailabilityType.RENT, providerLink, seen, availabilities);
            addProvidersForType(countryObj.optJSONArray("buy"), countryCode, AvailabilityType.BUY, providerLink, seen, availabilities);
        }

        return availabilities;
    }

    private void addProvidersForType(
            JSONArray array,
            String countryCode,
            AvailabilityType type,
            String providerLink,
            Set<String> seen,
            List<TmdbProviderItemData> target
    ) {
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject p = array.optJSONObject(i);
            if (p == null) {
                continue;
            }
            int providerId = p.optInt("provider_id", 0);
            String name = safeString(p, "provider_name");
            if (providerId <= 0 || name == null) {
                continue;
            }

            String key = providerId + "-" + countryCode + "-" + type.name();
            if (!seen.add(key)) {
                continue;
            }

            String logoPath = safeString(p, "logo_path");
            String logoUrl = logoPath != null ? IMAGE_ORIGINAL + logoPath : null;

            target.add(new TmdbProviderItemData(
                    providerId,
                    truncate(name, 100),
                    logoUrl,
                    countryCode,
                    type,
                    providerLink
            ));
        }
    }

    private String safeString(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) {
            return null;
        }
        String val = obj.optString(key, "").trim();
        return (val.isEmpty() || "null".equalsIgnoreCase(val) || "N/A".equalsIgnoreCase(val)) ? null : val;
    }

    private String truncate(String val, int maxLen) {
        return (val == null || val.length() <= maxLen) ? val : val.substring(0, maxLen);
    }
}