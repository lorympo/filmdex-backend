package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.users.ProviderResponseDTO;
import lorenzomariapiscolla.filmdex.services.StreamingProviderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/providers")
public class ProvidersController {

    private final StreamingProviderService streamingProviderService;

    public ProvidersController(StreamingProviderService streamingProviderService) {
        this.streamingProviderService = streamingProviderService;
    }

    @GetMapping
    public List<ProviderResponseDTO> findAll() {
        return streamingProviderService.findAll();
    }
}
