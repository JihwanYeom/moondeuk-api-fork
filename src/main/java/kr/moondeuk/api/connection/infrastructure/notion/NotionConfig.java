package kr.moondeuk.api.connection.infrastructure.notion;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(NotionProperties.class)
public class NotionConfig {

    @Bean
    public RestClient notionRestClient(NotionProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader("Notion-Version", properties.apiVersion())
                .build();
    }
}
