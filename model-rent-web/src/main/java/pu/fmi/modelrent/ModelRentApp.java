package pu.fmi.modelrent;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Пуска ModelRent като уеб приложение.
 *
 * <p>Как: {@code mvn spring-boot:run} или Run на main в IDE-то. После:
 * <ul>
 *   <li>http://localhost:8080/swagger-ui.html: Swagger UI, „менюто“ на API-то;</li>
 *   <li>http://localhost:8080/api/models: каталогът като JSON, направо в браузъра.</li>
 * </ul>
 *
 * <p>Внимание: приложението ползва истинските (симулирани) банка и имейл сървър. Затова
 * {@code POST /api/jobs/{id}/complete} отнема около 3,5 секунди и понякога плащането е отказано.
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(
    title = "ModelRent ФМИ API",
    version = "3.5",
    description = "Наем на AI модели върху видеокартите на ФМИ. Учебен проект за курса "
        + "„Автоматизирано тестване на уеб приложения с Java“."))
public class ModelRentApp {

  public static void main(String[] args) {
    SpringApplication.run(ModelRentApp.class, args);
  }
}
