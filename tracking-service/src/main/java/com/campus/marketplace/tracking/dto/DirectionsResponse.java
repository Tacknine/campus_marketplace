package com.campus.marketplace.tracking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DirectionsResponse {
    private List<Route> routes;
    private String status;

    public List<Route> getRoutes() { return routes; }
    public void setRoutes(List<Route> routes) { this.routes = routes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Route {
        private OverviewPolyline overviewPolyline;
        private List<Leg> legs;

        @JsonProperty("overview_polyline")
        public OverviewPolyline getOverviewPolyline() { return overviewPolyline; }
        public void setOverviewPolyline(OverviewPolyline overviewPolyline) { this.overviewPolyline = overviewPolyline; }

        public List<Leg> getLegs() { return legs; }
        public void setLegs(List<Leg> legs) { this.legs = legs; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OverviewPolyline {
        private String points;

        public String getPoints() { return points; }
        public void setPoints(String points) { this.points = points; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Leg {
        private Distance distance;
        private Duration duration;
        private String startAddress;
        private String endAddress;

        public Distance getDistance() { return distance; }
        public void setDistance(Distance distance) { this.distance = distance; }

        public Duration getDuration() { return duration; }
        public void setDuration(Duration duration) { this.duration = duration; }

        public String getStartAddress() { return startAddress; }
        public void setStartAddress(String startAddress) { this.startAddress = startAddress; }

        public String getEndAddress() { return endAddress; }
        public void setEndAddress(String endAddress) { this.endAddress = endAddress; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Distance {
        private String text;
        private int value;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Duration {
        private String text;
        private int value;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}