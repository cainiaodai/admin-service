package org.demo.admin.listener;

import jakarta.servlet.http.*;
import org.demo.admin.dto.OnlineSessionDTO;

import java.util.Map;

public class SessionListener implements HttpSessionListener, HttpSessionAttributeListener {

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        // 将失效的 Session 从在线用户列表里移除
        HttpSession session = se.getSession();
        @SuppressWarnings("unchecked")
        Map<String, OnlineSessionDTO> onlineUsers = (Map<String, OnlineSessionDTO>) session.getServletContext().getAttribute("onlineUsers");
        onlineUsers.remove(session.getId());
    }
}
