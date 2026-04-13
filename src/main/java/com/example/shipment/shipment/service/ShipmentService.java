package com.example.shipment.shipment.service;


import com.example.shipment.shipment.dto.ShipmentDto;
import com.example.shipment.shipment.entity.Shipment;
import com.example.shipment.shipment.entity.ShipmentStatusHistory;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.exception.ResourceNotFoundException;
import com.example.shipment.shipment.repository.ShipmentRepository;
import com.example.shipment.shipment.repository.ShipmentStatusHistoryRepository;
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
    private final ShipmentStatusHistoryRepository historyRepository;

    public ShipmentDto.ShipmentResponse createShipment(ShipmentDto.CreateShipmentRequest request, User customer) {
        String trackingId = generateTrackingId();
        Shipment shipment = Shipment.builder()
                .trackingId(trackingId)
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .details(request.getDetails())
                .estimatedDelivery(request.getEstimatedDelivery())
                .customer(customer)
                .latitude(request.getOriginLatitude())
                .longitude(request.getOriginLongitude())
                .destinationLatitude(request.getDestinationLatitude())
                .destinationLongitude(request.getDestinationLongitude())
                .currentLocation(request.getOrigin())
                .build();
        shipmentRepository.save(shipment);
        ShipmentStatusHistory history = saveHistory(
                shipment,
                "CREATED",
                "Shipment created at " + request.getOrigin(),
                "SYSTEM",
                null,
                request.getOriginLatitude(),
                request.getOriginLongitude()
        );
        notifyShipmentStatusChange(shipment, history);

        return mapToShipmentResponse(shipment);
    }

    public ShipmentDto.ShipmentResponse mapToShipmentResponse(Shipment shipment) {
        return ShipmentDto.ShipmentResponse.builder()
                .id(shipment.getId())
                .trackingId(shipment.getTrackingId())
                .status(shipment.getStatus().toString())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .createdAt(shipment.getCreatedAt().toString())
                .updatedAt(shipment.getUpdatedAt().toString())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .details(shipment.getDetails())
                .latitude(shipment.getLatitude())
                .longitude(shipment.getLongitude())
                .destinationLatitude(shipment.getDestinationLatitude())
                .destinationLongitude(shipment.getDestinationLongitude())
                .build();
    }

    public List<ShipmentDto.ShipmentResponse> getAllShipments() {
        return shipmentRepository.findAll().stream().map(this::mapToShipmentResponse).toList();
    }

    public ShipmentDto.ShipmentResponse getShipmentById(Long id) {
        return mapToShipmentResponse(shipmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id)));
    }

    public Shipment getShipmentEntityById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));
    }

    public ShipmentDto.ShipmentResponse getShipmentByTrackingId(String id) {
        return mapToShipmentResponse(shipmentRepository.findByTrackingId(id).orElseThrow(() -> new ResourceNotFoundException("Shipment not found with tracking id: " + id)));
    }

    public ShipmentDto.ShipmentResponse updateShipmentStatus(Long id, ShipmentDto.UpdateShipmentStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id));
        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }

        shipment.setStatus(request.getStatus());
        if (request.getCurrentLocation() != null) {
            shipment.setCurrentLocation(request.getCurrentLocation());
        }
        if (request.getLatitude() != null && request.getLongitude() != null) {
            shipment.setLatitude(request.getLatitude());
            shipment.setLongitude(request.getLongitude());
        }
        shipmentRepository.save(shipment);

        String message = request.getMessage() == null || request.getMessage().isBlank()
                ? "Status updated to " + shipment.getStatus()
                : request.getMessage();
        String changedBy = request.getChangedBy() == null || request.getChangedBy().isBlank()
                ? "ADMIN_PORTAL"
                : request.getChangedBy();

        ShipmentStatusHistory history = saveHistory(
                shipment,
                "STATUS_UPDATED",
                message,
                changedBy,
                request.getReasonCode(),
                request.getLatitude(),
                request.getLongitude()
        );

        notifyShipmentStatusChange(shipment, history);
        return mapToShipmentResponse(shipment);
    }


    public void notifyShipmentStatusChange(Shipment shipment, ShipmentStatusHistory historyEvent) {
        var history = mapToHistoryResponse(historyEvent);
        simpMessagingTemplate.convertAndSend("/topic/shipment-status-updates", history);
        simpMessagingTemplate.convertAndSend("/topic/shipment/" + shipment.getId(), history);
        log.info("Shipment status updated: {}", history);
    }


    private ShipmentStatusHistory saveHistory(
            Shipment shipment,
            String eventType,
            String message,
            String changedBy,
            String reasonCode,
            Double latitude,
            Double longitude
    ) {
        ShipmentStatusHistory history = ShipmentStatusHistory.builder()
                .shipment(shipment)
                .status(shipment.getStatus())
                .eventType(eventType)
                .location(shipment.getCurrentLocation())
                .message(message)
                .changedBy(changedBy)
                .reasonCode(reasonCode)
                .timestamp(LocalDateTime.now())
                .latitude(latitude)
                .longitude(longitude)
                .build();

        return historyRepository.save(history);
    }

    private ShipmentStatusHistory saveHistory(
            Shipment shipment,
            String eventType,
            String message,
            String changedBy,
            String reasonCode
    ) {
        return saveHistory(shipment, eventType, message, changedBy, reasonCode, null, null);
    }

    public List<ShipmentDto.ShipmentHistoryResponse> getShipmentHistory(Long shipmentId) {
        return historyRepository
                .findByShipmentIdOrderByTimestampAsc(shipmentId)
                .stream()
                .map(this::mapToHistoryResponse)
                .toList();
    }


    private ShipmentDto.ShipmentHistoryResponse mapToHistoryResponse(ShipmentStatusHistory history) {
        return ShipmentDto.ShipmentHistoryResponse.builder()
                .shipmentId(history.getShipment().getId())
                .trackingId(history.getShipment().getTrackingId())
                .status(history.getStatus().toString())
                .eventType(history.getEventType())
                .location(history.getLocation())
                .message(history.getMessage())
                .changedBy(history.getChangedBy())
                .reasonCode(history.getReasonCode())
                .timestamp(history.getTimestamp().toString())
                .latitude(history.getLatitude())
                .longitude(history.getLongitude())
                .build();
    }

    public String generateTrackingId() {
        return "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

}
