package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.ShipmentDto;
import com.example.shipment.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping("")
    public ResponseEntity<ShipmentDto.ShipmentResponse > createShipment(@Valid @RequestBody ShipmentDto.CreateShipmentRequest request){

        var shipment=shipmentService.createShipment (request);


        return ResponseEntity.status(HttpStatus.CREATED).body(shipment);
    }

    @GetMapping("")
    public ResponseEntity<?> getAllShipments(){

        var shipment=shipmentService.getAllShipments ();
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentById(@PathVariable Long id){

        var shipment=shipmentService.getShipmentById(id);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/tracking/{trackingId}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentByTrackingId(@PathVariable String trackingId){
        var shipment=shipmentService.getShipmentByTrackingId(trackingId);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ShipmentDto.ShipmentResponse> updateShipmentStatus(@PathVariable Long id, @RequestBody ShipmentDto.UpdateShipmentStatusRequest request){
        var shipment=shipmentService.updateShipmentStatus(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<ShipmentDto.ShipmentHistoryResponse>> getShipmentHistory(@PathVariable Long id) {
        var history = shipmentService.getShipmentHistory(id);
        return ResponseEntity.ok(history);
    }

}
