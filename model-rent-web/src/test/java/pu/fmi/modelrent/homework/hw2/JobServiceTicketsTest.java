package pu.fmi.modelrent.homework.hw2;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;
import pu.fmi.modelrent.service.JobService;
import pu.fmi.modelrent.service.PriceCalculator;

/**
 * Домашна работа 2: Поддръжката на ModelRent.
 *
 * <p>Всички тестове от домашното се пишат в този клас. Полетата, анотациите, {@code @BeforeEach} и
 * помощните методи ги добавяте вие. Пример за тест към тикет: {@link TicketExampleTest}.
 */
class JobServiceTicketsTest {

  // ==================== Част 1. Тестът, на който никой не вярва ====================

  // 1а. Пуснете теста completeJobTest. Той се изпълнява 50 пъти, всички опити едновременно.
  //     Обяснете защо е бавен и защо понякога пада:
  //     напишете отговора като коментар над вашия тест от 1б.
  // @RepeatedTest(value = 50, name = "Опит {currentRepetition} от {totalRepetitions}")
  // @Execution(ExecutionMode.CONCURRENT)
  @Disabled
  void completeJobTest() {
    JobService jobService =
            new JobService(
                    new ModelRepository(),
                    new PriceCalculator(),
                    new NotificationService(),
                    new BillingService());
    Client ana = new Client("Ана", Role.STUDENT);
    Job job = jobService.submitJob(ana, "maritsa-small-1", 10_000);
    jobService.startJob(job.getId());

    jobService.completeJob(job.getId());

    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
  }

  // 1б. Вашият тест: бърз и винаги с един и същ резултат.
  //     Когато е готов, изтрийте completeJobTest.

  // ==================== Част 2. Пощенската кутия: основателно или не? ====================

  // Тикет #101

  // Тикет #102

  // Тикет #103

  // Тикет #104

  // Тикет #105
}
