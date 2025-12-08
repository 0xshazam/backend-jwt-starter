package com.example.backend.security;

import com.example.backend.dto.LoginRequest;
import com.example.backend.entity.RefreshToken;
import com.example.backend.service.RefreshTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, JwtUtils jwtUtils, RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
        setFilterProcessesUrl("/api/auth/login");
    };

    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        try {
            LoginRequest creds = new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);
            //authenticationManager va vérifier
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            creds.getEmail(),
                            creds.getPassword(),
                            null
                    )
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException {
        UserDetailsImpl user = (UserDetailsImpl) authResult.getPrincipal();
        //if the auth is succeeded we generate the access token
        String accessToken = jwtUtils.generateJwtToken(authResult);
        //generate the refresh token now and save it to the db
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        //create HttpOnly cookie and letting the access token there in ("/")
        Cookie refreshCookie = new Cookie("refresh_token", refreshToken.getToken());
        refreshCookie.setHttpOnly(true);  //XSS protection
        refreshCookie.setSecure(true);    //httponly in production
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60); //7 days in seconds
        refreshCookie.setAttribute("SameSite", "Lax"); //csrf protection
        response.addCookie(refreshCookie);

        //returning user info with the access token
        Map<String, Object> body = new HashMap<>();
        body.put("accessToken", accessToken);
        body.put("type", "Bearer");
        body.put("email", user.getUsername());
        body.put("role", user.getAuthorities().iterator().next().getAuthority()); // unique role

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), body);
    }
}
