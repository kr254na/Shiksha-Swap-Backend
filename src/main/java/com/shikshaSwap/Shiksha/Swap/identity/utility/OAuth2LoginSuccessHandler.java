package com.shikshaSwap.Shiksha.Swap.identity.utility;

import com.shikshaSwap.Shiksha.Swap.identity.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private JwtService jwtService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        // Generate our internal JWT for this Google User
        String token = jwtService.generateToken(email);

        // Redirect back to Flutter app with the token as a query param
        // Your Flutter app should handle this deep link
        //String targetUrl = "shikshaswap://login-callback?token=" + token;
        String targetUrl = "http://localhost:8081/api/auth/test/token="+token;
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}