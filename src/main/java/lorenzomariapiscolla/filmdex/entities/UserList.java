package lorenzomariapiscolla.filmdex.entities;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_lists")
@DiscriminatorValue("user_list")
public class UserList extends FilmList {

    @Column(nullable = false)
    private boolean defaultWatchlist;

    @Column(length = 2000)
    private String personalNotes;

    public UserList() {
    }

    public UserList(String title, User createdBy, LocalDateTime createdAt, boolean defaultWatchlist, String personalNotes) {
        super(title, createdBy, createdAt);
        this.defaultWatchlist = defaultWatchlist;
        this.personalNotes = personalNotes;
    }

    public boolean isDefaultWatchlist() {
        return defaultWatchlist;
    }

    public void setDefaultWatchlist(boolean defaultWatchlist) {
        this.defaultWatchlist = defaultWatchlist;
    }

    public String getPersonalNotes() {
        return personalNotes;
    }

    public void setPersonalNotes(String personalNotes) {
        this.personalNotes = personalNotes;
    }

    @Override
    public String toString() {
        return "UserList{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", createdAt=" + createdAt +
                ", defaultWatchlist=" + defaultWatchlist +
                ", personalNotes='" + personalNotes + '\'' +
                '}';
    }
}
