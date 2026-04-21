package com.frances.staybooking.location;

import com.frances.staybooking.model.GeoPoint;

public interface GeocodingService {
    GeoPoint getGeoPoint(String address);
}
