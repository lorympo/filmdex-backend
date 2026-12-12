package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.UserList;
import lorenzomariapiscolla.filmdex.repositories.UserListsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserListService {

    private final UserListsRepository userListsRepository;

    public UserListService(UserListsRepository userListsRepository) {
        this.userListsRepository = userListsRepository;
    }

    public UserList createDefaultWatchlist(User user) {
        UserList watchlist = new UserList("Watchlist", user, LocalDateTime.now(), true, null);
        return userListsRepository.save(watchlist);
    }
}
