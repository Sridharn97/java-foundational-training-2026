package com.dao;

import com.dto.CarrierDTO;
import com.dto.ExceptionCaseDTO;
import com.dto.ShipmentDTO;

import java.util.List;

public interface DispatcherDAO {
    List<ShipmentDTO> getShipments();
    List<CarrierDTO> getCarriers();
    void assignCarrier(int shipmentId, int carrierId);
    List<ShipmentDTO> getOverdueShipments();
    List<ExceptionCaseDTO> getopenexceptions();
    void resolveExceeption(int caseid);
}
