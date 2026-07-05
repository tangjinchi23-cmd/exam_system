package com.atguigu.exam.service.impl;

import com.atguigu.exam.config.properties.MinioProperties;
import com.atguigu.exam.service.FileUploadService;
import io.minio.*;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.ServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * projectName: com.atguigu.exam.service.impl
 *
 * description:
 */
@Service
@Slf4j
public class FileUploadServiceImpl implements FileUploadService {
    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioProperties minioProperties;
    @Override
    public String uploadFile(String folder, MultipartFile file) throws Exception {
        //1. Check whether the bucket exists
        boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioProperties.getBucketName()).build());
        //2. If it does not exist, create the bucket and set the access permissions
        if (!bucketExists) {
            // Create the bucket
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioProperties.getBucketName()).build());
            String config = """
                        {
                              "Statement" : [ {
                                "Action" : "s3:GetObject",
                                "Effect" : "Allow",
                                "Principal" : "*",
                                "Resource" : "arn:aws:s3:::%s/*"
                              } ],
                              "Version" : "2012-10-17"
                        }
                    """.formatted(minioProperties.getBucketName());
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .config(config)
                    .build());
        }
        //3. Process the uploaded object name (this affects the file structure inside the MinIO bucket!)
        // Currently: bucketName / folder / ai.png  Downside: all files are flat (banner, video), hard to distinguish! Key downside: possible overwrites!
        // Tip: x/x/x.png -> exam0625 /x/x/ x.png
        // Solving the overwrite problem: just ensure the object and file names are unique!! uuid - - -
        //1. Need to add a folder 2. Add a uuid to ensure no duplicates

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isEmpty()) {
            originalName = "file";
        }

        String objectName = folder + "/" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + "/" +
                UUID.randomUUID().toString().replaceAll("-","")+"_"+ file.getOriginalFilename();

        log.debug("File upload core business method, processed file object name: {}",objectName);

        //4. Upload the file using the putObject method
        //putObject . upload file data .stream(file input stream)
        //uploadObject . upload file data .filename(the file's disk path, c:\\)
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .contentType(file.getContentType())
                .object(objectName) // Object
                .stream(file.getInputStream(),file.getSize(),-1) //-1 we do not specify the file part size! Let MinIO handle it automatically!
                .build());

        //5. Concatenate the return URL [endpoint + bucket + object name]
        String url = String.join("/", minioProperties.getEndpoint(), minioProperties.getBucketName(), objectName);
        log.info("File upload core business, completed upload of file {}, returned URL: {}",objectName,url);
        return url;
    }
}
