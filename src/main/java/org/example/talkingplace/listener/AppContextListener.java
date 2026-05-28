package org.example.talkingplace.listener;

import org.example.talkingplace.util.DBUtil;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();

        String dbUrl = ctx.getInitParameter("dbUrl");
        String dbUser = ctx.getInitParameter("dbUser");
        String dbPassword = ctx.getInitParameter("dbPassword");

        if (dbUrl != null && dbUser != null && dbPassword != null) {
            DBUtil.configure(dbUrl, dbUser, dbPassword);
        }

        initTables(ctx);
    }

    private void initTables(ServletContext ctx) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tp_users (" +
                "  username VARCHAR(50) PRIMARY KEY," +
                "  password VARCHAR(50) NOT NULL," +
                "  nickname VARCHAR(50)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tp_messages (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  timestamp BIGINT NOT NULL," +
                "  username VARCHAR(50) NOT NULL," +
                "  nickname VARCHAR(50)," +
                "  content TEXT NOT NULL," +
                "  INDEX idx_timestamp (timestamp)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );

            ctx.log("TalkingPlace 数据库表初始化完成");
        } catch (SQLException e) {
            System.err.println("数据库表初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
