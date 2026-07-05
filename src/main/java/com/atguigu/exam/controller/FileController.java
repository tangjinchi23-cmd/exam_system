package com.atguigu.exam.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * File access controller
 * Provides HTTP access to locally uploaded files
 */
@Slf4j
@RestController
@RequestMapping("/files")
@CrossOrigin
public class FileController {

    @Value("${file.upload.path:./uploads/}")  // Local file storage path
    private String localUploadPath;

    /**
     * Access an uploaded file
     * @param filePath the file path (e.g. banners/2024/06/25/abc123.jpg)
     * @param response the HTTP response
     */
    @GetMapping("/**")
    public void getFile(HttpServletRequest request, HttpServletResponse response) {
        try {
            // Get the file path  // Extract the requested file path
            String requestURI = request.getRequestURI();
            String filePath = requestURI.substring("/files/".length());

            // Build the full file path  // Build the local file path
            Path fullPath = Paths.get(localUploadPath, filePath);
            File file = fullPath.toFile();

            // Check whether the file exists  // Verify the file exists
            if (!file.exists() || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // Check whether the file is within the allowed directory (security check)  // Prevent path traversal attacks
            String canonicalFilePath = file.getCanonicalPath();
            String canonicalUploadPath = new File(localUploadPath).getCanonicalPath();
            if (!canonicalFilePath.startsWith(canonicalUploadPath)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Set the response headers  // Configure the HTTP response
            String contentType = Files.probeContentType(fullPath);
            if (contentType == null) {
                contentType = "application/octet-stream";  // Default type
            }
            response.setContentType(contentType);
            response.setContentLength((int) file.length());

            // Set the cache headers  // Optimize the caching strategy
            response.setHeader("Cache-Control", "public, max-age=86400");  // Cache for 1 day

            // Output the file content  // Return the file data
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }

            log.debug("File access successful: {}", filePath);

        } catch (IOException e) {
            log.error("File access failed: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
