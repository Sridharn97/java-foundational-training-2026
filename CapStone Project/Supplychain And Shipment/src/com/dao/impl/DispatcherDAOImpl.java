package com.dao.impl;

import com.dao.DispatcherDAO;
import com.dto.CarrierDTO;
import com.dto.ExceptionCaseDTO;
import com.dto.ShipmentDTO;
import com.repository.DispatcherRepository;

import java.util.*;
import java.util.stream.Collectors;

public class DispatcherDAOImpl implements DispatcherDAO {
    Scanner sc=new Scanner(System.in);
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

    @Override
    public List<ShipmentDTO> getShipmentsBySorting() {
        List<ShipmentDTO> list = dispatcherRepository.getShipments();
        IO.println("1 for all shipments");
        IO.println("2 for Sorting by status");
        IO.println("3 for Sorting by carrier name");
        int input = Integer.parseInt(sc.nextLine().trim());
        switch (input) {
            case 1 -> {
                IO.println("All shipments");
                return list;
            }
            case 2 -> {
                IO.println("Sorting by status");
                return list.stream()
                        .sorted((ShipmentDTO s1, ShipmentDTO s2) -> s1.status().compareToIgnoreCase(s2.status()))
                        .toList();
            }
            case 3 -> {
                List<String> carriers = list.stream()
                        .map(ShipmentDTO::carrierName)
                        .filter(name -> name != null)
                        .distinct()
                        .sorted()
                        .toList();
                if (carriers.isEmpty()) {
                    IO.println("No carrier is assigned to any shipment yet");
                    return List.of();
                }
                IO.println("Carriers available:");
                for (int i = 0; i < carriers.size(); i++) {
                    IO.println((i + 1) + " for " + carriers.get(i));
                }
                int choice = Integer.parseInt(sc.nextLine().trim());
                if (choice < 1 || choice > carriers.size()) {
                    IO.println("invalid input..");
                    return List.of();
                }
                String carrier = carriers.get(choice - 1);
                IO.println("Shipments of " + carrier);
                return list.stream()
                        .filter(s -> carrier.equals(s.carrierName()))
                        .toList();
            }
            default -> {
                IO.println("invalid input..");
                return List.of();
            }
        }
    }

    @Override
    public Map<String, List<ShipmentDTO>> getShipmentsByStatus() {
        List<ShipmentDTO> list = dispatcherRepository.getShipments();
        return list.stream()
                .collect(Collectors.groupingBy(ShipmentDTO::status, TreeMap::new, Collectors.toList()));
    }
}

