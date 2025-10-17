package dao;

import entity.Dish;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class DishDAO implements AbstractDAO<Dish> {
    private final Connection conn;

    public DishDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void create(Dish dish) {
        String sql = "INSERT INTO Dishes (name, price, category) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dish.getName());
            ps.setBigDecimal(2, dish.getPrice());
            ps.setString(3, dish.getCategory());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    dish.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Dish read(int id) {
        String sql = "SELECT * FROM Dishes WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Dish(rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void update(Dish dish) {
        String sql = "UPDATE Dishes SET name=?, price=?, category=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dish.getName());
            ps.setBigDecimal(2, dish.getPrice());
            ps.setString(3, dish.getCategory());
            ps.setInt(4, dish.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM Dishes WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Dish> getAll() {
        List<Dish> dishes = new ArrayList<>();
        String sql = "SELECT * FROM Dishes";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dishes.add(new Dish(rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("category")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dishes;
    }

    public List<Dish> getDishesByClient(int clientId) {
        List<Dish> dishes = new ArrayList<>();
        String sql = """
            SELECT DISTINCT d.id, d.name, d.price, d.category
            FROM Dishes d
            JOIN Order_Dishes od ON d.id = od.dish_id
            JOIN Orders o ON od.order_id = o.id
            WHERE o.client_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                dishes.add(new Dish(rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("category")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dishes;
    }

    public List<Dish> getNeverOrderedDishes() {
        List<Dish> dishes = new ArrayList<>();
        String sql = """
            SELECT * FROM Dishes d
            WHERE d.id NOT IN (SELECT dish_id FROM Order_Dishes)
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dishes.add(new Dish(rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("category")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dishes;
    }
}