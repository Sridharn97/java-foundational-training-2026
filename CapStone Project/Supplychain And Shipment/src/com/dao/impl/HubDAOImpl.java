package com.dao.impl;

import com.dao.HubDAO;
import com.dto.ActiveShipmentsDTO;
import com.dto.ScanEventDTO;
import com.model.ExceptionCase;
import com.model.ScanEvent;
import com.repository.HubRepository;

import java.util.List;

public class HubDAOImpl implements HubDAO {
    HubRepository hubRepository=new HubRepository();

    @Override
    public void recordScan(ScanEvent scan) {
        hubRepository.recordScan(scan);
    }

    @Override
    public int raiseException(ExceptionCase exceptionCase) {
        return hubRepository.raiseException(exceptionCase);
    }

    @Override
    public List<ActiveShipmentsDTO> getActiveShipments() {
        return hubRepository.getActiveShipments();
    }

    @Override
    public List<ScanEventDTO> getScanHistory(int shipmentid) {
        return hubRepository.getScanHistory(shipmentid);
    }



}
