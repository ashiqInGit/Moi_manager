package core.filters;

import utils.JwtUtil;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import utils.ConfigLoader;


public class AuthFilter implements Filter { // Need to Add later

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.sendError(401, "Missing or invalid token");
            return;
        }

        try {
            String jwt = token.substring(7);
            JwtUtil.validateToken(jwt);
            chain.doFilter(request, response);

        } catch (Exception e) {
            response.sendError(401, "Invalid token");
        }
    }
}
