package org.example.talkingplace.servlet;

import org.example.talkingplace.model.User;
import org.example.talkingplace.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Base64;

public class LoginServlet extends HttpServlet {
    private static final String REMEMBER_COOKIE = "tp_remember";

    private String getCookiePath(HttpServletRequest request) {
        String ctx = request.getContextPath();
        return ctx.isEmpty() ? "/" : ctx;
    }

    private String encodeError(String error) {
        try {
            return URLEncoder.encode(error, "UTF-8");
        } catch (Exception e) {
            return error;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/chat.jsp");
            return;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (REMEMBER_COOKIE.equals(cookie.getName())) {
                    try {
                        String decoded = new String(Base64.getDecoder().decode(cookie.getValue()), "UTF-8");
                        String[] parts = decoded.split(":", 2);
                        if (parts.length == 2) {
                            request.setAttribute("rememberedUsername", parts[0]);
                            request.setAttribute("rememberedPassword", parts[1]);
                        }
                    } catch (Exception ignored) {}
                    break;
                }
            }
        }

        String error = request.getParameter("error");
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe");

        UserService userService = UserService.getInstance();
        User user = userService.login(username, password);

        if (user != null) {
            if ("on".equals(rememberMe)) {
                String raw = username + ":" + password;
                String encoded = Base64.getEncoder().encodeToString(raw.getBytes("UTF-8"));
                Cookie cookie = new Cookie(REMEMBER_COOKIE, encoded);
                cookie.setMaxAge(60 * 60 * 24 * 30);
                cookie.setPath(getCookiePath(request));
                cookie.setHttpOnly(true);
                response.addCookie(cookie);
            } else {
                Cookie cookie = new Cookie(REMEMBER_COOKIE, "");
                cookie.setMaxAge(0);
                cookie.setPath(getCookiePath(request));
                response.addCookie(cookie);
            }

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/chat.jsp");
        } else {
            response.sendRedirect(request.getContextPath() + "/login?error=" + encodeError("用户名或密码错误，请重新登录"));
        }
    }
}
