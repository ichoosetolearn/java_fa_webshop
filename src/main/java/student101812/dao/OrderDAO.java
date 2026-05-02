package student101812.dao;

import student101812.beans.Order;
import student101812.beans.OrderItem;
import student101812.beans.CartItem;

import java.util.List;

public interface OrderDAO {
    boolean createOrder(Order order, List<CartItem> cartItems);
    boolean removeOrder(Order order);
    List<Order> getOrderHistory(int userId);
    Order getOrderById(int orderId);
    List<OrderItem> getOrderItems(int orderId);
}
