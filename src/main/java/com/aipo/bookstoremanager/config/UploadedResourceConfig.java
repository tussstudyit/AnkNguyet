package com.aipo.bookstoremanager.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class UploadedResourceConfig implements WebMvcConfigurer {

    private final Path bookCoverDirectory;

    public UploadedResourceConfig(@Value("${bookstore.storage.book-cover-dir}") String bookCoverDirectory) {
        this.bookCoverDirectory = Paths.get(bookCoverDirectory).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/book-covers/**")
                .addResourceLocations(bookCoverDirectory.toUri().toString());
    }
}
