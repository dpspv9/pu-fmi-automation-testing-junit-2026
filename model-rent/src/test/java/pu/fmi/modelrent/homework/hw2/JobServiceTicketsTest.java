package pu.fmi.modelrent.homework.hw2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.external.PaymentDeclinedException;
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
 * <p>Кое какво е:
 * - BillingService и NotificationService са mock: фалшиви, бързи, без истински пари и имейли;
 * - ModelRepository и PriceCalculator са истински (те са бързи и предвидими);
 * - Client е истински, а когато трябва да проверим извикванията му, е spy;
 * - AiModel и Job винаги са истински.
 */
@ExtendWith(MockitoExtension.class)
class JobServiceTicketsTest {

  @Mock private BillingService billingService;
  @Mock private NotificationService notificationService;

  private JobService jobService;

  @BeforeEach
  void setUp() {
    jobService = new JobService(
        new ModelRepository(), new PriceCalculator(), notificationService, billingService);
  }

  /** Помощен метод: подава задача на maritsa-small-1 и я стартира (статус RUNNING). */
  private Job runningJob(Client client, long tokens) {
    Job job = jobService.submitJob(client, "maritsa-small-1", tokens);
    jobService.startJob(job.getId());
    return job;
  }

  // ==================== Част 1. Тестът, на който никой не вярва ====================

  // 1а. Старият тест беше бавен, защото ползваше истинските BillingService и NotificationService:
  //     банката чака 1,5 секунди, а имейл сървърът 2 секунди, т.е. около 3,5 секунди за всеки опит.
  //     Понякога падаше, защото BillingService с Random отказва около 1 от 10 плащания и тогава
  //     completeJob хвърля ModelRentException „Payment declined“ (от 50 опита падат средно около 5).
  //     Новият тест ползва mock-ове вместо тях, затова е бърз и винаги дава един и същ резултат.
  @Test
  void completeJobChargesClientSendsMessageAndFreesModel() {
    Client ana = new Client("Ана", Role.STUDENT);
    Job job = runningJob(ana, 10_000);

    jobService.completeJob(job.getId());

    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(job.getModel().isBusy()).isFalse();
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(10_000);
    verify(billingService, times(1)).charge(ana, job.getPrice());
    verify(notificationService).send(ana, "Job #1 completed");
  }

  // ==================== Част 2. Пощенската кутия: основателно или не? ====================

  // Тикет #101: НЕОСНОВАТЕЛНО - задачата наистина остава RUNNING и моделът е зает, но токените на Ана
  // не са изразходвани (addUsedTokens изобщо не е извикан), така че страхът ѝ е напразен.
  @Test
  void ticket101_paymentDeclined_nothingIsRecorded() {
    Client ana = spy(new Client("Ана", Role.STUDENT));
    Job job = runningJob(ana, 10_000);
    doThrow(new PaymentDeclinedException("Card declined"))
        .when(billingService).charge(any(), any());

    assertThatThrownBy(() -> jobService.completeJob(job.getId()))
        .isExactlyInstanceOf(ModelRentException.class)
        .hasMessage("Payment declined");

    assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
    assertThat(job.getModel().isBusy()).isTrue();
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(0);
    verify(ana, never()).addUsedTokens(anyLong());
    verifyNoInteractions(notificationService);
  }

  // Тикет #102: НЕОСНОВАТЕЛНО - задачата наистина струва 0.00, но charge изобщо не е извикан,
  // значи опит за плащане няма.
  @Test
  void ticket102_freeJob_isNotCharged() {
    Client maria = new Client("Мария", Role.PHD);
    Job job = runningJob(maria, 1);
    assertThat(job.getPrice()).isEqualByComparingTo("0.00");

    jobService.completeJob(job.getId());

    verify(billingService, never()).charge(any(), any());
    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    verify(notificationService).send(maria, "Job #1 completed");
  }

  // Тикет #103: НЕОСНОВАТЕЛНО - имейлът наистина не е тръгнал, но задачата е приключена,
  // затова е правилно Георги да е таксуван с цената ѝ.
  @Test
  void ticket103_emailServerDown_jobIsStillCompleted() {
    Client georgi = new Client("Георги", Role.PARTNER);
    Job job = runningJob(georgi, 10_000);
    doThrow(new RuntimeException("SMTP server is down"))
        .when(notificationService).send(any(), anyString());

    assertThatCode(() -> jobService.completeJob(job.getId())).doesNotThrowAnyException();

    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(job.getModel().isBusy()).isFalse();
    assertThat(georgi.getUsedTokensThisMonth()).isEqualTo(10_000);
    assertThat(job.getPrice()).isEqualByComparingTo("1.00");
    verify(billingService, times(1)).charge(georgi, job.getPrice());
  }

  // Тикет #104: НЕОСНОВАТЕЛНО - charge е извикан два пъти, но първия път банката е отказала,
  // така че парите са взети само веднъж, а токените са добавени само веднъж.
  @Test
  void ticket104_declinedThenPaid_chargedAndCountedOnce() {
    Client ana = spy(new Client("Ана", Role.STUDENT));
    Job job = runningJob(ana, 10_000);
    doThrow(new PaymentDeclinedException("Card declined"))
        .doNothing()
        .when(billingService).charge(ana, job.getPrice());

    // Първи опит: банката отказва
    assertThatThrownBy(() -> jobService.completeJob(job.getId()))
        .isExactlyInstanceOf(ModelRentException.class)
        .hasMessage("Payment declined");

    // Между двата опита: нищо не е записано
    assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(0);

    // Втори опит: банката приема
    jobService.completeJob(job.getId());

    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(10_000);
    verify(billingService, times(2)).charge(ana, job.getPrice());
    verify(ana, times(1)).addUsedTokens(10_000);
    verify(notificationService, times(1)).send(ana, "Job #1 completed");
  }

  // Тикет #105: ОСНОВАТЕЛНО - задачата наистина е безплатна (0.00), но системата пак е добавила
  // 1 токен към изразходваните на Мария, защото квотата се брои в токени, а не в пари.
  @Test
  void ticket105_freeJob_stillCountsTokens() {
    Client maria = new Client("Мария", Role.PHD);
    Job job = runningJob(maria, 1);

    jobService.completeJob(job.getId());

    assertThat(job.getPrice()).isEqualByComparingTo("0.00");
    assertThat(maria.getUsedTokensThisMonth()).isEqualTo(1);
  }
}
