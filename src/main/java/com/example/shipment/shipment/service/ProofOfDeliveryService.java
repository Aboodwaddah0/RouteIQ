package com.example.shipment.shipment.service;

import com.example.shipment.shipment.dto.ProofOfDeliveryDto;
import com.example.shipment.shipment.entity.ProofOfDelivery;
import com.example.shipment.shipment.entity.Shipment;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.repository.ProofOfDeliveryRepository;
import com.example.shipment.shipment.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ProofOfDeliveryService {

    private final ProofOfDeliveryRepository proofOfDeliveryRepository;
    private final ShipmentService shipmentService;
    private final UserRepository userRepository;

    //   Create POD
    public ProofOfDelivery createProofOfDelivery(ProofOfDeliveryDto.CrateProofOfDeliveryRequest request) {

        Shipment shipment = shipmentService.getShipmentEntityById(request.getShipmentId());

        if (proofOfDeliveryRepository.existsByShipmentId(request.getShipmentId())) {
            throw new IllegalArgumentException(
                    "Proof of delivery already exists for shipment " + request.getShipmentId()
            );
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProofOfDelivery pod = ProofOfDelivery.builder()
                .shipment(shipment)
                .recipientName(request.getRecipientName())
                .signatureImageUrl(request.getSignatureImageUrl())
                .photoUrl(request.getPhotoUrl())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .deliveredAt(LocalDateTime.now())
                .deliveredBy(user)
                .build();

        return proofOfDeliveryRepository.save(pod);
    }

    //  Get POD by Shipment ID
    public ProofOfDelivery getByShipmentId(Long shipmentId) {
        return proofOfDeliveryRepository.findByShipmentId(shipmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Proof of Delivery not found for shipment " + shipmentId
                ));
    }

    //   Get all PODs
    public List<ProofOfDelivery> getAllProofs() {
        return proofOfDeliveryRepository.findAll();
    }

    //  Check if POD exists
    public boolean existsByShipmentId(Long shipmentId) {
        return proofOfDeliveryRepository.existsByShipmentId(shipmentId);
    }

    //   Delete POD
    public void deleteProofOfDelivery(Long shipmentId) {
        ProofOfDelivery pod = proofOfDeliveryRepository.findByShipmentId(shipmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Proof of Delivery not found for shipment " + shipmentId
                ));

        proofOfDeliveryRepository.delete(pod);
    }

    //   Update POD
    public ProofOfDelivery updateProofOfDelivery(Long shipmentId,
                                                 ProofOfDeliveryDto.CrateProofOfDeliveryRequest request) {

        ProofOfDelivery pod = proofOfDeliveryRepository.findByShipmentId(shipmentId)
                .orElseThrow(() -> new RuntimeException(
                        "Proof of Delivery not found for shipment " + shipmentId
                ));

        pod.setRecipientName(request.getRecipientName());
        pod.setPhotoUrl(request.getPhotoUrl());
        pod.setSignatureImageUrl(request.getSignatureImageUrl());
        pod.setLatitude(request.getLatitude());
        pod.setLongitude(request.getLongitude());

        return proofOfDeliveryRepository.save(pod);
    }
}