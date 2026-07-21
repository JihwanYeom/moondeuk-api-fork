package kr.moondeuk.api.review.infrastructure.ai.bedrock;

import kr.moondeuk.api.review.infrastructure.S3.PrivateS3ContentReader;
import kr.moondeuk.api.review.infrastructure.S3.PrivateS3ContentWriter;
import kr.moondeuk.api.review.infrastructure.S3.S3ContentReader;
import kr.moondeuk.api.review.infrastructure.S3.S3ContentWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
public class BedrockConfig {

    @Bean
    public S3Presigner s3Presigner(@Value("${app.ai.bedrock.aws.region}") String region) {
        return S3Presigner.builder()
                .region(Region.of(region))
                .build();
    }

    @Bean
    public S3Utilities s3Utilities(@Value("${app.ai.bedrock.aws.region}") String region) {
        return S3Utilities.builder()
                .region(Region.of(region))
                .build();
    }

    @Bean
    public BedrockRuntimeClient bedrockRuntimeClient(@Value("${app.ai.bedrock.aws.region}") String region) {
        return BedrockRuntimeClient.builder()
                .credentialsProvider(DefaultCredentialsProvider.builder().build())
                .region(Region.of(region))
                .build();
    }

    @Bean
    public S3Client s3Client(@Value("${app.ai.bedrock.aws.region}") String region) {
        return S3Client.builder()
                .credentialsProvider(DefaultCredentialsProvider.builder().build())
                .region(Region.of(region))
                .build();
    }

    @Bean
    public S3ContentReader s3ContentReader(S3Client s3Client) {
        return new PrivateS3ContentReader(s3Client);
    }

    @Bean
    public S3ContentWriter s3ContentWriter(S3Client s3Client, @Value("${app.s3.bucket}") String bucket) {
        return new PrivateS3ContentWriter(s3Client, bucket);
    }
}
