package lorenzomariapiscolla.filmdex.entities;


import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "genres")
public class Genre {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private Integer tmdbGenreId;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    public Genre() {
    }

    public Genre(Integer tmdbGenreId, String name) {
        this.tmdbGenreId = tmdbGenreId;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public Integer getTmdbGenreId() {
        return tmdbGenreId;
    }

    public void setTmdbGenreId(Integer tmdbGenreId) {
        this.tmdbGenreId = tmdbGenreId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Genre{" +
                "id=" + id +
                ", tmdbGenreId=" + tmdbGenreId +
                ", name='" + name + '\'' +
                '}';
    }
}
