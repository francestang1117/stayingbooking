package com.frances.staybooking.storage;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Profile("dev")
public class ImageStorageServiceMock implements ImageStorageService {

    @Override
    public String upload(MultipartFile file) {
        int id = (int) (Math.random() * 1000) + 1;
        return "https://loremflickr.com/400/300/house,room,bedroom?random=" + id;
    }
}
