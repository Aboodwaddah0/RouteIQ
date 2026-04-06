package com.example.shipment.security;

import com.example.shipment.shipment.service.CustomUserDetailsService;
import com.example.shipment.shipment.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. قراءة الهيدر
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // إذا ما في توكن كمل عادي
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. استخراج التوكن
        jwt = authHeader.substring(7);

        // 3. استخراج username من التوكن
        username = jwtService.extractUsername(jwt);

        // 4. إذا المستخدم مش authenticated
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 5. تحميل المستخدم من DB
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 6. تحقق من صحة التوكن
            if (jwtService.isTokenValid(jwt, userDetails)) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 7. حفظه في السيكيورتي
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 8. كمل الفلتر
        filterChain.doFilter(request, response);
    }
}