package com.atguigu.exam.service;


import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

/**
 * File upload service
 * Supports both MinIO and local file storage
 */

public interface FileUploadService {
    String uploadFile(String folder, MultipartFile file) throws Exception;

} 