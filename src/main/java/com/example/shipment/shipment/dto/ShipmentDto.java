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

        private String estimatedDelivery;
}

    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
public static class ShipmentResponse  {
        private Long id;
    private String trackingId;
    private String status;
    private String estimatedDelivery;
    private String createdAt;
    private String updatedAt;
    private String origin;
    private String destination;
}


@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public static class  UpdateShipmentStatusRequest {
    private ShipmentStatus status;
    private String currentLocation;
}
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
public static class StatusUpdateMessage{
        private Long id;
    private ShipmentStatus status;
    private String currentLocation;
    private String message;
    private String trackingId;
    private String timestamp;
}

}
