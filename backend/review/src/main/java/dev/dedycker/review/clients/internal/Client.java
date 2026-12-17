package dev.dedycker.review.clients.internal;

import dev.dedycker.review.clients.ClientId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "clients")
public class Client {
    
    @Id
    private UUID id;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(nullable = false, length = 320, unique = true)
    private String email;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    protected Client() {
        
    }
    
    public Client(String name, String email) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = normalize(email);
        this.createdAt = Instant.now();
    }

    public static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public ClientId clientId() { return new ClientId(id); }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }


}
