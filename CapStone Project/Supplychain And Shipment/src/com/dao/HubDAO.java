package com.dao;

import com.dto.ActiveShipmentsDTO;
import com.dto.ScanEventDTO;
import com.model.ExceptionCase;
import com.model.ScanEvent;

import java.util.List;

public interface HubDAO {
   
    List<ScanEventDTO> getScanHistory(int shipmentid);

    void recordScan(ScanEvent scan);

    int raiseException(ExceptionCase exceptionCase);

    List<ActiveShipmentsDTO> getActiveShipments();
}
