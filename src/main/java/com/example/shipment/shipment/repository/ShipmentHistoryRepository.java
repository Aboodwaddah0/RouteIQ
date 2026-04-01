package com.example.shipment.shipment.repository;


import com.example.shipment.shipment.entity.ShipmentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentHistoryRepository extends JpaRepository <ShipmentHistory, Long> {

}

