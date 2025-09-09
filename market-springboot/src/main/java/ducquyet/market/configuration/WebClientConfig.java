package ducquyet.market.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient facebookWebClient() {
        return WebClient.create("https://www.graph.facebook.com");
    }
    @Bean
    public WebClient googleWebClient() {
        return WebClient.create("https://oauth2.googleapis.com");
    }
}
