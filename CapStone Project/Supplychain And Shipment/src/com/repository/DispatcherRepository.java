package com.repository;

import com.dto.CarrierDTO;
import com.dto.ExceptionCaseDTO;
import com.dto.ShipmentDTO;
import com.utility.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DispatcherRepository {
    public List<ShipmentDTO> getShipments() {
        List<ShipmentDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select shipment_id, status_name, carrier_name, receiver_phone,
                           created_at, expected_at, delivered_at, is_overdue
                    from viewshipmentdetails
                    order by created_at desc
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new ShipmentDTO(
                        rst.getInt("shipment_id"),
                        rst.getString("status_name"),
                        rst.getString("carrier_name"),
                        rst.getString("receiver_phone"),
                        rst.getObject("created_at", LocalDateTime.class),
                        rst.getObject("expected_at", LocalDateTime.class),
                        rst.getObject("delivered_at", LocalDateTime.class),
                        rst.getBoolean("is_overdue")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }

    public List<CarrierDTO> getCarriers() {
        List<CarrierDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select c.carrier_id, c.carrier_name, ct.phone
                    from Carrier c
                    inner join Contact ct on ct.Contact_id = c.Contact_Contact_id
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new CarrierDTO(
                        rst.getInt("carrier_id"),
                        rst.getString("carrier_name"),
                        rst.getString("phone")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }

    public void assignCarrier(int shipmentId, int carrierId) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    update Shipment
                    set Carrier_carrier_id = ?
                    where Shipmetn_id = ?
                    and Shipment_Status_status_id <> (select status_id
                    from Shipment_Status
                    where status_name = 'DELIVERED')
                    and Carrier_carrier_id is null
                    """;
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, carrierId);
            pstmt.setInt(2, shipmentId);
            if (pstmt.executeUpdate() == 0) {
                throw new RuntimeException("Shipment not found, already delivered, or carrier already assigned");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1452) {
                throw new RuntimeException("Carrier not found", e);
            }
            throw new RuntimeException(e.getMessage());
        }
    }
    public List<ExceptionCaseDTO> getOpenExceptions() {
        List<ExceptionCaseDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select exception_case_id, shipment_id, reason, opened_at, shipment_status_name, hours_open
                    from viewopenexceptions
                    order by opened_at
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new ExceptionCaseDTO(
                        rst.getInt("exception_case_id"),
                        rst.getInt("shipment_id"),
                        rst.getString("reason"),
                        rst.getObject("opened_at", LocalDateTime.class),
                        rst.getString("shipment_status_name"),
                        rst.getInt("hours_open")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }

    public void resolveException(int caseid) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "update exception_case set case_status = 'RESOLVED', resolved_at = now() "
                    + "where case_id = ? and case_status = 'OPEN'";
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, caseid);
            if (pstmt.executeUpdate() == 0) {
                throw new RuntimeException("No open case with id " + caseid);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
