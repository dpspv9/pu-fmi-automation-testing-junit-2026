package pu.fmi.modelrent.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.repository.ClientRepository;

/** Регистрираните клиенти и колко от квотата си са изразходвали. */
@RestController
@RequestMapping("/api/clients")
@Tag(name = "Клиенти", description = "Роли и изразходвана квота")
public class ClientController {

  private final ClientRepository clientRepository;

  public ClientController(ClientRepository clientRepository) {
    this.clientRepository = clientRepository;
  }

  @GetMapping
  @Operation(summary = "Всички клиенти")
  public List<Client> findAll() {
    return clientRepository.findAll();
  }

  @GetMapping("/{name}")
  @Operation(summary = "Един клиент по име")
  public Client findByName(@PathVariable String name) {
    Client client = clientRepository.findByName(name);
    if (client == null) {
      throw new ModelRentException("Client not found");
    }
    return client;
  }
}
