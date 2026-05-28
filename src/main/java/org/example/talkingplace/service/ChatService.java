package org.example.talkingplace.service;

import org.example.talkingplace.model.Message;
import org.example.talkingplace.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChatService {
    private static final int MAX_MESSAGES_RETURN = 200;
    private static volatile ChatService instance;

    private ChatService() {}

    public static ChatService getInstance() {
        if (instance == null) {
            synchronized (ChatService.class) {
                if (instance == null) {
                    instance = new ChatService();
                }
            }
        }
        return instance;
    }

    public void addMessage(Message msg) {
        String sql = "INSERT INTO tp_messages (timestamp, username, nickname, content) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, msg.getTimestamp());
            ps.setString(2, msg.getUsername());
            ps.setString(3, msg.getNickname());
            ps.setString(4, msg.getContent());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Message> getMessagesSince(long sinceTimestamp) {
        String sql = "SELECT timestamp, username, nickname, content FROM tp_messages " +
                     "WHERE timestamp > ? ORDER BY timestamp ASC LIMIT ?";
        List<Message> result = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sinceTimestamp);
            ps.setInt(2, MAX_MESSAGES_RETURN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Message(
                            rs.getLong("timestamp"),
                            rs.getString("username"),
                            rs.getString("nickname"),
                            rs.getString("content")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
