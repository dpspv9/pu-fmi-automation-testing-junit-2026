package pu.fmi.modelrent.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.repository.ClientRepository;
import pu.fmi.modelrent.service.JobService;
import pu.fmi.modelrent.web.dto.SubmitJobRequest;

/**
 * Жизненият цикъл на задачите през HTTP.
 *
 * <p>Контролерът е тънък: превежда HTTP към извикване на JobService и обратно. Цялата бизнес
 * логика остава в JobService.
 */
@RestController
@RequestMapping("/api/jobs")
@Tag(name = "Задачи", description = "Подаване, стартиране, приключване и отказ")
public class JobController {

  private final JobService jobService;
  private final ClientRepository clientRepository;

  public JobController(JobService jobService, ClientRepository clientRepository) {
    this.jobService = jobService;
    this.clientRepository = clientRepository;
  }

  /**
   * Тялото на заявката е отделен клас, SubmitJobRequest: клиентът знае само имената и броя
   * токени. Id, цената и статусът ги определя сървърът.
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Подаване на нова задача (статус QUEUED)")
  public Job submit(@RequestBody SubmitJobRequest request) {
    Client client = clientRepository.findByName(request.getClientName());
    if (client == null) {
      throw new ModelRentException("Client not found");
    }
    return jobService.submitJob(client, request.getModelName(), request.getTokens());
  }

  @GetMapping
  @Operation(summary = "Всички задачи")
  public List<Job> findAll() {
    return jobService.findAllJobs();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Една задача по id")
  public Job findById(@PathVariable Long id) {
    Job job = jobService.findJob(id);
    if (job == null) {
      throw new ModelRentException("Job not found");
    }
    return job;
  }

  @PostMapping("/{id}/start")
  @Operation(summary = "QUEUED → RUNNING, моделът става зает")
  public Job start(@PathVariable Long id) {
    return jobService.startJob(id);
  }

  @PostMapping("/{id}/complete")
  @Operation(summary = "RUNNING → COMPLETED: таксуване, освобождаване на модела, имейл")
  public Job complete(@PathVariable Long id) {
    return jobService.completeJob(id);
  }

  @PostMapping("/{id}/cancel")
  @Operation(summary = "QUEUED → CANCELED")
  public Job cancel(@PathVariable Long id) {
    return jobService.cancelJob(id);
  }
}
