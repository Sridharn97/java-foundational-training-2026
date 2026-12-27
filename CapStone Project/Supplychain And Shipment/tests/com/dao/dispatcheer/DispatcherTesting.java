package com.dao.dispatcheer;

import com.dao.DispatcherDAO;
import com.dao.impl.DispatcherDAOImpl;
import com.dto.ShipmentDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

public class DispatcherTesting {
    DispatcherDAO dispatcherDAO=new DispatcherDAOImpl();

    @Test
    public void getCarriers() {
        Assertions.assertEquals(3, dispatcherDAO.getCarriers().size());
        Assertions.assertEquals("CSK Express", dispatcherDAO.getCarriers().get(0).carrierName());
    }

    @Test
    public void getShipmentsByStatus() {
        Map<String, List<ShipmentDTO>> map = dispatcherDAO.getShipmentsByStatus();

        Assertions.assertEquals(3, map.size());
        Assertions.assertEquals(1, map.get("DELIVERED").size());
        Assertions.assertEquals(1, map.get("EXCEPTION").size());
        Assertions.assertEquals(5, map.values().stream().mapToInt(List::size).sum());
    }

    @Test
    public void assignCarrierToDeliveredShipment() {
        Assertions.assertEquals("Shipment not found, already delivered, or carrier already assigned",
                Assertions.assertThrows(RuntimeException.class,
                                () -> dispatcherDAO.assignCarrier(1, 1))
                        .getMessage());
    }
}
