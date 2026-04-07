package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.ProofOfDeliveryDto;
import com.example.shipment.shipment.entity.ProofOfDelivery;
import com.example.shipment.shipment.service.ProofOfDeliveryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/pod")
public class ProofOfDeliveryController {

    private final ProofOfDeliveryService proofOfDeliveryService;

    // Create Proof of Delivery
    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @PostMapping("")
    public ResponseEntity<ProofOfDelivery> createProofOfDelivery(
            @RequestBody ProofOfDeliveryDto.CrateProofOfDeliveryRequest request
    ) {
        ProofOfDelivery pod = proofOfDeliveryService.createProofOfDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pod);
    }

    //  Get POD by Shipment ID
    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<ProofOfDelivery> getByShipmentId(@PathVariable Long shipmentId) {
        ProofOfDelivery pod = proofOfDeliveryService.getByShipmentId(shipmentId);
        return ResponseEntity.ok(pod);
    }

    //  Get all PODs
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("")
    public ResponseEntity<List<ProofOfDelivery>> getAll() {
        List<ProofOfDelivery> pods = proofOfDeliveryService.getAllProofs();
        return ResponseEntity.ok(pods);
    }

    // Delete POD
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/shipment/{shipmentId}")
    public ResponseEntity<String> deleteByShipmentId(@PathVariable Long shipmentId) {
        proofOfDeliveryService.deleteProofOfDelivery(shipmentId);
        return ResponseEntity.ok("Proof of Delivery deleted successfully");
    }

    //  Update POD
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/shipment/{shipmentId}")
    public ResponseEntity<ProofOfDelivery> update(
            @PathVariable Long shipmentId,
            @RequestBody ProofOfDeliveryDto.CrateProofOfDeliveryRequest request
    ) {
        ProofOfDelivery pod = proofOfDeliveryService.updateProofOfDelivery(shipmentId, request);
        return ResponseEntity.ok(pod);
    }
}