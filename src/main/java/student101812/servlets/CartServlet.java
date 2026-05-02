package student101812.servlets;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.Cookie;
import student101812.beans.User;
import student101812.beans.CartItem;
import student101812.dao.CartDAO;
import student101812.dao.CartDAOImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/cart/*")
public class CartServlet extends HttpServlet {
    private CartDAO cartDAO = new CartDAOImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) action = "";
        action = action.replaceAll("/$", "");

        User user = (User) req.getSession().getAttribute("user");
//        if (user == null) {
//            resp.sendRedirect(req.getContextPath() + "/login.jsp");
//            return;
//        }

        if (user == null) {
            switch (action) {
                case "/add":
                    addToCart(req, resp);
                    break;
                case "/remove":
                    removeFromCart(req, resp);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } else {
            switch (action) {
                case "/add":
                    addToCart(req, resp, user);
                    break;
                case "/remove":
                    removeFromCart(req, resp, user);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) action = "";
        action = action.replaceAll("/$", "");

        User user = (User) req.getSession().getAttribute("user");
//        if (user == null) {
//            resp.sendRedirect(req.getContextPath() + "/login.jsp");
//            return;
//        }

        switch (action) {
            case "":
                if (user == null) {
                    viewCart(req, resp);
                } else {
                    viewCart(req, resp, user);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void addToCart(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        int productId = Integer.parseInt(req.getParameter("productId"));
        int quantity = Integer.parseInt(req.getParameter("quantity"));

        CartItem item = new CartItem();
        item.setUserId(user.getId());
        item.setProductId(productId);
        item.setQuantity(quantity);

        if (cartDAO.addToCart(item)) {
            req.getSession().setAttribute("cartItemCount", cartDAO.getItemCount(user.getId()));
            resp.sendRedirect(req.getHeader("referer"));
        } else {
            resp.sendRedirect(req.getContextPath() + "/products?error=1");
        }
    }

    private void addToCart(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String productId = req.getParameter("productId");
        ArrayList<String> cartItemIds = new ArrayList<>();
        Cookie[] cookies = req.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("cartItemIds")) {
                    cartItemIds = new ArrayList<String>(Arrays.asList(c.getValue().split(":")));
                }
            }
        }

        cartItemIds.add(productId);

        Cookie c = new Cookie("cartItemIds", String.join(":", cartItemIds));
        c.setPath("/");
        c.setMaxAge(30 * 24 * 60 * 60);

        resp.addCookie(c);
        resp.sendRedirect(req.getHeader("referer"));
//        req.setAttribute("cartItemsCount", cartItems.size());
//        RequestDispatcher dispatcher = req.getRequestDispatcher("/products.jsp");
//        dispatcher.forward(req, resp);
    }

    private void removeFromCart(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        int productId = Integer.parseInt(req.getParameter("productId"));

        if (cartDAO.removeFromCart(user.getId(), productId)) {
            req.getSession().setAttribute("cartItemCount", cartDAO.getItemCount(user.getId()));
            resp.sendRedirect(req.getContextPath() + "/cart");
        } else {
            resp.sendRedirect(req.getContextPath() + "/cart?error=1");
        }
    }

    private void removeFromCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String productId = req.getParameter("productId");
        ArrayList<String> cartItemIds = new ArrayList<>();
        Cookie[] cookies = req.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("cartItemIds")) {
                    cartItemIds = new ArrayList<String>(Arrays.asList(c.getValue().split(":")));
                }
            }
        }

        cartItemIds.remove(productId);

        Cookie c = new Cookie("cartItemIds", String.join(":", cartItemIds));
        c.setPath("/");
        c.setMaxAge(30 * 24 * 60 * 60);

        resp.addCookie(c);
        resp.sendRedirect(req.getHeader("referer"));
    }

    private void viewCart(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        List<CartItem> cartItems = cartDAO.getCartItems(user.getId());
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        req.setAttribute("cartItems", cartItems);
        req.setAttribute("total", total);
        req.getRequestDispatcher("/cart.jsp").forward(req, resp);
    }

    private void viewCart(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ArrayList<String> cartItemIds = new ArrayList<>();
        Cookie[] cookies = req.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("cartItemIds")) {
                    cartItemIds = new ArrayList<String>(Arrays.asList(c.getValue().split(":")));
                }
            }
        }

        List<CartItem> cartItems = cartDAO.getCartItems(cartItemIds);
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        req.setAttribute("cartItems", cartItems);
        req.setAttribute("total", total);
        req.getRequestDispatcher("/cart.jsp").forward(req, resp);
    }
}
