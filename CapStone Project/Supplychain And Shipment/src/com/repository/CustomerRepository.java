package com.repository;

import com.dto.OrderDTO;
import com.dto.OrderResultDTO;
import com.model.Customer;
import com.model.Orders;
import com.utility.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {
    public Customer getCustomerByUsername(String username) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select c.id, c.name
                    from Customer c
                    inner join User u on u.id = c.User_id
                    where u.user_name = ?
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rst = stmt.executeQuery();
            rst.next();
            Customer customer = new Customer();
            customer.setId(rst.getInt("id"));
            customer.setName(rst.getString("name"));
            return customer;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public double estimateCharge(double weight, boolean fragile) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select (select round(Charge * if(? = 1, 1.25, 1), 2)
                            from Weight
                            where Weight >= ?
                            order by Weight
                            limit 1) as charge
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setBoolean(1, fragile);
            stmt.setDouble(2, weight);
            ResultSet rst = stmt.executeQuery();
            rst.next();
            double charge = rst.getDouble("charge");

            return charge;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public OrderResultDTO placeOrder(Orders order) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "{CALL placeorder(?,?,?,?,?,?,?,?,?,?,?,?,?)}";
            CallableStatement callableStatement = con.prepareCall(sql);
            callableStatement.setInt(1, order.getCustomerId());
            callableStatement.setString(2, order.getItemName());
            callableStatement.setBoolean(3, order.isFragile());
            callableStatement.setDouble(4, order.getWeight());
            callableStatement.setString(5, order.getReceiver().getPhone());
            callableStatement.setString(6, order.getReceiver().getEmail());
            callableStatement.setString(7, order.getDeliveryAddress().getAddressLine());
            callableStatement.setString(8, order.getDeliveryAddress().getCity());
            callableStatement.setString(9, order.getDeliveryAddress().getState());
            callableStatement.setString(10, order.getDeliveryAddress().getPincode());
            callableStatement.registerOutParameter(11, Types.INTEGER);
            callableStatement.registerOutParameter(12, Types.INTEGER);
            callableStatement.registerOutParameter(13, Types.DECIMAL);
            callableStatement.execute();
            return new OrderResultDTO(
                    callableStatement.getInt(11),
                    callableStatement.getInt(12),
                    callableStatement.getDouble(13)
            );
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public List<OrderDTO> getMyOrders(int customerId) {
        List<OrderDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select order_id, item_name, is_fragile, weight_kg, ordered_at,
                           shipment_id, status_name, charge
                    from viewordersummary
                    where customer_id = ?
                    order by ordered_at desc
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, customerId);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                list.add(new OrderDTO(
                        rst.getInt("order_id"),
                        rst.getString("item_name"),
                        rst.getBoolean("is_fragile"),
                        rst.getDouble("weight_kg"),
                        rst.getObject("ordered_at", LocalDateTime.class),
                        rst.getInt("shipment_id"),
                        rst.getString("status_name"),
                        rst.getDouble("charge")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return list;
    }
}
