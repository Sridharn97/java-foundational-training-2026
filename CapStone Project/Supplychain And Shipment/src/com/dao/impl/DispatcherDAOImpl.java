package com.dao.impl;

import com.dao.DispatcherDAO;
import com.dto.CarrierDTO;
import com.dto.ExceptionCaseDTO;
import com.dto.ShipmentDTO;
import com.repository.DispatcherRepository;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DispatcherDAOImpl implements DispatcherDAO {
    DispatcherRepository dispatcherRepository=new DispatcherRepository();
    @Override
    public List<ShipmentDTO> getShipments() {
        List<ShipmentDTO> shipments=dispatcherRepository.getShipments();
        Map<String, Long> countByStatus = shipments.stream()
                .collect(Collectors.groupingBy(ShipmentDTO::status, TreeMap::new, Collectors.counting()));
        return shipments;
    }

    @Override
    public List<CarrierDTO> getCarriers() {
        return dispatcherRepository.getCarriers();
    }

    @Override
    public void assignCarrier(int shipmentId, int carrierId) {
        dispatcherRepository.assignCarrier(shipmentId, carrierId);
    }

    @Override
    public List<ShipmentDTO> getOverdueShipments() {
        return dispatcherRepository.getShipments().stream()
                .filter(ShipmentDTO::overdue)
                .toList();
    }

    @Override
    public List<ExceptionCaseDTO> getopenexceptions() {
        return dispatcherRepository.getOpenExceptions();
    }

    @Override
    public void resolveExceeption(int caseid) {
        dispatcherRepository.resolveException(caseid);
    }


}

