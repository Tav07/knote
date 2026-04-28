package io.learnk8s.knote;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.minio.MinioClient;

@Configuration
public class MinioConfig {
    
    @Value("${minio.url:http://minio:9000}")
    private String minioUrl;
    
    @Value("${minio.access.key:mykey}")
    private String accessKey;
    
    @Value("${minio.secret.key:mysecret}")
    private String secretKey;
    
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(minioUrl)
                .credentials(accessKey, secretKey)
                .build();
    }
}