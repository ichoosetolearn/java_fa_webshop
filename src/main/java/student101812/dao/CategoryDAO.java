package student101812.dao;

import student101812.beans.Category;

import java.util.List;

public interface CategoryDAO {
    List<Category> getAllCategories();
    Category getCategoryById(int categoryId);
}
