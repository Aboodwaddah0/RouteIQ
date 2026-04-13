package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.ShipmentDto;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.repository.UserRepository;
import com.example.shipment.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final UserRepository userRepository;


    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @PostMapping("")
    public ResponseEntity<ShipmentDto.ShipmentResponse> createShipment(@Valid @RequestBody ShipmentDto.CreateShipmentRequest request, Authentication authentication) {
        String username = authentication.getName();
        User customer = userRepository.findByUsername(username).orElse(null);
        var shipment = shipmentService.createShipment(request, customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(shipment);
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @GetMapping("")
    public ResponseEntity<?> getAllShipments() {
        var shipment = shipmentService.getAllShipments();
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @GetMapping("/{id}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentById(@PathVariable Long id) {
        var shipment = shipmentService.getShipmentById(id);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/tracking/{trackingId}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentByTrackingId(@PathVariable String trackingId) {
        var shipment = shipmentService.getShipmentByTrackingId(trackingId);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @PutMapping("/{id}/status")
    public ResponseEntity<ShipmentDto.ShipmentResponse> updateShipmentStatus(@PathVariable Long id, @RequestBody ShipmentDto.UpdateShipmentStatusRequest request) {
        var shipment = shipmentService.updateShipmentStatus(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    @GetMapping("/{id}/history")
    public ResponseEntity<List<ShipmentDto.ShipmentHistoryResponse>> getShipmentHistory(@PathVariable Long id) {
        var history = shipmentService.getShipmentHistory(id);
        return ResponseEntity.ok(history);
    }

}
