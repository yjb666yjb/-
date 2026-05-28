package org.example.talkingplace.listener;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import jakarta.servlet.http.HttpSession;

public class OnlineUserListener implements HttpSessionListener {
    private static final AtomicInteger onlineCount = new AtomicInteger(0);
    private static final String COUNT_KEY = "onlineCount";

    public static int getOnlineCount() {
        return onlineCount.get();
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        int count = onlineCount.incrementAndGet();
        updateContext(se.getSession(), count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        int count = onlineCount.decrementAndGet();
        updateContext(se.getSession(), count);
    }

    private void updateContext(HttpSession session, int count) {
        ServletContext ctx = session.getServletContext();
        if (ctx != null) {
            ctx.setAttribute(COUNT_KEY, count);
        }
    }
}
