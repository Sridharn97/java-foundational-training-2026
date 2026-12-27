package com.dao;

import com.dto.ScanEventDTO;
import com.model.ScanEvent;

import java.util.List;

public interface HubDAO {
    List<ScanEventDTO> getScanHistory(int shipmentid);

    void recordScan(ScanEvent scan);
}
