package com.campus.marketplace.tracking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DistanceMatrixResponse {
    private List<String> destinationAddresses;
    private List<String> originAddresses;
    private List<Row> rows;
    private String status;

    @JsonProperty("destination_addresses")
    public List<String> getDestinationAddresses() { return destinationAddresses; }
    public void setDestinationAddresses(List<String> destinationAddresses) { this.destinationAddresses = destinationAddresses; }

    @JsonProperty("origin_addresses")
    public List<String> getOriginAddresses() { return originAddresses; }
    public void setOriginAddresses(List<String> originAddresses) { this.originAddresses = originAddresses; }

    public List<Row> getRows() { return rows; }
    public void setRows(List<Row> rows) { this.rows = rows; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Row {
        private List<Element> elements;

        public List<Element> getElements() { return elements; }
        public void setElements(List<Element> elements) { this.elements = elements; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Element {
        private Distance distance;
        private Duration duration;
        private String status;

        public Distance getDistance() { return distance; }
        public void setDistance(Distance distance) { this.distance = distance; }

        public Duration getDuration() { return duration; }
        public void setDuration(Duration duration) { this.duration = duration; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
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