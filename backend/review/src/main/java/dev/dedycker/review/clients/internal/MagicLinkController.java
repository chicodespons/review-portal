package dev.dedycker.review.clients.internal;

import dev.dedycker.review.security.SessionLogin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth/magic-link")
public class MagicLinkController {

    private final MagicLinkService magicLinkService;
    private final SessionLogin sessionLogin;

    MagicLinkController(MagicLinkService magicLinkService, SessionLogin sessionLogin) {
        this.magicLinkService = magicLinkService;
        this.sessionLogin = sessionLogin;
    }

    record LinkRequest(@NotBlank String email) {
    }

    record VerifyRequest(@NotBlank String token){}

    record LoggedInClient(String clientId, List<String> roles) {}

    @PostMapping
    ResponseEntity<Void> requestLink(@Valid @RequestBody LinkRequest linkRequest) {
        magicLinkService.requestLink(linkRequest.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/verify")
    ResponseEntity<LoggedInClient> verify(@Valid @RequestBody VerifyRequest verifyRequest,
                                          HttpServletRequest request,
                                          HttpServletResponse response) {

        return magicLinkService.verify(verifyRequest.token())
                .map(clientId -> {
                    Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                            clientId.value().toString(),
                            null,
                            AuthorityUtils.createAuthorityList("ROLE_CLIENT"));
                    sessionLogin.login(authentication, request, response);
                    return ResponseEntity.ok(new LoggedInClient(clientId.value().toString(), List.of("ROLE_CLIENT")));
                })
                .orElseGet(() -> ResponseEntity.status(401).build());

    }
}
