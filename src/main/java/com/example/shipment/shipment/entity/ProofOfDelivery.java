package com.example.shipment.shipment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter
@Getter
public class ProofOfDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(nullable = false)
    private String recipientName;

    @Column(nullable = false)
    private String signatureImageUrl;

    @Column(nullable = false)
    private String photoUrl;

    private Double latitude;
    private Double longitude;

    @Column(name = "delivered_at",nullable = false)
    private LocalDateTime deliveredAt;

    @ManyToOne
    @JoinColumn(name = "delivered_by_id", nullable = false)
    private User deliveredBy;

}
