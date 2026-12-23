package dev.dedycker.review.clients.internal;

import dev.dedycker.review.clients.ClientDetails;
import dev.dedycker.review.clients.ClientId;
import dev.dedycker.review.clients.ClientManagement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clients")
class ClientController {

    private final ClientManagement clientManagement;

    ClientController(ClientManagement clientManagement) {
        this.clientManagement = clientManagement;
    }

    record CreateClientRequest(
            @NotBlank @Size(max = 200) String name,
            @NotBlank @Email @Size(max= 320) String email) {
    }

    @PostMapping
    ResponseEntity<ClientDetails> create(@Valid @RequestBody CreateClientRequest createClientRequest) {
        ClientDetails created = clientManagement.create(createClientRequest.name,  createClientRequest.email);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id().value())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    List<ClientDetails> findAll() {
        return clientManagement.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<ClientDetails> findById(@PathVariable UUID id) {
        return ResponseEntity.of(clientManagement.findById(new ClientId(id)));
    }
}
