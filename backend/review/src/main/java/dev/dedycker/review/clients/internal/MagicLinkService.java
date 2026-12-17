package dev.dedycker.review.clients.internal;

import dev.dedycker.review.clients.ClientId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class MagicLinkService {

    private final SecureRandom random = new SecureRandom();

    private final ClientRepository clients;
    private final MagicLinkTokenRepository tokens;
    private final MagicLinkSender sender;
    private final MagicLinkProperties properties;

    MagicLinkService(ClientRepository clients,
                     MagicLinkTokenRepository tokens,
                     MagicLinkSender sender,
                     MagicLinkProperties properties) {

        this.clients = clients;
        this.tokens = tokens;
        this.sender = sender;
        this.properties = properties;
    }

    @Transactional
    public void requestLink(String email) {
        clients.findByEmail(Client.normalize(email)).ifPresent(client -> {
            String token = newToken();
            tokens.save(new MagicLinkToken(
                    client.getId(),
                    hash(token),
                    Instant.now().plus(properties.validity())));
            sender.send(client.getEmail(), client.getName(),
                    properties.baseUrl() + "/login/verify?token=" + token);
        });
    }

    @Transactional
    public Optional<ClientId> verify(String token) {
        String tokenHash = hash(token);
        if (tokens.markUsed(tokenHash, Instant.now()) == 0) {
            return Optional.empty();
        }
        return tokens.findByTokenHash(tokenHash)
                .map(t -> new ClientId(t.getClientId()));
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
