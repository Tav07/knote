package io.learnk8s.knote;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.beans.factory.annotation.Value;
import lombok.*;

@ConfigurationProperties(prefix = "knote")
@Getter
@Setter
public class KnoteProperties {
    
    @Value("${uploadDir:/tmp/uploads/}")
    private String uploadDir;
    
    @Value("${minio.enabled:true}")
    private boolean minioEnabled;
}