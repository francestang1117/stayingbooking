package com.frances.staybooking.location;

import com.frances.staybooking.model.GeoPoint;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.errors.ApiException;
import com.google.maps.model.GeocodingResult;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@Profile("prod")
public class GeocodingServiceImpl implements GeocodingService {

    private final GeoApiContext context;

    public GeocodingServiceImpl(GeoApiContext context) {
        this.context = context;
    }

    public GeoPoint getGeoPoint(String address) {
        try {
            // Get the first result
            GeocodingResult result = GeocodingApi.geocode(context, address).await()[0];
            if (result.partialMatch) {
                throw new InvalidAddressException();
            }
            return new GeoPoint(result.geometry.location.lat, result.geometry.location.lng);
        } catch (IOException | InterruptedException | ApiException e) {
            throw new GeocodingException();
        }
    }
}
