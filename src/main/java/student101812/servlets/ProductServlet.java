package student101812.servlets;

import student101812.beans.Product;
import student101812.beans.Category;
import student101812.beans.User;
import student101812.dao.ProductDAO;
import student101812.dao.ProductDAOImpl;
import student101812.dao.CategoryDAO;
import student101812.dao.CategoryDAOImpl;
import student101812.dao.CartDAO;
import student101812.dao.CartDAOImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//@WebServlet(urlPatterns = {"/", "/products/*"})
@WebServlet("/products/*")
public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO = new ProductDAOImpl();
    private CategoryDAO categoryDAO = new CategoryDAOImpl();
    private CartDAO cartDAO = new CartDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) action = "";
        action = action.replaceAll("/$", "");
        User user = (User) req.getSession().getAttribute("user");

        if (user != null) {
            req.getSession().setAttribute("cartItemCount", cartDAO.getItemCount(user.getId()));
        }

        switch (action) {
            case "":
                listProducts(req, resp);
                break;
            case "/category":
                listProductsByCategory(req, resp);
                break;
            case "/details":
                showProductDetails(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listProducts(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Product> products = productDAO.getAllProducts();
        List<Category> categories = categoryDAO.getAllCategories();
        req.setAttribute("products", products);
        req.setAttribute("categories", categories);
        req.getRequestDispatcher("/products.jsp").forward(req, resp);
//        req.getRequestDispatcher("/products.jsp").forward(req, resp);
    }

    private void listProductsByCategory(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int categoryId = Integer.parseInt(req.getParameter("categoryId"));
        List<Product> products = productDAO.getProductsByCategoryId(categoryId);
        List<Category> categories = categoryDAO.getAllCategories();
        req.setAttribute("products", products);
        req.setAttribute("categories", categories);
        req.getRequestDispatcher("/products.jsp").forward(req, resp);
    }

    private void showProductDetails(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int productId = Integer.parseInt(req.getParameter("id"));
        Product product = productDAO.getProductById(productId);
        req.setAttribute("product", product);
        req.getRequestDispatcher("/product-details.jsp").forward(req, resp);
    }
}
