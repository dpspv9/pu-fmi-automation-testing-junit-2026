# ***Основи на Unit тестването и въведение в Maven***

## Въведение

В това repository може да откриете материали от курса **„Автоматизирано тестване на уеб приложения с Java“**. 
Документът представлява практическо ръководство, чиято цел е да въведе основните концепции на Unit тестването
и тяхното приложение в реални Java проекти. Материалите комбинират теория, примери с код и добри практики
за създаване на надеждни и лесни за поддръжка автоматизирани тестове.

В съдържанието са разгледани ключови понятия като System Under Test (SUT), структурата на Unit тестовете
и разликите между Unit и Integration тестове, както и кога е подходящо използването на всеки от тези подходи.
Представено е въведение в Maven, включващо структура на проекта, управление на зависимости и основни елементи
на **`pom.xml`**.

Във втората част са разгледани библиотеката **AssertJ** за четими проверки и **Mockito** за тестване на един клас
в изолация от зависимостите му чрез test doubles (mock и spy обекти).

### Съдържание:

- [System Under Test (SUT)](#-какво-е-system-under-test-sut-)
- [Структура на Unit тест](#-структура-на-unit-тест)
- [Unit vs Integration тестове](#-unit-vs-integration)
- [Структура на Maven проект](#-структурата-на-eдин-maven-проект)
- [Maven конфигурация и структура на `pom.xml`](#-maven-конфигурация)
- [JUnit 5](#-junit-5)
  - **[Анотации](#junit-5-annotations)**
  	- **[1. `@Test`](#junit-5-test)**
  	- **[2. `@DisplayName`](#junit-5-display-name)**
  	- **[3. `@TestInstance`](#junit-5-test-instance)**
  	- **[4. `@BeforeAll`](#junit-5-before-all)**
  	- **[5. `@BeforeEach`](#junit-5-before-each)**
  	- **[6. `@AfterEach`](#junit-5-after-each)**
  	- **[7. `@AfterAll`](#junit-5-after-all)**
  	- **[8. `@ParameterizedTest`](#junit-5-param-test)**
     - **[9. `@Nested`](#junit-5-nested)**
- [AssertJ](#assertj)
  - **[1. Защо AssertJ](#assertj-why)**
  - **[2. Добавяне в `pom.xml`](#assertj-maven)**
  - **[3. Структура на една проверка](#assertj-structure)**
  - **[4. Числа и `BigDecimal`](#assertj-numbers)**
  - **[5. Колекции](#assertj-collections)**
  - **[6. Изключения](#assertj-exceptions)**
  - **[7. Често срещани грешки](#assertj-pitfalls)**
- [Test Doubles](#test-doubles)
- [Mockito](#mockito)
  - **[1. Добавяне в `pom.xml`](#mockito-maven)**
  - **[2. Създаване на mock обекти](#mockito-mock)**
  - **[3. Задаване на поведение (stub-ване)](#mockito-stubbing)**
  - **[4. Проверка на извиквания с `verify`](#mockito-verify)**
  - **[5. Argument matchers](#mockito-matchers)**
  - **[6. `@InjectMocks`](#mockito-inject-mocks)**
  - **[7. Spy обекти](#mockito-spy)**
  - **[8. Често срещани грешки](#mockito-pitfalls)**
- [Изпълнение на JUnit тест](#-изпълнение-на-junit-тест)

---

## 1. Какво е System Under Test (SUT) ? 

**System Under Test** е обектът, класът или компонентът, който е директен фокус на даден тест, 
с други думи – това е отговорът на въпроса „какво точно тестваме“. Всеки тест трябва да има ясно дефиниран SUT, 
тъй като това улеснява разбирането на целта на теста и позволява по-лесно категоризиране на тестовете
според тяхното ниво – тестове на метод, клас, компонент или цяла система.

 - Накратко трябва да си отговорим на въпроса **„Какво точно тестваме“**?

>Например, ако имаме тестов клас `UserTest.java`, неговият System Under Test ще
>бъде класът `User.java`, тъй като именно неговото поведение се проверява в тестовете. 


## 2. Структура на Unit тест 
Най-често използваната и препоръчителна структура за писане на Unit тестове е т.нар. 
**3A (Arrange–Act–Assert)**. Тя разделя теста на ясно разграничени стъпки, което 
прави кода по-четим, по-разбираем и по-лесен за поддръжка.

### **The 3A структура**

#### 1. **`Arrange`**: 
Подготвяне на всички необходими тестови данни, обекти и зависимости, които ще бъдат използвани в теста.
#### 2. **`Act`**: 
Извършване на действието/процеса, който ще се тества.
#### 3. **`Assert`**:
Проверка дали полученият резултат отговаря на очакванията и дали поведението на System Under Test е коректно.

```java
@Test
void shouldAddTwoNumbers() {
  // Arrange
  Calculator calculator = new Calculator();
  int a = 5;
  int b = 3;

  // Act
  int result = calculator.add(a, b);

  // Assert
  assertEquals(8, result);
}
```

## 3. Unit vs Integration

| Unit     | Integration       |
|--------------------|----------------|
| Тест за един клас в изолация | Тестване на взаимодействието между много класове |
| Проверка на алгоритми, помощни функции или методи на класове | Уверяване, че комуникацията между услуги, API-та или слоеве е правилна  |
| Използва mock обекти, stub-ове или фалшиви данни | Може да използва реални или частично симулирани данни и процеси |
| Бързи          | Бавни          |

## 4. Maven проект

Maven е инструмент за управление на проекти и изграждане на софтуер, който се използва най-често за Java проекти.
Използва декларативен стил на описание на проектите в файл наречен pom.xml (от Project Object Model)

### 4.1. Основни функции на Maven:

### Артефакти
Артефакт е изходен файл, създаден в процеса на изграждане (build) на софтуерен проект. Това обикновено е:
- .jar (Java Archive) файл
- .war (Web Application Archive) файл

В Maven, всеки проект се описва чрез уникална комбинация от 3 ключови параметъра,
които заедно дефинират "артефакта" – т.е. какво ще бъде създадено и как ще бъде разпознавано от други проекти и инструменти::
#### 1. `groupId` – Идентификатор на организацията или проекта

- Уникално име, което често следва домейн-обратно-назоваване (например: `org.springframework.boot`, `com.google.guava`, `bg.uni.fmi`)
- Представлява организацията, екипа или автора на проекта
- Помага за разграничаване на вашия проект от други

🔹 **Аналогия**: Името на фирмата или организацията

#### 2. `artifactId` – Име на артефакта (модула, библиотеката или проекта)

- Името на самия артефакт (например: `spring-boot-starter-web`, `guava`, `hangman`)
- Това е името на `.jar`, `.war` или друг файл, който Maven ще генерира
- Уникално в рамките на даден `groupId`

🔹 **Аналогия**: Името на конкретния продукт или проект

#### 3. `version` – Версия на артефакта

- Определя коя версия на артефакта използваме или създаваме (например: `1.0.0`, `3.2.5`, `1.0.0-SNAPSHOT`)
- Версиите помагат за проследяване на промените и поддръжка на различни зависимости

🔸 `-SNAPSHOT` означава, че това е текуща версия в разработка
🔹 **Аналогия**: Версия на продукта – "v1.0", "beta", "final"

---- 

### 4.2. Управление на зависимостите

Повечето проекти използват външни библиотеки, било то за нуждите на компилацията, тестването или по време на изпълнението (run-time).
Тези библиотеки се наричат в Maven зависимости (dependencies). Те се описват в pom.xml-a и изглеждат така.
Maven автоматично изтегля и управлява външни библиотеки и зависимости
(като Spring, JUnit, H2, Hibernate и т.н.), които са необходими за проекта,
от централното Maven хранилище или от други източници.

### 4.3. Как работи Maven:

#### `* Project File (pom.xml)`
Това е основният конфигурационен файл на Maven, който съдържа всички настройки на проекта, включително зависимости, плъгини.

#### `* Хранилища`
Maven изтегля зависимостите от хранилища (repositories), които могат да бъдат локални, централизирани или външни. The Maven Central Repository съдържа хиляди библиотеки и артефакти, които можете да използвате в проектите си.

#### `* Цели и фази`
Maven има набор от "цели" (goals), които определят какви задачи да изпълни по време на build. Тези цели са свързани в "фази" (phases), които изпълняват поредица от стъпки (като компилиране, тестове, packaging и т.н.).

---

### 4.4. Защо да използваме Maven?
- **Управление на зависимости**: Спестява време, като автоматично управлява библиотеките, от които се нуждае проектът.
- **Build Automation**: Улеснява изграждането, тестването и разгръщането на софтуера.
- **Мащабируемост**: Лесно е да се добавят нови зависимости и конфигурации за по-големи проекти.

Maven е изключително популярен в Java екосистемата и е основен инструмент в разработката на Java приложения,
особено за големи проекти или такива, които изискват сложна конфигурация и управление на зависимости.

### 4.5 Структурата на един Maven проект

#### 1. **`pom.xml`**
   - Основният конфигурационен файл за Maven. Съдържа метаинформация за проекта (име, версия и т.н.), зависимости, плъгини и настройки за изграждане.

#### 2. **`src/main/java`**
   - Директорията, която съдържа Java сорс кода на приложението.

#### 3. **`src/main/resources`**
   - Съдържа ресурси като конфигурационни файлове и други
   - Тези ресурси се копират в изходната директория (`target/classes`) по време на изграждането.
  
#### 4. **`src/test/java`**
   - Директория за класове, които съдържат тестовете за приложението (JUnit тестове).
   - Например `UserTest.java` може да съдържа тестове за класa `User.java`.

#### 5. **`src/test/resources`**
   - Съдържа ресурси, необходими при тестването, като тестови данни или конфигурационни файлове за тестове.

#### 6. **`target/`**
   - Създава се автоматично от Maven по време на т.нар build процес.
   - Съдържа компилирани `.class` файлове.
   - Например, `target/classes/` съдържа компилирани класове от `src/main/java`.

## * Maven Конфигурация

Конфигурационният файл `pom.xml` с коментари, обясняващи структурата му:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- Root елемент, който определя този файл като Maven POM -->
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <!-- Версия на модела на POM -->
    <modelVersion>4.0.0</modelVersion>

    <!-- Group ID: Уникален идентификатор за проекта -->
    <groupId>pu.fmi</groupId>

    <!-- Artifact ID: Името на артефакта/проекта (например името на JAR файла) -->
    <artifactId>model-rent</artifactId>

    <!-- Version: Версия на артефакта/проекта. SNAPSHOT означава, че версията е в процес на разработка -->
    <version>1.0-SNAPSHOT</version>

    <!-- Name: Име на проекта (По избор) -->
    <name>ModelRent FMI</name>

    <properties>
        <!-- Версия на Java, с която се компилира и на която ще работи кодът (заменя source и target) -->
        <maven.compiler.release>17</maven.compiler.release>
        <!-- Кодиране на файловете, за да се четат правилно български букви -->
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <!-- Собствено свойство: версията на JUnit на едно място. Ползва се по-долу като ${junit.version} -->
        <junit.version>5.14.3</junit.version>
    </properties>

    <!-- Dependency Management: определя версиите на зависимостите, без да ги добавя към проекта -->
    <dependencyManagement>
        <dependencies>
            <!-- JUnit BOM (Bill of Materials): списък с подбрани съвместими версии на всички JUnit модули.
                 Така не пишем версия на всяка JUnit зависимост поотделно. -->
            <dependency>
                <groupId>org.junit</groupId>
                <artifactId>junit-bom</artifactId>
                <version>${junit.version}</version>
                <!-- type pom + scope import: внасяме списъка с версии от BOM-а -->
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <!-- Списък на зависимостите/библиотеките, които проектът изисква -->
    <dependencies>

        <!-- JUnit 5: пълният пакет за писане на unit тестове.
             junit-jupiter = API (@Test, @BeforeEach...) + engine (пуска тестовете)
             + params (@ParameterizedTest). Версията идва от BOM-а по-горе. -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <!-- scope test: библиотеката е нужна само за тестовете и не влиза в готовото приложение -->
            <scope>test</scope>
        </dependency>

    </dependencies>

    <!-- Build: настройки за изграждането на проекта -->
    <build>
        <plugins>
            <!-- Compiler plugin: компилира кода на проекта (src/main/java и src/test/java) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <!-- Surefire plugin: намира и пуска тестовете при mvn test.
                 Отчетите се записват в target/surefire-reports. -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.4</version>
            </plugin>
        </plugins>
    </build>
</project>
```

## 5. JUnit

JUnit 6 е най-новата версия на библиотека за писане и изпълнение на тестове за Java проекти.
Тя позволява писане на unit тестове с анотации като `@Test`, `@BeforeEach`, `@AfterEach` и
`@ParameterizedTest`. JUnit 5 се състои от няколко модула, като основният за писане на
тестове е `junit-jupiter-api`. Тази библиотека е основна за тестване и се използва само
в тестовата фаза (`scope=test`).

<a id="junit-5-annotations"></a>
### Основни Анотации

<a id="junit-5-test"></a>
#### 1. `@Test`
Анотацията `@Test` се използва за означаване на методите, които са тестови случаи. Тестовите методи трябва да бъдат публични, да връщат `void` и да не приемат аргументи.

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import account.User;

public class UserTest {

	@Test
	void testCreateUser() {
		User user = new User("Ivan", "Petrov", "ivan.petrov@email.com");
		assertEquals("Ivan", user.getFirstName());
		assertEquals("Petrov", user.getLastName());
	}
}
```
<a id="junit-5-display-name"></a>
#### 2. `@DisplayName` 
Анотацията @DisplayName позволява да зададете по-разбираемо име на тестовия метод, което да бъде показано в резултатите от тестовете.

<a id="junit-5-test-instance"></a>
#### 3. `@TestInstance` и жизнения цикъл на тест класа

##### Сравнение между стойностите, които може да приема анотацията @TestInstance

| **Характеристика**                   | **`Lifecycle.PER_METHOD` (по подразбиране)**                             | **`Lifecycle.PER_CLASS`**                                        |
|--------------------------------------|---------------------------------------------------------------|-------------------------------------------------------|
| **Създаване на инстанции**           | Създаване на нова инстанция на тестовия клас за всеки тест метод        | Създаване на една инстанция за всички тест методи              |
| **Изолация между тестовете**         | Пълна изолация – всяка инстанция е независима                 | Полетата и състоянието се споделят между тестовете   |
| **`@BeforeAll` и `@AfterAll`**       | Трябва да бъдат `static`         | Могат да бъдат нестатични |
| **Подходящо за**                     | Тестове, които трябва да бъдат изолирани и независими един от друг.      | Тестове, в които искате да има споделяне на състояние между различните тестове |
| **Използване на `@TestInstance`**    | Не е необходимо (по подразбиране)                     |Изрично добавяне на  `@TestInstance(Lifecycle.PER_CLASS)`. |

<a id="junit-5-before-all"></a>
#### 4. `@BeforeAll`:
* изпълнява се преди всички тестове в класа 
* инициализация на глобални ресурси, които са споделени между тестовете

<a id="junit-5-before-each"></a>
#### 5. `@BeforeEach`:
* изпълнява се преди всеки тест

<a id="junit-5-after-each"></a>
#### 6. `@AfterEach`: 
* изпълнява се след всеки тест
* използва се за освобождаване на ресурси

<a id="junit-5-after-all"></a>
#### 7. `@AfterAll`:
* изпълнява след всички тестове в класа

<a id="junit-5-param-test"></a>
#### 8. `@ParameterizedTest`:
Тази анотацията се използва за изпълнение на тест методи с различни входни данни. 
Това позволява един и същ тест да бъде изпълнен многократно с различни стойности, като по този начин може да се провери
поведението на SUT-a при различни сценаии

Начини за предаване на параметри на теста:

##### 8.1 `@ValueSource`:
- тестът ще бъде изпълнен (3 пъти) за всяка стойност
- подаване на масив от различен тип (string, int, double)

```java
@ParameterizedTest
@ValueSource(strings = { "0.95", "1.22", "5.51" })
void testAddExchangeRateFromParams(String exchangeRate) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(exchangeRate)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```

##### 8.2 `@MethodSource`:
- подаване на данните от static метод, като връща Stream, колекция или масив
- тест метода трябва да приеме същите параметри като типовете, каквито метод-източника връща

```java
@ParameterizedTest
@MethodSource("getParam")
void testAddExchangeRateFromMethod(String param) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(param)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(param), actualExchangeRate);
}

static Stream<String> getParam(){
	return Stream.of("0.95", "1.22", "5.51");
}
```

##### 8.3 `@CsvSource`:
Анотацията позволява да подавате тестови данни директно в анотацията в CSV (Comma-Separated Values) формат. 
Използва се за тестове с множество аргументи или различни сценарии.

```java
@ParameterizedTest
@CsvSource({
    "TEST_FROM,        	TEST_TO,	   1.1",
    "CURRENCY_CODE_1,   CURRENCY_CODE_2,   0.2",
    "TEST_TO,         	TEST_FROM, 	   0.9",
    "CURRENCY_CODE_2,   CURRENCY_CODE_1,   2.2",
})
void testAddExchangeRateFromParams(String currencyCodeFrom, String currencyCodeTo, String exchangeRate) {
	storage.addExchangeRate(
			currencyCodeFrom, 
			currencyCodeTo, 
			new BigDecimal(exchangeRate)
	);
	
	BigDecimal actualExchangeRate = storage.getExchangeRate(currencyCodeFrom, currencyCodeTo);
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```
<a id="junit-5-nested"></a>
#### 9. `@Nested`
Създаване на вложени тестови класове, организирайки тестовете в йерархия

```java
public class CurrencyFactoryTest {
	
	@Nested
	class CurrencyEUROTest {
	
		@Test 
		void testCreateValidEuro() {
			Currency usd = CurrencyFactory.createEUR();
			assertEquals(usd.getSymbol(), "€");
			assertEquals(usd.getCode(), "EUR");
		}
		
	}
}
```

<a id="assertj"></a>
## 6. AssertJ

AssertJ е библиотека за писане на проверки (assertions), които се четат като изречение на английски.
Тя не замества JUnit: JUnit продължава да намира и пуска тестовете, а AssertJ се използва само в частта **Assert**.

Документация: https://docs.assertj.dev/assertj-core/3.27/

<a id="assertj-why"></a>
### 6.1 Защо AssertJ

Една и съща проверка, написана с JUnit и с AssertJ:

```java
// JUnit
assertEquals(0, new BigDecimal("2.50").compareTo(price));

// AssertJ
assertThat(price).isEqualByComparingTo("2.50");
```

Когато проверката не мине, съобщенията са много различни:

| JUnit | AssertJ |
|-------|---------|
| `expected: <0> but was: <1>` | `expected: 2.50 but was: 2.00 (using compareTo)` |

От съобщението на AssertJ веднага се вижда какво сме очаквали и какво сме получили, без да отваряме кода на теста.

<a id="assertj-maven"></a>
### 6.2 Добавяне в `pom.xml`

```xml
<properties>
    <assertj.version>3.27.7</assertj.version>
</properties>

<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <version>${assertj.version}</version>
    <!-- нужна е само за тестовете -->
    <scope>test</scope>
</dependency>
```

Всички методи идват от един клас:

```java
import static org.assertj.core.api.Assertions.*;
```

<a id="assertj-structure"></a>
### 6.3 Структура на една проверка

```java
assertThat(действителна_стойност).проверка(очаквана_стойност);
```

- В `assertThat(...)` винаги стои **действителната** стойност, тази, която е върнал SUT-ът.
- Очакваната стойност се подава на самата проверка.
- Всяка проверка връща същия обект, затова проверките могат да се свързват във **верига**.
- `assertThat` има много overload-и: според типа на аргумента IntelliJ предлага само смислените проверки
  (`assertThat(x).` + `Ctrl + Space`).

```java
@Test
void testFindByNameReturnsTheModel() {
    // Arrange
    ModelRepository modelRepository = new ModelRepository();

    // Act
    AiModel model = modelRepository.findByName("maritsa-small-1");

    // Assert
    assertThat(model).isNotNull();
    assertThat(model.getName())
            .startsWith("maritsa")
            .contains("small")
            .endsWith("-1");
    assertThat(model.getSize()).isEqualTo(ModelSize.SMALL);
    assertThat(model.isBusy()).isFalse();
}
```

Най-използваните проверки според типа:

| Тип | Проверки |
|-----|----------|
| Обекти | `isEqualTo`, `isNotEqualTo`, `isNull`, `isNotNull`, `isSameAs`, `isInstanceOf` |
| Числа | `isPositive`, `isNegative`, `isZero`, `isGreaterThan`, `isLessThan`, `isBetween` |
| Текст | `startsWith`, `endsWith`, `contains`, `containsIgnoringCase`, `isBlank`, `isNotBlank` |
| Boolean | `isTrue`, `isFalse` |
| Колекции | `hasSize`, `isEmpty`, `contains`, `containsExactly`, `extracting`, `filteredOn` |

<a id="assertj-numbers"></a>
### 6.4 Числа и `BigDecimal`

```java
@Test
void testPriceForStudent() {
    // Arrange
    PriceCalculator priceCalculator = new PriceCalculator();
    AiModel medium = new AiModel("trakia-medium-1", ModelSize.MEDIUM, new BigDecimal("0.40"));

    // Act
    BigDecimal price = priceCalculator.calculate(medium, 10_000, Role.STUDENT);

    // Assert
    assertThat(price)
            .isEqualByComparingTo("2.00")
            .isPositive()
            .isGreaterThan(new BigDecimal("1.99"))
            .isBetween(new BigDecimal("1.99"), new BigDecimal("2.01"));
}
```

⚠️ **За пари използвайте `isEqualByComparingTo`, а не `isEqualTo`.**

`BigDecimal.equals` сравнява и **броя на знаците след запетаята** (scale), затова `2.00`, `2.0` и `2` не са равни:

```java
assertThat(price).isEqualTo("2.00");    // минава
assertThat(price).isEqualTo("2.0");     // НЕ минава: друг scale

assertThat(price).isEqualByComparingTo("2.0");  // минава: сравнява само стойността
assertThat(price).isEqualByComparingTo("2");    // минава
```

<a id="assertj-collections"></a>
### 6.5 Колекции

Подавайте на AssertJ **целия списък**, а не `list.size()`. Така при провал съобщението показва и съдържанието му.

```java
@Test
void testFindAllReturnsAllModels() {
    List<AiModel> models = modelRepository.findAll();

    assertThat(models)
            .hasSize(4)
            .extracting(AiModel::getName)
            .containsExactly(
                    "maritsa-small-1",
                    "maritsa-small-2",
                    "trakia-medium-1",
                    "rodopi-large-1"
            );
}
```

- **`extracting`** превръща списъка от обекти в списък от стойности на едно поле.
  С няколко функции и `tuple(...)` може да се проверяват няколко полета наведнъж:

```java
assertThat(models)
        .extracting(AiModel::getName, AiModel::getSize)
        .contains(
                tuple("trakia-medium-1", ModelSize.MEDIUM),
                tuple("rodopi-large-1", ModelSize.LARGE)
        );
```

- **`filteredOn`** оставя само елементите, които отговарят на условие:

```java
assertThat(models)
        .filteredOn(model -> model.getSize() == ModelSize.SMALL)
        .extracting(AiModel::getName)
        .containsExactlyInAnyOrder("maritsa-small-2", "maritsa-small-1");
```

- **`allMatch` / `noneMatch`** проверяват условие за всички елементи:

```java
assertThat(models).noneMatch(AiModel::isBusy);
```

Разлика между `contains` проверките:

| Проверка | Може ли да има и други елементи? | Има ли значение редът? |
|----------|:---:|:---:|
| `contains` | да | не |
| `containsOnly` | не | не |
| `containsExactly` | не | да |
| `containsExactlyInAnyOrder` | не | не |

<a id="assertj-exceptions"></a>
### 6.6 Изключения

С AssertJ проверяваме **типа и съобщението** на изключението в една верига:

```java
@Test
void testWhenModelIsNullExceptionIsThrown() {
    assertThatThrownBy(() -> priceCalculator.calculate(null, 10_000, Role.PHD))
            .isExactlyInstanceOf(ModelRentException.class)
            .hasMessage("Model is required");
}
```

- `isInstanceOf` минава и за наследниците на класа (например `ModelRentException` е и `RuntimeException`).
- `isExactlyInstanceOf` минава само за точно този клас.

Други варианти за изключения:

```java
// Тип на изключението първо, после действието
assertThatExceptionOfType(ModelRentException.class)
        .isThrownBy(() -> priceCalculator.calculate(aiModel, 10_000, null))
        .withMessage("Role is required");

// Проверка, че НЕ се хвърля изключение
assertThatNoException()
        .isThrownBy(() -> priceCalculator.calculate(aiModel, 10_000, Role.PHD));
```

<a id="assertj-pitfalls"></a>
### 6.7 Често срещани грешки

| Грешка | Какво се случва |
|--------|-----------------|
| `assertThat(x);` без проверка след него | Нищо не се проверява, тестът винаги е зелен |
| `isEqualTo` за `BigDecimal` | Пада заради различен scale (`2.0` ≠ `2.00`) |
| `as("описание")` **след** проверката | Описанието не се показва; `as(...)` трябва да е преди проверката |
| `assertThat` импортиран от Hamcrest или JUnit | Друга библиотека, други методи: импортът трябва да е `org.assertj.core.api.Assertions` |

---

<a id="test-doubles"></a>
## 7. Test Doubles

Unit тестът проверява **един клас в изолация**. Ако `JobService` използва истинските `ModelRepository` и
`PriceCalculator`, грешка в калкулатора ще счупи и тестовете на `JobService`, макар в него да няма грешка.

Затова заменяме зависимостите на SUT-а с **test doubles**: обекти, които се представят за истинските
(като каскадьор, stunt double, в киното).

### 7.1 Кога ни трябват

- **Бавна зависимост**: база данни, мрежа, файлова система
- **Странични ефекти**: изпращане на имейл, плащане с карта
- **Недетерминиран резултат**: текущо време, случайни числа
- **Трудно постижимо състояние**: „картата е отказана“, „сървърът не отговаря“
- **Искаме да проверим разговора**: изпратен ли е имейл и колко пъти?

### 7.2 Видове (Gerard Meszaros, *xUnit Test Patterns*)

| Вид | Какво прави |
|-----|-------------|
| **Dummy** | Подава се само за да има стойност на параметъра, не се използва |
| **Stub** | Връща предварително зададени отговори |
| **Spy** | Истински обект, който освен това записва как е бил извикан |
| **Mock** | Проверява дали са направени очакваните извиквания |
| **Fake** | Работеща, но опростена реализация (например база данни в паметта) |

> **Stub дава отговори. Mock проверява разговора.**

---

<a id="mockito"></a>
## 8. Mockito

Mockito е библиотека за създаване на test doubles в Java. С нея пишем тестове по схемата:

```
mock  →  when(...).thenReturn(...)  →  act  →  assertThat(...) / verify(...)
```

Документация: https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html

<a id="mockito-maven"></a>
### 8.1 Добавяне в `pom.xml`

```xml
<properties>
    <mockito.version>5.25.0</mockito.version>
</properties>

<!-- Основната библиотека: mock, when, verify, spy -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>

<!-- Интеграция с JUnit 5: @ExtendWith(MockitoExtension.class) -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>
```

Двата артефакта трябва да са с **една и съща версия**, затова ползват общото свойство `${mockito.version}`.

```java
import static org.mockito.Mockito.*;
```

<a id="mockito-mock"></a>
### 8.2 Създаване на mock обекти

**Вариант 1: с метода `mock(...)`**

```java
@BeforeEach
void setUp() {
    modelRepository = mock(ModelRepository.class);
    priceCalculator = mock(PriceCalculator.class);
    jobService = new JobService(modelRepository, priceCalculator);
}
```

**Вариант 2: с анотации**

```java
@ExtendWith(MockitoExtension.class)
public class JobServiceMockTest {

    @Mock private ModelRepository modelRepository;
    @Mock private PriceCalculator priceCalculator;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(modelRepository, priceCalculator);
    }
}
```

`@ExtendWith(MockitoExtension.class)` казва на JUnit да извика Mockito преди всеки тест.
Mockito намира полетата с `@Mock` и ги попълва. **Без `@ExtendWith` полетата остават `null`.**

Mock обектът е „празна черупка“: методите, на които не сме задали поведение, връщат стойност по подразбиране:

| Тип на резултата | Стойност по подразбиране |
|------------------|--------------------------|
| обект | `null` |
| число | `0` |
| `boolean` | `false` |
| колекция | празна колекция |

<a id="mockito-stubbing"></a>
### 8.3 Задаване на поведение (stub-ване)

```java
@Test
void testSubmitJobWithMocks() {
    // Arrange
    Client client = new Client("Ivan", Role.STUDENT);

    when(modelRepository.findByName("maritsa-small-1"))
            .thenReturn(small);
    when(priceCalculator.calculate(small, 10_000, Role.STUDENT))
            .thenReturn(new BigDecimal("9.99"));

    // Act
    Job job = jobService.submitJob(client, "maritsa-small-1", 10_000);

    // Assert
    assertThat(job.getPrice()).isEqualByComparingTo("9.99");
    verify(priceCalculator).calculate(small, 10_000, Role.STUDENT);
}
```

> Защо цената е 9.99, а не истинската 0.50? За да е ясно, че тя идва от mock-а, а не от истинския калкулатор.

| Метод | Пример | Кога |
|-------|--------|------|
| `thenReturn(x)` | `when(repo.findByName("maritsa-small-1")).thenReturn(small);` | фиксиран отговор |
| `thenReturn(a, b)` | `when(repo.findFreeBySize(SMALL)).thenReturn(small, (AiModel) null);` | различен отговор при всяко извикване |
| `thenThrow(e)` | `when(calc.calculate(any(), anyLong(), any())).thenThrow(new ModelRentException("Tokens must be positive"));` | симулираме грешка |
| `doReturn(x).when(m)` | `doReturn(null).when(repo).findByName("rodopi-large-1");` | при spy обекти |
| `doThrow(e).when(m)` | `doThrow(new IllegalStateException()).when(spyClient).addUsedTokens(anyLong());` | при `void` методи |

Пример със симулирана грешка:

```java
@Test
void testThatCalculatorThrowsExceptionAndProcessIsStopped() {
    Client client = new Client("Ivan", Role.STUDENT);
    when(modelRepository.findByName(small.getName())).thenReturn(small);
    when(priceCalculator.calculate(any(), anyLong(), any()))
            .thenThrow(new ModelRentException("Tokens must be positive"));

    assertThatThrownBy(() -> jobService.submitJob(client, small.getName(), 0L))
            .isExactlyInstanceOf(ModelRentException.class)
            .hasMessage("Tokens must be positive");
}
```

**Strict stubs:** с `MockitoExtension`, ако зададем `when(...)`, който тестът изобщо не използва, тестът
пада с `UnnecessaryStubbingException`. Това е полезно: значи тестът не минава по пътя, който мислим.

<a id="mockito-verify"></a>
### 8.4 Проверка на извиквания с `verify`

`assertThat` проверява **резултата**. `verify` проверява **разговора**: дали SUT-ът е извикал даден метод на
зависимостта, колко пъти и с какви аргументи.

```java
@Test
void testThatMonthlyQuotaIsExceeded() {
    Client client = new Client("Ivan", Role.STUDENT);
    client.addUsedTokens(150_000);
    when(modelRepository.findByName(small.getName())).thenReturn(small);

    assertThatThrownBy(() -> jobService.submitJob(client, small.getName(), 50_001))
            .hasMessage("Monthly quota exceeded");

    verify(modelRepository).findByName("maritsa-small-1");
    // при надвишена квота цената изобщо не трябва да се смята
    verifyNoInteractions(priceCalculator);
}
```

| Метод | Пример | Какво проверява |
|-------|--------|-----------------|
| `verify(m)` | `verify(calc).calculate(small, 10_000L, STUDENT);` | извикан точно веднъж с тези аргументи |
| `times(n)` | `verify(repo, times(1)).findByName("maritsa-small-1");` | извикан точно n пъти |
| `never()` | `verify(calc, never()).calculate(any(), anyLong(), any());` | нито веднъж |
| `atLeastOnce()` / `atMost(n)` | `verify(repo, atLeastOnce()).findByName(anyString());` | поне веднъж / най-много n пъти |
| `verifyNoInteractions` | `verifyNoInteractions(calc);` | нито един метод на mock-а не е извикан |
| `verifyNoMoreInteractions` | `verifyNoMoreInteractions(repo, calc);` | няма извиквания освен вече проверените |
| `inOrder` | виж по-долу | редът на извикванията |

```java
InOrder order = inOrder(modelRepository, priceCalculator);
order.verify(modelRepository).findByName("maritsa-small-1");
order.verify(priceCalculator).calculate(any(), anyLong(), any());
```

> `verify(m)` е същото като `verify(m, times(1))`.
> Не проверявайте всяко извикване: само тези, които са част от изискването. Иначе тестът се чупи при всяка промяна.

<a id="mockito-matchers"></a>
### 8.5 Argument matchers

Когато точната стойност на аргумента няма значение, използваме matcher-и:

| Matcher | Пример | Съвпада с |
|---------|--------|-----------|
| `any()` | `verify(calc).calculate(any(), anyLong(), any());` | всичко, включително `null` |
| `any(Class)` | `verify(calc).calculate(any(AiModel.class), anyLong(), any(Role.class));` | всичко от типа, без `null` |
| `anyLong()`, `anyInt()`, `anyString()` | `verify(repo).findByName(anyString());` | всяка стойност от примитивния тип / String |
| `eq(x)` | `verify(calc).calculate(eq(small), anyLong(), eq(Role.STUDENT));` | точно тази стойност |
| `argThat(...)` | `verify(calc).calculate(argThat(m -> m.getSize() == SMALL), anyLong(), any());` | собствено условие |

⚠️ **Правило: или всички аргументи са matcher-и, или нито един.**

```java
verify(priceCalculator).calculate(any(), 10_000L, Role.STUDENT);          // ✗ InvalidUseOfMatchersException
verify(priceCalculator).calculate(any(), eq(10_000L), eq(Role.STUDENT));  // ✓
```

⚠️ За примитивен параметър (`long tokens`) използвайте `anyLong()`, а не `any()`.
`any()` връща `null`, който не може да стане `long`, и тестът пада с `NullPointerException`.

<a id="mockito-inject-mocks"></a>
### 8.6 `@InjectMocks`

`@InjectMocks` създава SUT-а и сам подава mock обектите в конструктора му:

```java
@ExtendWith(MockitoExtension.class)
class JobServiceMockitoExtensionTest {

    @Mock ModelRepository modelRepository;
    @Mock PriceCalculator priceCalculator;

    @InjectMocks JobService jobService;   // = new JobService(modelRepository, priceCalculator, ...)

    @Test
    void testSubmitJob() {
        when(modelRepository.findByName("trakia-medium-1")).thenReturn(medium);
        ...
    }
}
```

Какво се случва преди всеки тест:

1. JUnit създава нов обект на тестовия клас.
2. JUnit вика `MockitoExtension`.
3. Mockito създава обектите за полетата с `@Mock`.
4. Mockito създава SUT-а от полето с `@InjectMocks` и му подава mock-овете.
5. JUnit вика тестовия метод.

<a id="mockito-spy"></a>
### 8.7 Spy обекти

Spy е **истински обект**, чиито извиквания Mockito записва. Методите работят наистина, но можем да
използваме `verify` и да подменим отделни методи.

| | Mock | Spy |
|---|------|-----|
| Създаване | `mock(PriceCalculator.class)` / `@Mock` | `spy(new ModelRepository())` / `@Spy` |
| Методи без зададено поведение | връщат `null`, `0`, `false` | изпълняват истинския код |
| `verify` | работи | работи |
| Подмяна на метод | `when(mock.m()).thenReturn(x)` | `doReturn(x).when(spy).m()` |

```java
@ExtendWith(MockitoExtension.class)
public class JobServiceSpyTest {

    @Spy private ModelRepository modelRepository;
    @Spy private PriceCalculator priceCalculator;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(modelRepository, priceCalculator);
    }

    @Test
    void testThatSpyCallsTheRealMethods() {
        Client client = new Client("Ivan", Role.STUDENT);

        Job job = jobService.submitJob(client, "trakia-medium-1", 10_000);

        // истинският калкулатор е сметнал цената: 10 000 / 1000 * 0.40 * 50%
        assertThat(job.getPrice()).isEqualByComparingTo("2.00");
        verify(modelRepository).findByName("trakia-medium-1");
        verify(priceCalculator).calculate(any(), eq(10_000L), any());
    }

    @Test
    void testThatLargeModelIsRemovedFromTheCatalog() {
        Client client = new Client("Ivan", Role.PARTNER);
        // подменяме само един метод, само за това име
        doReturn(null).when(modelRepository).findByName("rodopi-large-1");

        assertThatThrownBy(() -> jobService.submitJob(client, "rodopi-large-1", 10_000))
                .hasMessage("Model not found");

        // за всички други имена каталогът работи истински
        Job job = jobService.submitJob(client, "maritsa-small-1", 10_000);
        assertThat(job.getModel().getName()).isEqualTo("maritsa-small-1");
    }
}
```

⚠️ **При spy използвайте `doReturn(...).when(spy).метод()`, а не `when(spy.метод())`.**

В `when(spy.метод())` Java първо изпълнява `spy.метод()`, а при spy това е **истинският** метод:

```java
List<String> list = spy(new ArrayList<>());

when(list.get(0)).thenReturn("a");      // ✗ IndexOutOfBoundsException: истинският get(0) на празен списък
doReturn("a").when(list).get(0);        // ✓ истинският метод не се вика
```

<a id="mockito-pitfalls"></a>
### 8.8 Често срещани грешки

| Грешка | Какво се случва |
|--------|-----------------|
| `any()` за параметър от тип `long` | `NullPointerException` |
| Matcher-и само за част от аргументите | `InvalidUseOfMatchersException` |
| Липсва `@ExtendWith(MockitoExtension.class)` | Полетата с `@Mock` са `null` |
| `when(spy.метод())` | Вика се истинският метод |
| Mock на самия SUT | Тестваме mock-а, а не нашия код |
| Mock на прости обекти (`Client`, `AiModel`) | Излишно: създайте ги с `new` |
| `verify` на всяко извикване | Тестът се чупи при всяка промяна на кода |

## * Изпълнение на JUnit тест
### Eclipse IDE: 

![3  How to run test - 1](https://github.com/user-attachments/assets/3f1dcce7-4d8f-41e7-8d4b-074e3695015c)

![4  How to run test 2](https://github.com/user-attachments/assets/92ccbe7d-04d1-4226-8cea-7c57521b0e39)

### IntelliJ IDEA: 

![4  How to run test Intelij](https://github.com/user-attachments/assets/2d19bcb5-9a9a-4495-aa35-a2e210770409)

