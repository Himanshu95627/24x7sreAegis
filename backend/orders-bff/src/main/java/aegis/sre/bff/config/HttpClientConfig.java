package aegis.sre.bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

    @Bean
    public RestClient catalogRestClient(
            RestClient.Builder builder,
            @Value("${aegis.services.catalog.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }

    @Bean
    public RestClient ordersRestClient(
            RestClient.Builder builder,
            @Value("${aegis.services.orders.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }

    @Bean
    public RestClient paymentsRestClient(
            RestClient.Builder builder,
            @Value("${aegis.services.payments.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }
}
