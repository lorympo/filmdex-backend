package lorenzomariapiscolla.filmdex.dto.users;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record UpdateProvidersDTO(
        @NotNull(message = "La lista dei provider è obbligatoria")
        List<UUID> providerIds
) {
}
