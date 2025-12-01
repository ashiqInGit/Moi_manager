package core.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

import utils.ConfigLoader;

public class SecurityFilter implements Filter {

    private boolean failOpen;

    @Override
    public void init(FilterConfig filterConfig) {
        try {
            failOpen = Boolean.parseBoolean(ConfigLoader.get("security.failOpen"));
        } catch (Exception e) {
            failOpen = true;
        }
        System.out.println("[Security] Filter initialized. FailOpen=" + failOpen);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        // Set HTTP Security Headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        try {
            Map<String, String[]> params = request.getParameterMap();
            for (String key : params.keySet()) {
                for (String val : params.get(key)) {
                    if (!isInputSafe(key, val)) {
                        response.setStatus(400);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\":\"Invalid input detected: " + key + "\"}");
                        return;
                    }
                }
            }
            chain.doFilter(req, res);
        } catch (Exception e) {

            /*
            This code will only execute if there's an unexpected error on try block, not on input validation,

           If there's an issue on given param, isInputSafe will return false and respond with 400 error to client
           execution will not reach this catch block.

           You can throw the exception manually from isInputSafe method and then handle this part and also the response part.
            */

            if (failOpen) {
                chain.doFilter(req, res);
            } else {
                response.setStatus(500);
                response.getWriter().write("{\"error\":\"Security validation failed.\"}");
            }
        }
    }

    private boolean isInputSafe(String key, String value) {
        if (value == null || value.isEmpty()) return true;

        // blacklisted some common characters (HTML/JS/SQL special chars)
        String blacklist = "<>\"'%;()&+{}";
        for (char c : blacklist.toCharArray()) {
            if (value.indexOf(c) >= 0) return false;
        }

        // Enforce length limits
        if (value.length() > 5000) return false;

        // Basic whitelist examples
        if (key.toLowerCase().contains("email")) {
            return value.matches("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
        } else if (key.toLowerCase().contains("phone") || key.toLowerCase().contains("mobile")) {
            return value.matches("^[0-9]{8,15}$");
        } else if (key.toLowerCase().contains("amount") || key.toLowerCase().endsWith("id")) {
            return value.matches("^[0-9]+$");
        }

        return true; // generic safe input (I guess)
    }
}
