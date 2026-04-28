package io.learnk8s.knote;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(KnoteProperties.class)
public class KnoteConfig implements WebMvcConfigurer {
    
    @Autowired
    private KnoteProperties properties;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Local uploads handler (fallback)
        registry
            .addResourceHandler("/uploads/**")
            .addResourceLocations("file:" + properties.getUploadDir())
            .setCachePeriod(3600)
            .resourceChain(true);
    }
}