package com.frances.staybooking.location;

import com.frances.staybooking.model.GeoPoint;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("dev")
public class GeocodingServiceMock implements GeocodingService {

    @Override
    public GeoPoint getGeoPoint(String address) {
        double lat = 37.3 + Math.random() * 0.8;
        double lon = -122.5 + Math.random() * 0.5;
        return new GeoPoint(lat, lon);
    }
}
