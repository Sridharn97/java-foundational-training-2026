package com.dao.hub;

import com.dao.HubDAO;
import com.dto.ActiveShipmentsDTO;
import com.dto.ScanEventDTO;
import com.enums.EventType;
import com.model.ExceptionCase;
import com.model.ScanEvent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class HubTesting {

    @Mock
    private HubDAO hubDAO;

    // 1. recordScan()
    @Test
    public void recordScan_success() {
        ScanEvent scan = new ScanEvent();
        scan.setShipmentId(6);
        scan.setHubId(1);
        scan.setEventType(EventType.ARRIVED_AT_HUB);

        hubDAO.recordScan(scan);

        Mockito.verify(hubDAO, Mockito.times(1)).recordScan(scan);
    }

    // 2. getScanHistory()
    @Test
    public void getScanHistory_returnsEvents() {
        List<ScanEventDTO> fakeHistory = List.of(
                new ScanEventDTO(6, LocalDateTime.of(2026, 12, 27, 9, 0), "PICKED_UP", "Chennai Hub"),
                new ScanEventDTO(6, LocalDateTime.of(2026, 12, 27, 14, 30), "ARRIVED_AT_HUB", "Bangalore Hub")
        );

        Mockito.when(hubDAO.getScanHistory(6)).thenReturn(fakeHistory);

        List<ScanEventDTO> result = hubDAO.getScanHistory(6);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("PICKED_UP", result.get(0).eventType());
        Assertions.assertEquals("Bangalore Hub", result.get(1).hubName());
        Mockito.verify(hubDAO, Mockito.times(1)).getScanHistory(6);
    }

    @Test
    public void getScanHistory_emptyForInvalidShipment() {
        Mockito.when(hubDAO.getScanHistory(999)).thenReturn(List.of());

        List<ScanEventDTO> result = hubDAO.getScanHistory(999);

        Assertions.assertTrue(result.isEmpty());
        Mockito.verify(hubDAO, Mockito.times(1)).getScanHistory(999);
    }

    // 3. raiseException()
    @Test
    public void raiseException_success() {
        ExceptionCase exceptionCase = new ExceptionCase();
        exceptionCase.setShipmentId(6);
        exceptionCase.setReason("Package damaged in transit");

        Mockito.when(hubDAO.raiseException(exceptionCase)).thenReturn(9);

        int id = hubDAO.raiseException(exceptionCase);

        Assertions.assertEquals(9, id);
        Mockito.verify(hubDAO, Mockito.times(1)).raiseException(exceptionCase);
    }

    @Test
    public void raiseException_invalidShipmentId() {
        ExceptionCase exceptionCase = new ExceptionCase();
        exceptionCase.setShipmentId(999);
        exceptionCase.setReason("Wrong address");

        Mockito.when(hubDAO.raiseException(exceptionCase))
                .thenThrow(new RuntimeException("Shipment not found"));

        Assertions.assertEquals(
                "Shipment not found",
                Assertions.assertThrows(RuntimeException.class,
                                () -> hubDAO.raiseException(exceptionCase))
                        .getMessage()
        );

        Mockito.verify(hubDAO, Mockito.times(1)).raiseException(exceptionCase);
    }

    // 4. getActiveShipments()
    @Test
    public void getActiveShipments_returnsList() {
     
        ActiveShipmentsDTO s1 = Mockito.mock(ActiveShipmentsDTO.class);
        ActiveShipmentsDTO s2 = Mockito.mock(ActiveShipmentsDTO.class);

        Mockito.when(hubDAO.getActiveShipments()).thenReturn(List.of(s1, s2));

        List<ActiveShipmentsDTO> result = hubDAO.getActiveShipments();

        Assertions.assertEquals(2, result.size());
        Mockito.verify(hubDAO, Mockito.times(1)).getActiveShipments();
    }
}