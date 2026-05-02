package student101812.servlets;

import jakarta.servlet.http.Cookie;
import student101812.beans.User;
import student101812.dao.CartDAO;
import student101812.dao.CartDAOImpl;
import student101812.dao.UserDAO;
import student101812.dao.UserDAOImpl;
import student101812.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAOImpl();
    private CartDAO cartDAO = new CartDAOImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) action = "";
        action = action.replaceAll("/$", "");

        switch (action) {
            case "/register":
                register(req, resp);
                break;
            case "/login":
                login(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null) action = "";
        action = action.replaceAll("/$", "");

        switch (action) {
            case "/logout":
                logout(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        // Хэшируем пароль перед сохранением
        String hashedPassword = PasswordUtil.hashPassword(password);

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(hashedPassword);
        user.setRole("USER");

        if (userDAO.register(user)) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        } else {
            resp.sendRedirect(req.getContextPath() + "/register.jsp?error=1");
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        ArrayList<String> cartItemIds = new ArrayList<>();
        Cookie[] cookies = req.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("cartItemIds")) {
                    cartItemIds = new ArrayList<String>(Arrays.asList(c.getValue().split(":")));
                }
            }
        }

        User user = userDAO.findByEmail(email);
        // Проверяем пароль с использованием BCrypt
        if (user != null && PasswordUtil.checkPassword(password, user.getPassword())) {
            req.getSession().setAttribute("user", user);

            if (!cartItemIds.isEmpty()) {
                cartDAO.syncCart(user.getId(), cartItemIds);
            }

            Cookie c = new Cookie("cartItemIds", null);
            c.setPath("/");
            c.setMaxAge(0);
            resp.addCookie(c);

//            resp.sendRedirect(req.getContextPath() + "/products");
//            System.out.println(req.getContextPath() + "/products");
//            System.out.println(req.getSession().getAttribute("loginCaller"));
//            System.out.println(req.getSession().getAttribute("loginCaller").toString());
//            resp.sendRedirect(req.getSession().getAttribute("loginCaller").toString());

            if (req.getSession().getAttribute("loginCaller") == null) {
                resp.sendRedirect(req.getContextPath() + "/products");
            } else {
                resp.setStatus(HttpServletResponse.SC_TEMPORARY_REDIRECT);
                resp.setHeader("Location", req.getSession().getAttribute("loginCaller").toString());
            }
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp?error=1");
        }
    }

    private void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.getSession().invalidate();
//        resp.sendRedirect(req.getContextPath() + "/login.jsp");
        resp.sendRedirect(req.getContextPath() + "/products");
    }
}
