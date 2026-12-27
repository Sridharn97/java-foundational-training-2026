package com.repository;

import com.dto.ScanEventDTO;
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


}
