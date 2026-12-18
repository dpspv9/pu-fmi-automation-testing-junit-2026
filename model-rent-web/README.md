# ModelRent

Учебен проект за курса „Автоматизирано тестване на уеб приложения с Java“  (ПУ „Паисий Хилендарски“, ФМИ).

## Предистория

Миналата година един университет получава по проект няколко видеокарти. Вместо да стоят неизползвани, студенти правят вътрешна платформа **ModelRent**. На нея университетските отвореноизходни AI модели (малки, средни и един голям) са инсталирани на собствените сървъри на университета.

Хардуерът е ограничен. Всяко копие на модел работи на собствена видеокарта и изпълнява **една задача наведнъж**, например превод на дипломна работа, анализ на данни от лаборатория или генериране на тестове за курсов проект. Докато задачата върви, моделът е **зает**.

Платформата се ползва от студенти (с намаление), докторанти и преподаватели, а срещу заплащане и от фирми партньори. Има месечни квоти, за да не изразходва един човек целия клъстер.

Преди платформата да бъде пусната за целия университет, ръководството иска **автоматизирани тестове**. Кодът е готов. **Вашата задача е да докажете, че работи правилно.**

> **Тази версия (за занятие 4, интеграционни тестове):** проектът от занятие 3 + тънък **уеб слой** (Spring Boot + Swagger). Бизнес логиката е същата и всички досегашни тестове (от класната работа и домашно 2) минават без промяна. Новото е, че ModelRent вече се ползва през HTTP, а ние го тестваме така, както го ползва истински клиент.

## Изисквания

- Java 17 или по-нова (`java -version`)
- Maven 3.9+ (`mvn -v`)
- По желание: [Postman](https://www.postman.com/downloads/) за ръчни заявки

## Пускане на приложението

```
mvn spring-boot:run
```

или Run на `ModelRentApp.main` в IDE-то. После в браузъра:

| Адрес | Какво има там |
|---|---|
| http://localhost:8080/swagger-ui.html | **Swagger UI**: всички endpoint-и, с бутон „Try it out“ |
| http://localhost:8080/v3/api-docs | същото като OpenAPI спецификация (JSON) |
| http://localhost:8080/api/models | каталогът като JSON, направо в браузъра |

### Postman

Готовата колекция е в папка `postman/` до лекцията: `ModelRent.postman_collection.json` (16 заявки с тестове) и
`ModelRent-local.postman_environment.json` (`baseUrl = http://localhost:8080`). В Postman: **Import** → плъзнете двата
файла → изберете environment „ModelRent local“ горе вдясно. От командния ред:

```
npx newman run ModelRent.postman_collection.json -e ModelRent-local.postman_environment.json
```

Папката „2. Сценарий“ стартира задача, затова второ пускане без рестарт на приложението дава 409 „Model is busy“.

⚠️ Приложението ползва „истинските“ банка и имейл сървър. Затова `POST /api/jobs/{id}/complete` отнема около 3,5 секунди, а понякога плащането е отказано (409).

## Пускане на тестовете

| Команда | Какво пуска | Отчети |
|---|---|---|
| `mvn test` | само unit тестовете (`*Test.java`), за секунди | `target/surefire-reports` |
| `mvn verify` | unit + интеграционните (`*IT.java`), вдига цялото приложение | `target/failsafe-reports` |

Разделението идва от два Maven plugin-а: **surefire** пуска `*Test`, а **failsafe** пуска `*IT`.

## Структура

```
src/main/java/pu/fmi/modelrent
├── ModelRentApp      стартира Spring Boot
├── AppConfig         сглобява обектите (@Bean): кой с кой работи
├── model             AiModel, Client, Job
│   └── enums         Role, ModelSize, JobStatus
├── exception         ModelRentException
├── external          BillingService, NotificationService (бавни и непредвидими)
├── repository        ModelRepository, ClientRepository (в паметта)
├── service           PriceCalculator, JobService (бизнес логиката)
└── web               ← НОВО: уеб слоят
    ├── ModelController, ClientController, JobController
    ├── ApiExceptionHandler   изключение → HTTP статус код
    └── dto                   SubmitJobRequest: тялото на POST /api/jobs

src/test/java/pu/fmi/modelrent
├── repository, service   unit тестовете от занятия 2 и 3 (без промяна)
├── homework/hw2          домашно 2 (без промяна)
├── homework/hw3          домашно 3: празни класове за решенията + TicketExampleIT
└── web                   ModelApiIT, JobApiIT, CompleteJobMockitoIT: интеграционни тестове с MockMvcTester
```

Домейнните класове (`service`, `repository`, `model`) нямат нито една Spring анотация. Те не знаят, че има уеб слой.

## REST API

| Метод | Адрес | Какво прави | Успех |
|---|---|---|---|
| GET | `/api/models` | всички копия на модели | 200 |
| GET | `/api/models/{name}` | едно копие | 200 |
| GET | `/api/models/{name}/price?tokens=…&role=…` | колко би струвала задачата (тялото е само числото, напр. `28.00`) | 200 |
| GET | `/api/clients` | всички клиенти | 200 |
| GET | `/api/clients/{name}` | един клиент и изразходваната му квота | 200 |
| POST | `/api/jobs` | подаване на задача (тялото е по-долу) | **201** |
| GET | `/api/jobs` | всички задачи | 200 |
| GET | `/api/jobs/{id}` | една задача | 200 |
| POST | `/api/jobs/{id}/start` | `QUEUED` → `RUNNING` | 200 |
| POST | `/api/jobs/{id}/complete` | `RUNNING` → `COMPLETED` | 200 |
| POST | `/api/jobs/{id}/cancel` | `QUEUED` → `CANCELED` | 200 |

Тяло на `POST /api/jobs`:

```json
{"clientName": "ana", "modelName": "maritsa-small-1", "tokens": 10000}
```

### Клиенти

| Име | Роля |
|---|---|
| `ana` | STUDENT |
| `boris` | PHD |
| `vera` | TEACHER |
| `acme` | PARTNER |

### Грешки

Всяка грешка от бизнес логиката връща JSON `{"status": 404, "error": "Model not found"}`:

| Статус | Кога | Съобщения |
|---|---|---|
| **400** Bad Request | заявката е грешна сама по себе си | `Tokens must be positive`, `Client is required`, `Role is required`, `Model is required` |
| **404** Not Found | търсеното го няма | `Model not found`, `Client not found`, `Job not found` |
| **409** Conflict | заявката е правилна, но състоянието не я позволява | `Role does not allow this model`, `Monthly quota exceeded`, `Job is not queued`, `Model is busy`, `Job is not running`, `Only queued jobs can be canceled`, `Payment declined` |

Липсващ или невалиден параметър (например `role=KING`) също връща 400, но с формата на Spring по подразбиране (`"error": "Bad Request"`). В MockMvc тест тялото на такъв отговор е празно: този JSON го прави сървърът (Tomcat), а MockMvc работи без сървър.

## Интеграционните тестове

```java
@SpringBootTest          // цялото приложение, точно както при mvn spring-boot:run
@AutoConfigureMockMvc    // добавя MockMvcTester
class JobApiIT {

  @Autowired
  MockMvcTester mvc;

  @Test
  void unknownModelIsNotFound() {
    assertThat(mvc.get().uri("/api/models/{name}", "pirin-huge-1"))
        .hasStatus(404)
        .bodyJson().extractingPath("$.error").isEqualTo("Model not found");
  }
}
```

Всичко е истинско: маршрутите, JSON, `ApiExceptionHandler`, `JobService`, каталогът, калкулаторът, банката и имейл сървърът. Няма нито един mock. `MockMvcTester` подава заявката направо на Spring MVC, без сървър и мрежа, а проверките са с AssertJ.

- **`/complete` се тества само с подменена банка:** с истинската (симулирана) банка тестът би бил бавен (1,5 s) и понякога червен без промяна в кода. `CompleteJobMockitoIT` подменя банката и имейла с `@MockitoBean`.
- **`@DirtiesContext`:** задачите и квотите живеят в паметта на приложението. Без тази анотация задачата от единия тест „изтича“ в следващия, дори в друг тестов клас, защото Spring преизползва вече вдигнатото приложение. С нея приложението се изхвърля след всеки тест, но тестовете стават по-бавни.
- **id на задача** не се пише на твърдо, а се чете от отговора: `JsonPath.read(result.getResponse().getContentAsString(), "$.id")`.

## Правила на системата

### Роли

| Роля | Отстъпка | Месечна квота (токени) |
|------|:---:|:---:|
| STUDENT | 50% | 200 000 |
| PHD | 30% | 500 000 |
| TEACHER | 20% | 500 000 |
| PARTNER | 0% | без ограничение |

### Модели в каталога

| Име | Размер | Цена за 1000 токена |
|-----|:---:|:---:|
| maritsa-small-1 | SMALL | 0.10 |
| maritsa-small-2 | SMALL | 0.10 |
| trakia-medium-1 | MEDIUM | 0.40 |
| rodopi-large-1 | LARGE | 1.20 |

### Цена (`PriceCalculator`)
1. Цената е `токени / 1000 × цената на модела`.
2. От нея се приспада отстъпката според ролята.
3. При **над** 1 000 000 токена се приспадат още 10% за обем.
4. Цената се закръгля до 2 знака (HALF_UP).
5. Ако моделът е `null`, ролята е `null` или токените са ≤ 0, се хвърля `ModelRentException`.

### Задачи (`JobService`)

**`submitJob(client, modelName, tokens)`** създава задача със статус `QUEUED`. Грешки:
- „Client is required“: клиентът е `null`;
- „Model not found“: няма модел с това име;
- „Role does not allow this model“: студент иска LARGE модел;
- „Monthly quota exceeded“: използвани + нови токени > квотата.

**`startJob(id)`**: `QUEUED` → `RUNNING`, моделът става зает. Грешки: „Job not found“, „Job is not queued“, „Model is busy“.

**`completeJob(id)`**: `RUNNING` → `COMPLETED`. Моделът се освобождава, а токените се добавят към изразходваните от клиента. Грешка: „Job is not running“.

**`cancelJob(id)`**: `QUEUED` → `CANCELED`. Грешка: „Only queued jobs can be canceled“.

**`findJob(id)`**: връща задачата или `null`.
