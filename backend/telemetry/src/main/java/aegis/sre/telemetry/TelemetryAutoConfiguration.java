package aegis.sre.telemetry;

import io.micrometer.observation.ObservationPredicate;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.server.observation.ServerRequestObservationContext;

/**
 * Nothing is exported unless the management.otlp.* endpoints are set, which
 * docker-compose.yml does. Running a service on its own needs no collector.
 */
@AutoConfiguration
public class TelemetryAutoConfiguration {

    /** Connects the OTEL appender in logback-spring.xml to Spring's OpenTelemetry. */
    @Bean
    InitializingBean openTelemetryLogAppender(ObjectProvider<OpenTelemetry> openTelemetry) {
        return () -> openTelemetry.ifAvailable(OpenTelemetryAppender::install);
    }

    /** Health checks run every few seconds and would bury the real requests. */
    @Bean
    ObservationPredicate ignoreActuatorRequests() {
        return (name, context) -> !(context instanceof ServerRequestObservationContext request
                && request.getCarrier().getRequestURI().startsWith("/actuator"));
    }
}
