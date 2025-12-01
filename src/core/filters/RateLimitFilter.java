package core.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import utils.ConfigLoader;

public class RateLimitFilter implements Filter {

    private final Map<String, Deque<Long>> requestLog = new ConcurrentHashMap<>();
    private long windowMs;
    private int maxRequests;
    private boolean failOpen;

    @Override
    public void init(FilterConfig filterConfig) {
        try {
            windowMs = Long.parseLong(ConfigLoader.get("rateLimit.windowMs"));
            maxRequests = Integer.parseInt(ConfigLoader.get("rateLimit.maxRequests"));
            failOpen = Boolean.parseBoolean(ConfigLoader.get("security.failOpen"));
        } catch (Exception e) {
            windowMs = 60000;
            maxRequests = 30;
            failOpen = true;
        }
        System.out.println("[RateLimit] Initialized: " + maxRequests + " req / " + windowMs + "ms");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String clientKey = getClientIdentifier(request);
        long now = System.currentTimeMillis();

        try {
            requestLog.putIfAbsent(clientKey, new ArrayDeque<>());
            Deque<Long> timestamps = requestLog.get(clientKey);

            synchronized (timestamps) {
                // Removing timestamps older than the window
                while (!timestamps.isEmpty() && (now - timestamps.peekFirst() > windowMs)) {
                    timestamps.pollFirst();
                }

                if (timestamps.size() >= maxRequests) {
                    response.setStatus(429);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Rate limit exceeded. Try again later.\"}");
                    return;
                }

                timestamps.addLast(now);
            }

            chain.doFilter(req, res);

        } catch (Exception e) {
            if (failOpen) {
                chain.doFilter(req, res);
            } else {
                response.setStatus(503);
                response.getWriter().write("{\"error\":\"Rate limit check failed.\"}");
            }
        }
    }

    private String getClientIdentifier(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
