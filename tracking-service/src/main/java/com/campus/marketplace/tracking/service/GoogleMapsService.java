package com.campus.marketplace.tracking.service;

import com.campus.marketplace.tracking.dto.DirectionsResponse;
import com.campus.marketplace.tracking.dto.DistanceMatrixResponse;
import com.campus.marketplace.tracking.dto.GeocodeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GoogleMapsService {

    @Value("${google.maps.api.key:YOUR_API_KEY}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String DISTANCE_MATRIX_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";
    private static final String DIRECTIONS_URL = "https://maps.googleapis.com/maps/api/directions/json";
    private static final String GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";

    public DistanceMatrixResponse getDistanceAndETA(String origin, String destination) {
        String url = UriComponentsBuilder.fromHttpUrl(DISTANCE_MATRIX_URL)
                .queryParam("origins", origin)
                .queryParam("destinations", destination)
                .queryParam("key", apiKey)
                .queryParam("units", "metric")
                .build()
                .toString();

        try {
            return restTemplate.getForObject(url, DistanceMatrixResponse.class);
        } catch (Exception e) {
            System.err.println("Error calling Distance Matrix API: " + e.getMessage());
            return null;
        }
    }

    public DirectionsResponse getDirections(String origin, String destination) {
        String url = UriComponentsBuilder.fromHttpUrl(DIRECTIONS_URL)
                .queryParam("origin", origin)
                .queryParam("destination", destination)
                .queryParam("key", apiKey)
                .build()
                .toString();

        try {
            return restTemplate.getForObject(url, DirectionsResponse.class);
        } catch (Exception e) {
            System.err.println("Error calling Directions API: " + e.getMessage());
            return null;
        }
    }

    public GeocodeResponse geocodeAddress(String address) {
        String url = UriComponentsBuilder.fromHttpUrl(GEOCODE_URL)
                .queryParam("address", address)
                .queryParam("key", apiKey)
                .build()
                .toString();

        try {
            return restTemplate.getForObject(url, GeocodeResponse.class);
        } catch (Exception e) {
            System.err.println("Error calling Geocode API: " + e.getMessage());
            return null;
        }
    }

    public GeocodeResponse reverseGeocode(double lat, double lng) {
        String url = UriComponentsBuilder.fromHttpUrl(GEOCODE_URL)
                .queryParam("latlng", lat + "," + lng)
                .queryParam("key", apiKey)
                .build()
                .toString();

        try {
            return restTemplate.getForObject(url, GeocodeResponse.class);
        } catch (Exception e) {
            System.err.println("Error calling Reverse Geocode API: " + e.getMessage());
            return null;
        }
    }
}