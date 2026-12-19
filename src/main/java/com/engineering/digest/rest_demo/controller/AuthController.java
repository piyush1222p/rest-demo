package com.engineering.digest.rest_demo.controller;

import com.engineering.digest.rest_demo.DTO.AuthDTO;
import com.engineering.digest.rest_demo.model.RefreshToken;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.services.JwtService;
import com.engineering.digest.rest_demo.services.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthenticationManager authenticationManager ;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private static final String OldRefreshToken = "refreshToken";

    @PostMapping("/login")
    public ResponseEntity<Map<String,String>> login(@RequestBody AuthDTO authRequest){
        log.info("login authRequest={}", authRequest.getUsername());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequest.getUsername(),
                        authRequest.getPassword()
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken((User) userDetails);
        return ResponseEntity.ok(Map.of(
                "token",token,
                OldRefreshToken,refreshToken.getToken()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>> logout(@RequestBody Map<String,String> request){
        String refreshToken = request.get(OldRefreshToken);
        refreshTokenService.logoutByToken(refreshToken);
        log.info("logout refreshToken={}", refreshToken);
        return ResponseEntity.ok(Map.of("message", "Logout successfully!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String,String>> refreshToken(@RequestBody Map<String,String> request){
        String tokenValue = request.get(OldRefreshToken);
        RefreshToken validateToken = refreshTokenService.verifyRefreshToken(tokenValue);
        RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(validateToken);
        String newAccessToken = jwtService.generateToken(newRefreshToken.getUser());
        log.info("Token refreshed for Username {}",validateToken.getUser().getName());
        return ResponseEntity.ok(Map.of(
                "accessToken" , newAccessToken,
                OldRefreshToken , newRefreshToken.getToken()
        ));
    }
}
