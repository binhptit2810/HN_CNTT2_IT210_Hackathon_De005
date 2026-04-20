package com.attraction.hnk24cntt2dangthanhbinh_005.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{WebConfig.class};
    }
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null;
    }
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        long maxFileSize = 5L * 1024 * 1024;
        long maxRequestSize = 20L * 1024 * 1024;
        int fileSizeThreshold = 0;

        Path tempUploadDir = Paths.get(System.getProperty("java.io.tmpdir"), "attraction-multipart-temp");
        try {
            Files.createDirectories(tempUploadDir);
        } catch (IOException exception) {
            throw new IllegalStateException("Khong the tao thu muc tam cho multipart", exception);
        }

        registration.setMultipartConfig(
                new MultipartConfigElement(tempUploadDir.toString(), maxFileSize, maxRequestSize, fileSizeThreshold)
        );
    }
}