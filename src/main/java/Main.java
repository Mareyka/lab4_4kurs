import dao.ClientDAO;
import dao.DBConnection;
import dao.DishDAO;
import dao.OrderDAO;
import entity.Client;
import entity.Dish;
import entity.Order;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;

//orderDAO.delete(1);
//orderDAO.update(new Order(2, java.sql.Date.valueOf("2024-01-15"), 2));
//clientDAO.create(new Client(0,"маша", "+7 999 111-11-11"));

public class Main {
    public static void main(String[] args) {

        try (Connection conn = DBConnection.getConnection()) {
            ClientDAO clientDAO = new ClientDAO(conn);
            DishDAO dishDAO = new DishDAO(conn);
            OrderDAO orderDAO = new OrderDAO(conn);

            Client c1 = new Client(0, "Иванов Иван", "+7 999 111-11-11");
            Client c2 = new Client(0, "Петров Петр", "+7 999 222-22-22");
            Client c3 = new Client(0, "Сидоров Сидор", "+7 999 333-33-33");

            clientDAO.create(c1);
            clientDAO.create(c2);
            clientDAO.create(c3);

            Dish d1 = new Dish(0, "Пицца", new BigDecimal("450.00"), "Итальянская кухня");
            Dish d2 = new Dish(0, "Суши сет", new BigDecimal("1200.00"), "Японская кухня");
            Dish d3 = new Dish(0, "Борщ", new BigDecimal("250.00"), "Русская кухня");
            Dish d4 = new Dish(0, "Паста", new BigDecimal("500.00"), "Итальянская кухня");
            Dish d5 = new Dish(0, "Капуста", new BigDecimal("600.00"), "Украинская кухня");

            dishDAO.create(d1);
            dishDAO.create(d2);
            dishDAO.create(d3);
            dishDAO.create(d4);
            dishDAO.create(d5);

            Order o1 = new Order(0, new Date(System.currentTimeMillis()), c1.getId());
            Order o2 = new Order(0, new Date(System.currentTimeMillis()), c2.getId());
            Order o3 = new Order(0, new Date(System.currentTimeMillis()), c3.getId());

            orderDAO.create(o1);
            orderDAO.create(o2);
            orderDAO.create(o3);

            orderDAO.addDishToOrder(o1.getId(), d1.getId());
            orderDAO.addDishToOrder(o1.getId(), d3.getId());

            orderDAO.addDishToOrder(o2.getId(), d2.getId());
            orderDAO.addDishToOrder(o2.getId(), d4.getId());

            orderDAO.addDishToOrder(o3.getId(), d1.getId());

            System.out.println("Заказы этой недели:");
            orderDAO.getOrdersThisWeek().forEach(System.out::println);

            System.out.println("\nБлюда клиента Иванов:");
            dishDAO.getDishesByClient(c1.getId()).forEach(System.out::println);

            System.out.println("\nЗаказы дороже 500:");
            orderDAO.getOrdersAbovePrice(new BigDecimal("500")).forEach(System.out::println);

            System.out.println("\nНикогда не заказанные блюда:");
            dishDAO.getNeverOrderedDishes().forEach(System.out::println);

            System.out.println("\nУдаление заказов старше 1 года:");
            orderDAO.deleteOldOrders();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}