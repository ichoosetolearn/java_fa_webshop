package student101812.dao;

import student101812.beans.Product;

import java.util.List;

public interface ProductDAO {
    List<Product> getAllProducts();
    List<Product> getProductsByCategoryId(int categoryId);
    Product getProductById(int productId);
}
