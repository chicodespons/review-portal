package dev.dedycker.review.security.internal;

import dev.dedycker.review.security.SessionLogin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SessionLogin sessionLogin;

    AuthController(AuthenticationManager authenticationManager, SessionLogin sessionLogin) {
        this.authenticationManager = authenticationManager;
        this.sessionLogin = sessionLogin;
    }

    record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    record CurrentUser(String name, List<String> roles) {
        static CurrentUser from(Authentication authentication) {
            return new CurrentUser(
                    authentication.getName(),
                    authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority).filter(Objects::nonNull)
                            .filter(authority -> authority.startsWith("ROLE_"))
                            .toList());
        }
    }

    @GetMapping("/csrf")
    Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of("headerName", csrfToken.getHeaderName(), "token", csrfToken.getToken());
    }

    @PostMapping("/login")
    ResponseEntity<CurrentUser> login(@Valid @RequestBody LoginRequest request,
                                      HttpServletRequest httpRequest,
                                      HttpServletResponse httpResponse) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
            sessionLogin.login(authentication, httpRequest, httpResponse);
            return ResponseEntity.ok(CurrentUser.from(authentication));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).build();
        }

    }

    @GetMapping("/me")
    ResponseEntity<CurrentUser> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(CurrentUser.from(authentication));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
}
