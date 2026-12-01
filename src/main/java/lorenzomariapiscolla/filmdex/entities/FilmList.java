package lorenzomariapiscolla.filmdex.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "film_lists")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "list_type")
public abstract class FilmList {

    @Id
    @GeneratedValue
    protected UUID id;

    @Column(nullable = false, length = 150)
    protected String title;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    protected User createdBy;

    @Column(nullable = false)
    protected LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "film_list_movies",
            joinColumns = @JoinColumn(name = "film_list_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "movie_id", nullable = false)
    )
    protected Set<Movie> movies = new HashSet<>();

    public FilmList() {
    }

    public FilmList(String title, User createdBy, LocalDateTime createdAt) {
        this.title = title;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Set<Movie> getMovies() {
        return movies;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "FilmList{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
