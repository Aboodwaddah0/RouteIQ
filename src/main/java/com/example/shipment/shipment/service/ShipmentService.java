package com.example.shipment.shipment.service;


import com.example.shipment.shipment.dto.ShipmentDto;
import com.example.shipment.shipment.entity.Shipment;
import com.example.shipment.shipment.repository.ShipmentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;

    public ShipmentDto.ShipmentResponse  createShipment(ShipmentDto.CreateShipmentRequest request) {
        String trackingId = generateTrackingId();
     Shipment shipment = Shipment.builder()
             .trackingId(trackingId)
             .origin(request.getOrigin())
             .destination(request.getDestination())
             .estimatedDelivery(request.getEstimatedDelivery())
             .build();
      shipmentRepository.save(shipment);
      notifyShipmentStatusChange(shipment, "Shipment created");

      return mapToResponse(shipment);
    }




    public ShipmentDto.ShipmentResponse  mapToResponse(Shipment shipment){
        return ShipmentDto.ShipmentResponse .builder()
                .id(shipment.getId())
                .trackingId(shipment.getTrackingId())
                .status(shipment.getStatus().toString())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .createdAt(shipment.getCreatedAt().toString())
                .updatedAt(shipment.getUpdatedAt().toString())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .build();
    }

    public List<ShipmentDto.ShipmentResponse> getAllShipments(){
        return shipmentRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    public ShipmentDto.ShipmentResponse getShipmentById(Long id){
        return mapToResponse(shipmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Shipment not found")));
    }

    public ShipmentDto.ShipmentResponse getShipmentByTrackingId(String id){
        return mapToResponse(shipmentRepository.findByTrackingId(id).orElseThrow(() -> new RuntimeException("Shipment not found")));
    }

public ShipmentDto.ShipmentResponse updateShipmentStatus(Long id, ShipmentDto.UpdateShipmentStatusRequest request){
        Shipment shipment=shipmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Shipment not found"));
        shipment.setStatus(request.getStatus());
        if(request.getCurrentLocation() != null)
        {
            shipment.setCurrentLocation(request.getCurrentLocation());
        }
        shipmentRepository.save(shipment);
    notifyShipmentStatusChange(shipment, "Status updated");
        return mapToResponse(shipment);
}


public void notifyShipmentStatusChange(Shipment shipment ,String message){
       var update =ShipmentDto.StatusUpdateMessage.builder()
                .id(shipment.getId())
                .status(shipment.getStatus())
                .currentLocation(shipment.getCurrentLocation())
                .message(message)
                .trackingId(shipment.getTrackingId())
                .timestamp(LocalDateTime.now().toString())
                .build();
       simpMessagingTemplate.convertAndSend("/topic/shipment-status-updates",update);
    simpMessagingTemplate.convertAndSend("/topic/shipment/"+shipment.getId(),update);

    log.info("Shipment status updated: {}", update);
};




    public String generateTrackingId() {
        return "TRK-"+ UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

}