package dao;

import entity.Order;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO implements AbstractDAO<Order> {
    private final Connection conn;

    public OrderDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void create(Order order) {
        String sql = "INSERT INTO Orders (order_date, client_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, order.getOrderDate());
            ps.setInt(2, order.getClientId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    order.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Order read(int id) {
        String sql = "SELECT * FROM Orders WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Order(rs.getInt("id"),
                        rs.getDate("order_date"),
                        rs.getInt("client_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void update(Order order) {
        String sql = "UPDATE Orders SET order_date=?, client_id=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, order.getOrderDate());
            ps.setInt(2, order.getClientId());
            ps.setInt(3, order.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM Orders WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Order> getAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new Order(rs.getInt("id"),
                        rs.getDate("order_date"),
                        rs.getInt("client_id")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getOrdersThisWeek() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders WHERE YEARWEEK(order_date, 1) = YEARWEEK(CURDATE(), 1)";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new Order(
                        rs.getInt("id"),
                        rs.getDate("order_date"),
                        rs.getInt("client_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getOrdersAbovePrice(BigDecimal minPrice) {
        List<Order> orders = new ArrayList<>();
        String sql = """
            SELECT o.id, o.order_date, o.client_id
            FROM Orders o
            JOIN Order_Dishes od ON o.id = od.order_id
            JOIN Dishes d ON od.dish_id = d.id
            GROUP BY o.id
            HAVING SUM(d.price) > ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, minPrice);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(new Order(rs.getInt("id"),
                        rs.getDate("order_date"),
                        rs.getInt("client_id")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public void deleteOldOrders() {
        String sql = "DELETE FROM Orders WHERE order_date < DATE_SUB(CURDATE(), INTERVAL 1 YEAR)";
        try (Statement stmt = conn.createStatement()) {
            int deleted = stmt.executeUpdate(sql);
            System.out.println("Удалено заказов: " + deleted);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addDishToOrder(int orderId, int dishId) {
        String sql = "INSERT INTO Order_Dishes (order_id, dish_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, dishId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}