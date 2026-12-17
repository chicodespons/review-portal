package dev.dedycker.review.clients;

import dev.dedycker.review.clients.internal.Client;
import dev.dedycker.review.clients.internal.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientManagement {

    private final ClientRepository clientRepository;

    ClientManagement(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public ClientDetails create(String name, String email) {
        String normalizedEmail = Client.normalize(email);
        if (clientRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyInUseException(normalizedEmail);
        }
        Client client = clientRepository.save(new Client(name, normalizedEmail));
        return toDetails(client);
    }

    @Transactional(readOnly = true)
    public List<ClientDetails> findAll() {
        return clientRepository.findAllByOrderByNameAsc().stream()
                .map(this::toDetails)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ClientDetails> findById(ClientId clientId) {
        return clientRepository.findById(clientId.value()).map(this::toDetails);
    }




    private ClientDetails toDetails(Client client) {
        return new ClientDetails(client.clientId(), client.getName(), client.getEmail(), client.getCreatedAt());
    }

}
