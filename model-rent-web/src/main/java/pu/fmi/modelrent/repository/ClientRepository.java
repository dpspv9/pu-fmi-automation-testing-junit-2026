package pu.fmi.modelrent.repository;

import java.util.ArrayList;
import java.util.List;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.enums.Role;

/**
 * Регистрираните клиенти. Пази данните в паметта, точно като ModelRepository.
 *
 * <p>Нужен е заради уеб слоя: през HTTP клиентът идва само като име („ana“), а квотата се брои
 * върху един и същ обект Client между заявките.
 */
public class ClientRepository {

  private final List<Client> clients = new ArrayList<>();

  public ClientRepository() {
    clients.add(new Client("ana", Role.STUDENT));
    clients.add(new Client("boris", Role.PHD));
    clients.add(new Client("vera", Role.TEACHER));
    clients.add(new Client("acme", Role.PARTNER));
  }

  /** Връща клиента с даденото име или null, ако няма такъв. */
  public Client findByName(String name) {
    return clients.stream()
        .filter(client -> client.getName().equals(name))
        .findFirst()
        .orElse(null);
  }

  public List<Client> findAll() {
    return clients;
  }
}
