package com.frances.staybooking.storage;

import com.google.cloud.storage.Acl;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@Profile("prod")
public class ImageStorageServiceImpl {

    private final String bucketName;
    private final Storage storage;

    public ImageStorageServiceImpl(@Value("${staybooking.gcs.bucket}") String bucketName, Storage storage) {
        this.bucketName = bucketName;
        this.storage = storage;
    }

    public String upload(MultipartFile file) {
        // TODO: upload image to GCS
        String fileName = UUID.randomUUID().toString();
        BlobInfo blobInfo;
        try {
            blobInfo = storage.createFrom(
                    BlobInfo
                            .newBuilder(bucketName, fileName)
                            .setContentType("image/jpeg")
                            // global reader 全世界可读
                            .setAcl(List.of(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER)))
                            .build(),
                    file.getInputStream()
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to upload file", exception);
        }

        return blobInfo.getMediaLink();
    }
}
