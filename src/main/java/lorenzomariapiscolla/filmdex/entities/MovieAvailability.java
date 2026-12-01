package lorenzomariapiscolla.filmdex.entities;


import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "movie_availabilities")
public class MovieAvailability {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "provider_id", nullable = false)
    private StreamingProvider provider;

    @Column(nullable = false, length = 2)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AvailabilityType availabilityType;

    @Column(length = 500)
    private String providerLink;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public MovieAvailability() {
    }

    public MovieAvailability(Movie movie, StreamingProvider provider, String countryCode, AvailabilityType availabilityType, String providerLink, LocalDateTime updatedAt) {
        this.movie = movie;
        this.provider = provider;
        this.countryCode = countryCode;
        this.availabilityType = availabilityType;
        this.providerLink = providerLink;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public StreamingProvider getProvider() {
        return provider;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public AvailabilityType getAvailabilityType() {
        return availabilityType;
    }

    public void setAvailabilityType(AvailabilityType availabilityType) {
        this.availabilityType = availabilityType;
    }

    public String getProviderLink() {
        return providerLink;
    }

    public void setProviderLink(String providerLink) {
        this.providerLink = providerLink;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "MovieAvailability{" +
                "id=" + id +
                ", countryCode='" + countryCode + '\'' +
                ", availabilityType=" + availabilityType +
                ", providerLink='" + providerLink + '\'' +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
