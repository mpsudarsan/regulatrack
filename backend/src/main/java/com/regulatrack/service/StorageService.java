package com.regulatrack.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Storage service providing hybrid support:
 * Uploads to AWS S3 bucket if enabled and configured;
 * otherwise safely archives files to a local directory ("./reports").
 */
@Service
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);

    private final S3Client s3Client;

    @Value("${aws.s3.enabled:false}")
    private boolean s3Enabled;

    @Value("${aws.s3.bucket:regulatrack-compliance-reports}")
    private String bucketName;

    @Value("${storage.local-dir:./reports}")
    private String localDir;

    public StorageService(ObjectProvider<S3Client> s3ClientProvider) {
        this.s3Client = s3ClientProvider != null ? s3ClientProvider.getIfAvailable() : null;
    }

    /**
     * Stores a file byte array and returns the storage reference path or S3 key.
     */
    public String storeFile(String fileName, byte[] content) throws IOException {
        if (s3Enabled && s3Client != null) {
            try {
                String s3Key = "reports/" + fileName;
                PutObjectRequest putRequest = PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(s3Key)
                        .contentType("application/pdf")
                        .build();

                s3Client.putObject(putRequest, RequestBody.fromBytes(content));
                log.info("Uploaded report to AWS S3: s3://{}/{}", bucketName, s3Key);
                return "s3://" + bucketName + "/" + s3Key;
            } catch (Exception e) {
                log.warn("S3 upload failed: {}. Falling back to local storage.", e.getMessage());
            }
        }

        // Local filesystem fallback
        Path directoryPath = Paths.get(localDir);
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
        }

        Path targetPath = directoryPath.resolve(fileName);
        Files.write(targetPath, content);
        log.info("Saved report to local directory: {}", targetPath.toAbsolutePath());
        return targetPath.toAbsolutePath().toString();
    }

    /**
     * Reads file content by storage path or S3 key.
     */
    public byte[] readFile(String storagePath) throws IOException {
        if (storagePath.startsWith("s3://") && s3Client != null) {
            String withoutPrefix = storagePath.substring(5);
            int slashIndex = withoutPrefix.indexOf('/');
            String bucket = withoutPrefix.substring(0, slashIndex);
            String key = withoutPrefix.substring(slashIndex + 1);

            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build();

            ResponseBytes<GetObjectResponse> bytes = s3Client.getObjectAsBytes(getRequest);
            return bytes.asByteArray();
        }

        // Local file read
        Path path = Paths.get(storagePath);
        if (!Files.exists(path)) {
            // Check in local directory directly by filename
            Path relativePath = Paths.get(localDir).resolve(path.getFileName());
            if (Files.exists(relativePath)) {
                return Files.readAllBytes(relativePath);
            }
            throw new IOException("Report file not found at path: " + storagePath);
        }
        return Files.readAllBytes(path);
    }
}
