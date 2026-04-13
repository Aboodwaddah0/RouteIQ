package com.example.shipment.shipment.dto;

import com.example.shipment.shipment.entity.ShipmentStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class ShipmentDto {
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class CreateShipmentRequest {

        @NotBlank(message = "Origin cannot be blank")
        private String origin;
        @NotBlank(message = "Destination cannot be blank")
        private String destination;

        private String details;
        private String estimatedDelivery;
        private Double originLatitude;
        private Double originLongitude;
        private Double destinationLatitude;
        private Double destinationLongitude;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class ShipmentResponse {
        private Long id;
        private String trackingId;
        private String status;
        private String estimatedDelivery;
        private String createdAt;
        private String updatedAt;
        private String origin;
        private String destination;
        private String details;
        private Double latitude;
        private Double longitude;
        private Double destinationLatitude;
        private Double destinationLongitude;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class UpdateShipmentStatusRequest {
        private ShipmentStatus status;
        private String currentLocation;
        private String message;
        private String changedBy;
        private String reasonCode;
        private Double latitude;
        private Double longitude;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class StatusUpdateMessage {
        private Long id;
        private ShipmentStatus status;
        private String currentLocation;
        private String message;
        private String trackingId;
        private String eventType;
        private String changedBy;
        private String reasonCode;
        private String timestamp;
        private Double latitude;
        private Double longitude;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class ShipmentHistoryResponse {
        private Long shipmentId;
        private String trackingId;
        private String status;
        private String eventType;
        private String location;
        private String message;
        private String changedBy;
        private String reasonCode;
        private String timestamp;
        private Double latitude;
        private Double longitude;
    }

}
