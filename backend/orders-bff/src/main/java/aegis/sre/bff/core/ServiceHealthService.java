package aegis.sre.bff.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ServiceHealthService {

    private static final Logger log =
            LoggerFactory.getLogger(ServiceHealthService.class);

    private final RestClient catalogClient;
    private final RestClient ordersClient;
    private final RestClient paymentsClient;

    public ServiceHealthService(
            @Qualifier("catalogRestClient") RestClient catalogClient,
            @Qualifier("ordersRestClient") RestClient ordersClient,
            @Qualifier("paymentsRestClient") RestClient paymentsClient) {

        this.catalogClient = catalogClient;
        this.ordersClient = ordersClient;
        this.paymentsClient = paymentsClient;
    }

    public Map<String, Object> getHealth() {
        Map<String, Object> health = new LinkedHashMap<>();

        health.put("catalog", check(catalogClient));
        health.put("orders", check(ordersClient));
        health.put("payments", check(paymentsClient));

        return health;
    }

    private Map<String, String> check(RestClient client) {
        try {
            client.get()
                    .uri("/actuator/health")
                    .retrieve()
                    .toBodilessEntity();

            return Map.of("status", "UP");

        } catch (Exception exception) {
            log.warn("event=bff.dependency.health_check_failed");
            return Map.of("status", "DOWN");
        }
    }
}
