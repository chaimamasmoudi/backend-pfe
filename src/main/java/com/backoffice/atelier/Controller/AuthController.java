package com.backoffice.atelier.Controller;

import com.backoffice.atelier.DTO.ChangePasswordRequest;
import com.backoffice.atelier.DTO.ForgotPasswordRequest;
import com.backoffice.atelier.DTO.LoginRequest;
import com.backoffice.atelier.DTO.RegisterRequest;
import com.backoffice.atelier.DTO.TokenResponse;
import com.backoffice.atelier.DTO.VerifyCodeRequest;
import com.backoffice.atelier.services.AuthService;
import jakarta.mail.MessagingException;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest req) {
        System.out.println(">>> REGISTER HIT: " + req.getEmail());
        return authService.register(req);
    }

    @PostMapping("/verify-register-code")
    public String verifyRegister(@RequestBody VerifyCodeRequest req) {
        return authService.verifyRegisterCode(req);
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/refresh-token")
    public TokenResponse refresh(@RequestParam String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgotPasswordRequest req) {
        return authService.forgotPassword(req);
    }

    @PostMapping("/verify-reset-code")
    public String verifyResetCode(@RequestBody VerifyCodeRequest req) throws MessagingException {
        return authService.verifyResetCode(req);
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String email,
                                 @RequestBody ChangePasswordRequest req) throws MessagingException {
        return authService.changePassword(email, req);
    }
}