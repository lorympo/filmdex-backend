package lorenzomariapiscolla.filmdex.entities;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "editorial_collections")
@DiscriminatorValue("editorial_collection")
public class EditorialCollection extends FilmList {
    @Column(nullable = false, length = 2000)
    private String description;

    @Column(length = 500)
    private String coverImageUrl;

    @Column(nullable = false, length = 100)
    private String themeCategory;

    @Column(nullable = false)
    private boolean featured;

    public EditorialCollection() {
    }

    public EditorialCollection(String title, User createdBy, LocalDateTime createdAt, String description, String coverImageUrl, String themeCategory, boolean featured) {
        super(title, createdBy, createdAt);
        this.description = description;
        this.coverImageUrl = coverImageUrl;
        this.themeCategory = themeCategory;
        this.featured = featured;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getThemeCategory() {
        return themeCategory;
    }

    public void setThemeCategory(String themeCategory) {
        this.themeCategory = themeCategory;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    @Override
    public String toString() {
        return "EditorialCollection{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", createdAt=" + createdAt +
                ", description='" + description + '\'' +
                ", coverImageUrl='" + coverImageUrl + '\'' +
                ", themeCategory='" + themeCategory + '\'' +
                ", featured=" + featured +
                '}';
    }
}
