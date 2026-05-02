package student101812.dao;

import student101812.beans.CartItem;

import java.util.ArrayList;
import java.util.List;

public interface CartDAO {
    boolean addToCart(CartItem item);
    boolean updateCartItem(int userId, int productId, int quantity);
    boolean removeFromCart(int userId, int productId);
    List<CartItem> getCartItems(int userId);
    List<CartItem> getCartItems(ArrayList<String> cartItemIds);
    boolean clearCart(int userId);
    boolean syncCart(int userId, ArrayList<String> cartItemIds);
    int getItemCount(int userId);
}
