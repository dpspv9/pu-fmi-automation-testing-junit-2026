package pu.fmi.modelrent;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.repository.ClientRepository;
import pu.fmi.modelrent.repository.ModelRepository;
import pu.fmi.modelrent.service.JobService;
import pu.fmi.modelrent.service.PriceCalculator;

/**
 * Сглобяването на приложението: кой обект с кой работи.
 *
 * <p>Досега го правехме на ръка с {@code new} (в main и в @BeforeEach). Сега го прави Spring:
 * всеки метод с @Bean създава един обект, а Spring го подава там, където е нужен.
 *
 * <p>Домейнните класове (JobService, ModelRepository...) нарочно нямат нито една Spring анотация.
 * Те не знаят, че има уеб слой. Затова всички тестове от лекция 3 минават без промяна.
 */
@Configuration
public class AppConfig {

  @Bean
  public ModelRepository modelRepository() {
    return new ModelRepository();
  }

  @Bean
  public ClientRepository clientRepository() {
    return new ClientRepository();
  }

  @Bean
  public PriceCalculator priceCalculator() {
    return new PriceCalculator();
  }

  @Bean
  public NotificationService notificationService() {
    return new NotificationService();
  }

  @Bean
  public BillingService billingService() {
    return new BillingService();
  }

  @Bean
  public JobService jobService(ModelRepository modelRepository, PriceCalculator priceCalculator,
      NotificationService notificationService, BillingService billingService) {
    return new JobService(modelRepository, priceCalculator, notificationService, billingService);
  }
}
