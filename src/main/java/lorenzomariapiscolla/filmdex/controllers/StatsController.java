package lorenzomariapiscolla.filmdex.controllers;

import lorenzomariapiscolla.filmdex.dto.stats.AdminStatsResponseDTO;
import lorenzomariapiscolla.filmdex.dto.stats.UserStatsResponseDTO;
import lorenzomariapiscolla.filmdex.entities.User;
import lorenzomariapiscolla.filmdex.services.StatsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats/me")
    public UserStatsResponseDTO getMyStats(@AuthenticationPrincipal User currentUser) {
        return statsService.getMyStats(currentUser.getId());
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasAuthority('ADMIN')")
    public AdminStatsResponseDTO getAdminStats() {
        return statsService.getAdminStats();
    }
}
