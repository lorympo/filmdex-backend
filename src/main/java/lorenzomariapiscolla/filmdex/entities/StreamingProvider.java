package lorenzomariapiscolla.filmdex.entities;


import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "streaming_providers")
public class StreamingProvider {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private Integer tmdbProviderId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String logoUrl;

    public StreamingProvider() {
    }

    public StreamingProvider(Integer tmdbProviderId, String name, String logoUrl) {
        this.tmdbProviderId = tmdbProviderId;
        this.name = name;
        this.logoUrl = logoUrl;
    }

    public UUID getId() {
        return id;
    }

    public Integer getTmdbProviderId() {
        return tmdbProviderId;
    }

    public void setTmdbProviderId(Integer tmdbProviderId) {
        this.tmdbProviderId = tmdbProviderId;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "StreamingProvider{" +
                "id=" + id +
                ", tmdbProviderId=" + tmdbProviderId +
                ", name='" + name + '\'' +
                ", logoUrl='" + logoUrl + '\'' +
                '}';
    }
}
