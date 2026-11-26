package com.regulatrack.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Configuration for AWS S3 Client.
 * When aws.s3.enabled is false or credentials are placeholders,
 * local filesystem storage is utilized as a seamless fallback.
 */
@Configuration
public class AwsS3Config {

    private static final Logger log = LoggerFactory.getLogger(AwsS3Config.class);

    @Value("${aws.s3.enabled:false}")
    private boolean s3Enabled;

    @Value("${aws.s3.region:ap-south-1}")
    private String region;

    @Value("${aws.s3.access-key:YOUR_AWS_ACCESS_KEY}")
    private String accessKey;

    @Value("${aws.s3.secret-key:YOUR_AWS_SECRET_KEY}")
    private String secretKey;

    @Bean
    public S3Client s3Client() {
        if (!s3Enabled || "YOUR_AWS_ACCESS_KEY".equals(accessKey) || "YOUR_AWS_SECRET_KEY".equals(secretKey)) {
            log.info("AWS S3 is disabled or using placeholder credentials. Using local storage fallback.");
            return null;
        }

        try {
            log.info("Initializing AWS S3 client for region: {}", region);
            return S3Client.builder()
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(accessKey, secretKey)
                    ))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to initialize AWS S3 client: {}. Using local storage fallback.", e.getMessage());
            return null;
        }
    }
}
