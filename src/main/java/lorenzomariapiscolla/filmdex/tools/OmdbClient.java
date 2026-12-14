package lorenzomariapiscolla.filmdex.tools;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import kong.unirest.core.json.JSONObject;
import lorenzomariapiscolla.filmdex.dto.external.OmdbRatingsData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OmdbClient {

    private final String omdbApiKey;

    public OmdbClient(@Value("${omdb.apikey}") String omdbApiKey) {
        this.omdbApiKey = omdbApiKey;
    }

    public OmdbRatingsData getRatingsByImdbId(String imdbId) {
        if (imdbId == null || imdbId.isBlank()) {
            return new OmdbRatingsData(null, null);
        }

        try {
            HttpResponse<JsonNode> response = Unirest.get("https://www.omdbapi.com/")
                    .queryString("i", imdbId)
                    .queryString("apikey", omdbApiKey)
                    .asJson();

            if (!response.isSuccess() || response.getBody() == null || response.getBody().getObject() == null) {
                return new OmdbRatingsData(null, null);
            }

            JSONObject json = response.getBody().getObject();
            if (!"True".equalsIgnoreCase(safeString(json, "Response"))) {
                return new OmdbRatingsData(null, null);
            }

            Double imdbRating = null;
            String rawImdb = safeString(json, "imdbRating");
            if (rawImdb != null) {
                try {
                    imdbRating = Double.parseDouble(rawImdb);
                } catch (NumberFormatException ignored) {
                }
            }

            Integer metascore = null;
            String rawMetascore = safeString(json, "Metascore");
            if (rawMetascore != null) {
                try {
                    metascore = Integer.parseInt(rawMetascore);
                } catch (NumberFormatException ignored) {
                }
            }

            return new OmdbRatingsData(imdbRating, metascore);
        } catch (Exception ex) {
            System.out.println("Errore chiamata OMDb per " + imdbId);
            return new OmdbRatingsData(null, null);
        }
    }

    private String safeString(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) {
            return null;
        }
        String val = obj.optString(key, "").trim();
        return (val.isEmpty() || "null".equalsIgnoreCase(val) || "N/A".equalsIgnoreCase(val)) ? null : val;
    }
}