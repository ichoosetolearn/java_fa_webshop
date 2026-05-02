package student101812.dao;

import student101812.beans.CartItem;
import student101812.beans.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CartDAOImpl implements CartDAO {
    @Override
    public boolean addToCart(CartItem item) {
        String checkSql = "SELECT quantity FROM cart WHERE user_id = ? AND product_id = ?";
        String insertSql = "INSERT INTO cart (user_id, product_id, quantity) VALUES (?, ?, ?)";
        String updateSql = "UPDATE cart SET quantity = quantity + ? WHERE user_id = ? AND product_id = ?";
        
        try (Connection conn = DBConnection2.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, item.getUserId());
            checkStmt.setInt(2, item.getProductId());
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, item.getQuantity());
                updateStmt.setInt(2, item.getUserId());
                updateStmt.setInt(3, item.getProductId());
                updateStmt.executeUpdate();
            } else {
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, item.getUserId());
                insertStmt.setInt(2, item.getProductId());
                insertStmt.setInt(3, item.getQuantity());
                insertStmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCartItem(int userId, int productId, int quantity) {
        String sql = "UPDATE cart SET quantity = ? WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, productId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean removeFromCart(int userId, int productId) {
        String sql = "DELETE FROM cart WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<CartItem> getCartItems(int userId) {
        List<CartItem> cartItems = new ArrayList<>();
        String sql = "SELECT c.*, p.name, p.description, p.price, p.category_id " +
                     "FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id = ?";
        try (Connection conn = DBConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                CartItem item = new CartItem();
                item.setUserId(rs.getInt("user_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                
                Product product = new Product();
                product.setId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setPrice(rs.getDouble("price"));
                product.setCategoryId(rs.getInt("category_id"));
                item.setProduct(product);
                
                cartItems.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cartItems;
    }

    @Override
    public List<CartItem> getCartItems(ArrayList<String> cartItemIds) {
        List<CartItem> cartItems = new ArrayList<>();
        String cartItemIdsForQuery = cartItemIds.stream().map(id -> String.format("row(%s)", id)).
                collect(Collectors.joining(","));

        if (cartItemIds.size() > 0) {
            String sql = "select c.*, p.name, p.description, p.price, p.category_id \n" +
                    "from (\n" +
                    "\tselect -1 user_id, product_id, count(*) quantity\n" +
                    "\tfrom (\n" +
                    "\t\tvalues " + cartItemIdsForQuery +
                    "\t) cart (product_id)\n" +
                    "\tgroup by product_id \n" +
                    ") c\n" +
                    "JOIN products p ON c.product_id = p.id";

            try (Connection conn = DBConnection2.getConnection();
                 Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery(sql);

                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));

                    Product product = new Product();
                    product.setId(rs.getInt("product_id"));
                    product.setName(rs.getString("name"));
                    product.setDescription(rs.getString("description"));
                    product.setPrice(rs.getDouble("price"));
                    product.setCategoryId(rs.getInt("category_id"));
                    item.setProduct(product);

                    cartItems.add(item);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return cartItems;
    }

    @Override
    public boolean clearCart(int userId) {
        String sql = "DELETE FROM cart WHERE user_id = ?";
        try (Connection conn = DBConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean syncCart(int userId, ArrayList<String> cartItemIds) {
        List<CartItem> cartItems = getCartItems(cartItemIds);

        clearCart(userId);

        for (CartItem cartItem : cartItems) {
            cartItem.setUserId(userId);
            addToCart(cartItem);
        }

        return true;
    }

    @Override
    public int getItemCount(int userId) {
        int itemCount = 0;
        String sql = "SELECT ifnull(sum(quantity), 0) cnt " +
                "FROM cart c WHERE c.user_id = ?";

        try (Connection conn = DBConnection2.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                itemCount = rs.getInt("cnt");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return itemCount;
    }
}
