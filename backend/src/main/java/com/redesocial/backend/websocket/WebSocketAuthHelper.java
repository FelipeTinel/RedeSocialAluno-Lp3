package com.redesocial.backend.websocket;

import org.springframework.security.core.Authentication;
import org.springframework.web.socket.WebSocketSession;

import com.redesocial.backend.security.StudentUserDetails;

final class WebSocketAuthHelper {

    private WebSocketAuthHelper() {
    }

    // extrai id do estudante autenticado
    static Long resolveStudentId(WebSocketSession session) {
        if (session.getPrincipal() instanceof Authentication auth
                && auth.getPrincipal() instanceof StudentUserDetails user) {
            return user.getId();
        }
        return null;
    }
}
