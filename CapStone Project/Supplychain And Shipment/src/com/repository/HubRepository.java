package com.repository;

import com.dto.ActiveShipmentsDTO;
import com.dto.ScanEventDTO;
import com.model.ExceptionCase;
import com.model.ScanEvent;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HubRepository {

    public static void recordScan(ScanEvent scan) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "insert into Scan_Event(event_type, Shipment_Shipmetn_id, scan_time, Hub_Hub_id) values (?, ?, now(), ?)";
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, scan.getEventType().toString());
            pstmt.setInt(2, scan.getShipmentId());
            pstmt.setInt(3, scan.getHubId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public static List<ScanEventDTO> getScanHistory(int shipmentid) {
        List<ScanEventDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select shipment_id, scanned_at, event_type, hub_name
                    from viewscanhistory
                    where shipment_id = ?
                    order by scanned_at
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, shipmentid);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new ScanEventDTO(
                        rst.getInt("shipment_id"),
                        rst.getObject("scanned_at", LocalDateTime.class),
                        rst.getString("event_type"),
                        rst.getString("hub_name")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }


    public static int raiseException(ExceptionCase exceptionCase) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "insert into exception_case(reason, opened_at, case_status, Shipment_Shipmetn_id) values (?, now(), 'OPEN', ?)";
            PreparedStatement pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, exceptionCase.getReason());
            pstmt.setInt(2, exceptionCase.getShipmentId());
            pstmt.executeUpdate();
            ResultSet rst = pstmt.getGeneratedKeys();
            rst.next();
            return rst.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<ActiveShipmentsDTO> getActiveShipments() {
        List<ActiveShipmentsDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select v.shipment_id, v.status_name, v.carrier_name, v.expected_at, v.is_overdue,
                           (select h.Hub_name
                            from Scan_Event se
                            inner join Hub h on h.Hub_id = se.Hub_Hub_id
                            where se.Shipment_Shipmetn_id = v.shipment_id
                            order by se.scan_time desc
                            limit 1) as last_hub
                    from viewshipmentdetails v
                    where v.status_name <> 'DELIVERED'
                    order by v.is_overdue desc, v.expected_at
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new ActiveShipmentsDTO(
                        rst.getInt("shipment_id"),
                        rst.getString("status_name"),
                        rst.getString("carrier_name"),
                        rst.getObject("expected_at", LocalDateTime.class),
                        rst.getBoolean("is_overdue"),
                        rst.getString("last_hub")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }
}
