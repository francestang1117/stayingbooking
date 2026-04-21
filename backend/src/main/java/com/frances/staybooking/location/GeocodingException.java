package com.frances.staybooking.location;

public class GeocodingException extends RuntimeException {
    public GeocodingException() {
        super("Failed to loop up address");
    }
}
