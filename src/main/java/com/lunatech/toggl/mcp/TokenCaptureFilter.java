package com.lunatech.toggl.mcp;

import io.quarkus.vertx.web.RouteFilter;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Intercepts every HTTP request and captures the Toggl API token from the
 * Authorization: Bearer header on POST /mcp/messages?sessionId=X requests.
 *
 * The sessionId query param is the MCP connection ID, so the token is stored
 * under that key and retrieved by tool methods via McpConnection.id().
 */
@ApplicationScoped
public class TokenCaptureFilter {

    @Inject
    TogglTokenStore tokenStore;

    private static final String MESSAGES_PREFIX = "/mcp/messages/";

    @RouteFilter(1)
    void captureToken(RoutingContext ctx) {
        String auth = ctx.request().getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            ctx.next();
            return;
        }
        String sessionId = extractSessionId(ctx.request().path());
        if (sessionId == null) {
            sessionId = ctx.request().getParam("sessionId");
        }
        if (sessionId != null && !sessionId.isBlank()) {
            tokenStore.store(sessionId, auth.substring(7).trim());
        }
        ctx.next();
    }

    private static String extractSessionId(String path) {
        if (path == null || !path.startsWith(MESSAGES_PREFIX)) return null;
        String id = path.substring(MESSAGES_PREFIX.length());
        int q = id.indexOf('?');
        return q >= 0 ? id.substring(0, q) : id;
    }
}
