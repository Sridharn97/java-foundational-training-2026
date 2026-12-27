package com.dao.impl;

import com.dao.HubDAO;
import com.dto.ScanEventDTO;
import com.model.ScanEvent;
import com.repository.HubRepository;

import java.util.List;

public class HubDAOImpl implements HubDAO {

    @Override
    public void recordScan(ScanEvent scan) {
        HubRepository.recordScan(scan);
    }

    @Override
    public List<ScanEventDTO> getScanHistory(int shipmentid) {
        return HubRepository.getScanHistory(shipmentid);
    }



}
