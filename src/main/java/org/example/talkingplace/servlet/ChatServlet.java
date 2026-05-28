package org.example.talkingplace.servlet;

import org.example.talkingplace.listener.OnlineUserListener;
import org.example.talkingplace.model.Message;
import org.example.talkingplace.model.User;
import org.example.talkingplace.service.ChatService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ChatServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        long since = 0;
        String sinceParam = request.getParameter("since");
        if (sinceParam != null && !sinceParam.isEmpty()) {
            try {
                since = Long.parseLong(sinceParam);
            } catch (NumberFormatException ignored) {}
        }

        ChatService chatService = ChatService.getInstance();
        List<Message> messages = chatService.getMessagesSince(since);

        int onlineCount = OnlineUserListener.getOnlineCount();

        StringBuilder json = new StringBuilder();
        json.append("{\"onlineCount\":").append(onlineCount);
        json.append(",\"messages\":[");
        boolean first = true;
        for (Message msg : messages) {
            if (!first) json.append(",");
            json.append(msg.toJson());
            first = false;
        }
        json.append("]}");
        out.print(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.getWriter().print("{\"error\":\"请先登录\"}");
            return;
        }

        String content = request.getParameter("content");
        if (content == null || content.trim().isEmpty()) {
            response.getWriter().print("{\"error\":\"消息不能为空\"}");
            return;
        }

        Message msg = new Message(
                System.currentTimeMillis(),
                user.getUsername(),
                user.getNickname() != null ? user.getNickname() : user.getUsername(),
                content.trim()
        );

        ChatService.getInstance().addMessage(msg);
        response.getWriter().print("{\"success\":true}");
    }
}
