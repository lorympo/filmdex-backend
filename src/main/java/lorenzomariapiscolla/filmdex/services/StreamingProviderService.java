package lorenzomariapiscolla.filmdex.services;

import lorenzomariapiscolla.filmdex.dto.users.ProviderResponseDTO;
import lorenzomariapiscolla.filmdex.entities.StreamingProvider;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.NotFoundException;
import lorenzomariapiscolla.filmdex.repositories.StreamingProvidersRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class StreamingProviderService {

    private final StreamingProvidersRepository streamingProvidersRepository;

    public StreamingProviderService(StreamingProvidersRepository streamingProvidersRepository) {
        this.streamingProvidersRepository = streamingProvidersRepository;
    }

    public StreamingProvider findOrCreate(Integer tmdbProviderId, String name, String logoUrl) {
        return streamingProvidersRepository.findByTmdbProviderId(tmdbProviderId)
                .orElseGet(() -> streamingProvidersRepository.save(new StreamingProvider(tmdbProviderId, name, logoUrl)));
    }

    public Set<StreamingProvider> findByIds(List<UUID> ids) {
        if (ids.isEmpty()) {
            return Set.of();
        }
        for (UUID id : ids) {
            if (id == null) {
                throw new BadRequestException("La lista dei provider non può contenere valori null");
            }
        }
        Set<UUID> uniqueIds = new HashSet<>(ids);
        List<StreamingProvider> found = streamingProvidersRepository.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw new NotFoundException("Uno o più provider streaming selezionati non esistono");
        }
        return new HashSet<>(found);
    }

    public List<ProviderResponseDTO> findAll() {
        return streamingProvidersRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public ProviderResponseDTO toResponseDTO(StreamingProvider provider) {
        return new ProviderResponseDTO(
                provider.getId(),
                provider.getTmdbProviderId(),
                provider.getName(),
                provider.getLogoUrl()
        );
    }
}
