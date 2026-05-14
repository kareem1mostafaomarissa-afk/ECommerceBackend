package com.ecommerce.filter;

import com.ecommerce.util.JwtUtil;
import io.jsonwebtoken.Claims;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("AuthFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String path = httpReq.getRequestURI();
        String method = httpReq.getMethod();

        if (path.contains("/login") || path.contains("/register") || path.contains("/home")
                || path.contains("/index.jsp") || path.contains(".css") || path.contains(".js")
                || path.contains(".png") || path.contains(".jpg")) {
            chain.doFilter(request, response);
            return;
        }

        if (method.equals("GET") && (path.contains("/api/products") || path.contains("/api/reviews"))) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpReq.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = httpReq.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            Claims claims = JwtUtil.validateToken(token);
            if (claims != null) {
                request.setAttribute("userId", Integer.parseInt(claims.getSubject()));
                request.setAttribute("username", claims.get("username"));
                request.setAttribute("role", claims.get("role"));
                chain.doFilter(request, response);
                return;
            }
        }

        httpRes.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        httpRes.setContentType("application/json");
        httpRes.getWriter().write("{\"error\": \"Unauthorized. Please login first.\"}");
    }

    @Override
    public void destroy() {
        System.out.println("AuthFilter destroyed.");
    }
}