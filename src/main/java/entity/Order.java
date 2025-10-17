package entity;
import java.sql.Date;

public class Order extends Entity {
    private Date orderDate;
    private int clientId;

    public Order() {}

    public Order(int id, Date orderDate, int clientId) {
        super(id);
        this.orderDate = orderDate;
        this.clientId = clientId;
    }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    @Override
    public String toString() {
        return "Order{id=" + id + ", orderDate=" + orderDate + ", clientId=" + clientId + "}";
    }
}
