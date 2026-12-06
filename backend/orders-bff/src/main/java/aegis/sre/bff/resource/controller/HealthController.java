package aegis.sre.bff.resource.controller;

import aegis.sre.bff.core.ServiceHealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/bff")
public class HealthController {

    private final ServiceHealthService healthService;

    public HealthController(ServiceHealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return healthService.getHealth();
    }
}
