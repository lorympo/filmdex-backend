package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.entities.EditorialCollection;
import lorenzomariapiscolla.filmdex.entities.Movie;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.entities.WatchProgress;
import lorenzomariapiscolla.filmdex.services.EditorialCollectionService;
import lorenzomariapiscolla.filmdex.services.WatchProgressService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class CollectionsGraphQLController {

    private final EditorialCollectionService editorialCollectionService;
    private final WatchProgressService watchProgressService;

    public CollectionsGraphQLController(EditorialCollectionService editorialCollectionService, WatchProgressService watchProgressService) {
        this.editorialCollectionService = editorialCollectionService;
        this.watchProgressService = watchProgressService;
    }

    @QueryMapping
    public List<EditorialCollection> editorialCollections(@Argument Integer page, @Argument Integer size) {
        return editorialCollectionService.findAllEntities(
                page == null ? 0 : page,
                size == null ? 10 : size
        );
    }

    @SchemaMapping(typeName = "EditorialCollection", field = "curatorName")
    public String curatorName(EditorialCollection collection) {
        return collection.getCreatedBy().getFirstName() + " " + collection.getCreatedBy().getLastName();
    }

    @SchemaMapping(typeName = "EditorialCollection", field = "movies")
    public List<Movie> movies(EditorialCollection collection) {
        return editorialCollectionService.getMoviesByCollectionId(collection.getId());
    }

    @QueryMapping
    public List<WatchProgress> myWatchProgress(@AuthenticationPrincipal User currentUser) {
        return watchProgressService.findAllEntitiesByUserId(currentUser.getId());
    }
}
