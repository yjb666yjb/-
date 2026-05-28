package org.example.talkingplace.servlet;

import org.example.talkingplace.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

public class RegisterServlet extends HttpServlet {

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
        String error = request.getParameter("error");
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String nickname = request.getParameter("nickname");

        if (username == null || username.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/register?error=" + encodeError("用户名不能为空"));
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/register?error=" + encodeError("密码不能为空"));
            return;
        }
        if (!password.equals(confirmPassword)) {
            response.sendRedirect(request.getContextPath() + "/register?error=" + encodeError("两次输入的密码不一致"));
            return;
        }

        UserService userService = UserService.getInstance();
        boolean success = userService.register(username.trim(), password, nickname);

        if (success) {
            response.sendRedirect(request.getContextPath() + "/login?error=" + encodeError("注册成功，请登录"));
        } else {
            response.sendRedirect(request.getContextPath() + "/register?error=" + encodeError("用户名已存在，请更换用户名"));
        }
    }
}
