package com.example.shipment.shipment.dto;

import com.example.shipment.shipment.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class ProofOfDeliveryDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrateProofOfDeliveryRequest{
        private Long userId;
        private Long shipmentId;
        private String recipientName;
        private String signatureImageUrl;
        private String photoUrl;
        private Double latitude;
        private Double longitude;


    }
}
