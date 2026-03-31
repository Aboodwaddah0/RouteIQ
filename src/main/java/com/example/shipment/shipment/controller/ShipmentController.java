package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.ShipmentDto;
import com.example.shipment.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping("/shipment")
    public ResponseEntity<ShipmentDto.ShipmentResponse > createShipment(@Valid @RequestBody ShipmentDto.CreateShipmentRequest request){

       var shipment=shipmentService.createShipment (request);


        return ResponseEntity.status(HttpStatus.CREATED).body(shipment);
    }

    @GetMapping("/shipments")
    public ResponseEntity<?> getAllShipments(){

       var shipment=shipmentService.getAllShipments ();
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/shipment/{id}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentById(@PathVariable Long id){

        var shipment=shipmentService.getShipmentById(id);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @GetMapping("/shipment/tracking/{trackingId}")
    public ResponseEntity<ShipmentDto.ShipmentResponse> getShipmentByTrackingId(@PathVariable String trackingId){
        var shipment=shipmentService.getShipmentByTrackingId(trackingId);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

    @PutMapping("/shipment/{id}/status")
    public ResponseEntity<ShipmentDto.ShipmentResponse> updateShipmentStatus(@PathVariable Long id, @RequestBody ShipmentDto.UpdateShipmentStatusRequest request){
        var shipment=shipmentService.updateShipmentStatus(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(shipment);
    }

}
