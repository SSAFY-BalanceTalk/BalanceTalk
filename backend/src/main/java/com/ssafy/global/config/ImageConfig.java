package com.ssafy.global.config;

import com.ssafy.global.image.ImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;

/**
 * /api/images/topics/** 는 업로드 폴더, /api/images/cards/** 는 jar에 든 기본 카드 이미지(resources/images/cards)를 보여 준다.
 */
@Configuration
@RequiredArgsConstructor
public class ImageConfig implements WebMvcConfigurer {

    private final ImageStorage imageStorage;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/images/**")
                .addResourceLocations(imageStorage.getRoot().toUri().toString(), "classpath:/images/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic());
    }
}
