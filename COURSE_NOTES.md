# Course notes

What the teacher's material in `Java/` covers, how her examples are written, and the
environment to use. Read on 2026-12-13 (read only, nothing in `Java/` was changed).

## 0. What is in the folder

| File | What it is |
|---|---|
| `JAVA21_25_features.pdf` | Course: Java 21 (sealed classes, virtual threads) and a table of Java 25 JEPs with examples |
| `Record_Pattern.pdf` | Course + QCM + 4 exercises on records and record patterns. `Record Pattern.pdf` is an identical copy |
| `TP-JAVA.pdf` | Your own answers to that QCM and the 4 exercises (`RecordPattern.java`) |
| `Principe_SOLID.pdf` | Course (French): the 5 SOLID principles with small examples |
| `Types_de_tests_logiciels.pdf` | Course (French): kinds of tests, Arrange/Act/Assert, JUnit 5, Mockito, AssertJ, test folder layout |
| `jee_spring_boot_pi.pdf` | Slides: Jakarta EE history, MVC structure, a Servlet + JSP + `Product` example |
| `Spring_Framework_and_Spring_Boot.pdf` | Course: why Spring, DI/IoC, Spring Boot, typical project structures |
| `Spring_Boot_4_Thymeleaf.pdf` | Course: Thymeleaf templates with Spring Boot 4 |
| `Project_evaluation.pdf` | The evaluation template: 7 questions (project idea, modules, features, actors, features per actor, workflows, Git repo). `Project evaluation.pdf` is an identical copy |
| `exemple-spring_boot_thymeleaf/` | Example project: User CRUD with Spring Boot 3.2.5, Thymeleaf, Spring Data JPA, H2, Lombok |

**There is no `SmartPark_Project_Evaluation.pdf` in this folder.** The evaluation PDF here is
only the generic 7-question template; it does not contain the SmartPark modules (M1–M8) or
features (F1.1–F8.2).

## 1. Java concepts

### 1.1 Covered in the course material

| Concept | What she shows | Source |
|---|---|---|
| Records | `record Person(String name, int age) {}`: immutable, generated constructor, accessors (`p.name()`), `equals`, `hashCode`, `toString` | `Record_Pattern.pdf` §I |
| Record pattern with `instanceof` | `if (obj instanceof Point(int x, int y))`, with no cast | `Record_Pattern.pdf` §II, §V.1; `TP-JAVA.pdf` ex. 1 |
| Record pattern in `switch` | `switch (shape) { case Rectangle(int w, int h) -> ...; default -> ... }` | `Record_Pattern.pdf` §V.2; `TP-JAVA.pdf` ex. 3 |
| Nested record patterns | `Employee(String name, Address(String city, String country))` | `Record_Pattern.pdf` §V.3; `TP-JAVA.pdf` ex. 2 and 4 |
| Business logic with record patterns | `Order(product, quantity, price)` gives `total = quantity * price` | `Record_Pattern.pdf` §V.4; `TP-JAVA.pdf` ex. 4 |
| Arrow `switch` (`case ... ->`, `default ->`) | used in every pattern example | `Record_Pattern.pdf`, `TP-JAVA.pdf` |
| Guards `case ... when ...` | `case int i when i > 100 ->` (shown in the Java 25 example; `when` guards also work on type and record patterns in Java 21) | `JAVA21_25_features.pdf` (JEP 507 row) |
| Sealed classes | `sealed class Animal permits Dog, Cat`; each subclass must be `final`, `sealed` or `non-sealed` | `JAVA21_25_features.pdf` §A.I.1–3 |
| Sealed interfaces | `sealed interface Shape permits Circle, Rectangle`. Her "real use case" is `sealed interface Payment permits CardPayment, CashPayment, CryptoPayment` | `JAVA21_25_features.pdf` §A.I.4 and §A.I.6 |
| Virtual threads | `Thread.ofVirtual().start(...)`, `Thread.startVirtualThread(...)`, `Thread.sleep` with `InterruptedException` handling | `JAVA21_25_features.pdf` §A.II |
| Java 25 overview | flexible constructor bodies, compact source files (`void main()`), `import module java.base;`, primitive types in patterns, ScopedValue, StructuredTaskScope, StableValue, Vector API, KDF, PEM, compact object headers, Shenandoah, AOT | `JAVA21_25_features.pdf` §B |
| Classes, constructors, encapsulation | `Product` with private `Long id`, `String name`, `Double price`; a no-arg constructor, a full one, and one without `id` | `jee_spring_boot_pi.pdf` p.6 |
| Interfaces and polymorphism | `Shape.area()` implemented by `Circle` and `Square`; `AreaCalculator.calculate(Shape)` | `Principe_SOLID.pdf` (OCP) |
| Interface inheritance | `interface FlyingBird extends Bird` | `Principe_SOLID.pdf` (LSP) |
| SOLID | SRP, OCP, LSP, ISP, DIP, each with a small example | `Principe_SOLID.pdf` |
| Layered architecture | `controller` / `model` (or `entity`) / `repository` / `service` + `service.impl` | `Spring_Framework_and_Spring_Boot.pdf` p.4; `Types_de_tests_logiciels.pdf` p.8; example project |
| MVC | Model (bean) / View (JSP) / Controller (Servlet), DB under the model | `jee_spring_boot_pi.pdf` p.4–7 |
| Dependency injection, loose coupling through interfaces | the controller depends on the `UserService` interface, and the service depends on the `UserRepository` interface | `Spring_Framework_and_Spring_Boot.pdf` §II; `Principe_SOLID.pdf` (DIP); example project |
| `Optional` | `Optional<User> findUserById(Long id)`; `.map(...).orElseGet(...)`, `.ifPresent(...)`, `.ifPresentOrElse(...)`, `.orElseThrow(...)` | example `UserServiceImpl`, `UserController`; `Types_de_tests_logiciels.pdf` p.9 |
| Exceptions | `throw new IllegalArgumentException("A user with email '...' already exists.")`; caller uses `try/catch` and shows `e.getMessage()` | example `UserServiceImpl`, `UserController` |
| Lambdas, method references | `user -> { ... }`, `User::getName`, `() -> service.divide(5, 0)` | example project; `Types_de_tests_logiciels.pdf` |
| `List` / `ArrayList` | `List<String> names = new ArrayList<>();`, `List<User> findAllUsers()` | `JAVA21_25_features.pdf` (JEP 511 row); example `UserService` |
| JUnit 5 | `@Test`, `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`, `@Disabled`; `assertEquals`, `assertNotEquals`, `assertTrue`, `assertFalse`, `assertNull`, `assertNotNull`, `assertThrows`, `fail` | `Types_de_tests_logiciels.pdf` p.4–5 |
| Mockito | `@Mock`, `@InjectMocks`, `@Spy`, `@Captor`, `MockitoAnnotations.openMocks(this)`, `when(..).thenReturn(..)`, `verify`, `times(n)`, `never()`, `any()`, `doReturn`, `doThrow`, `doNothing`, `verifyNoMoreInteractions` | `Types_de_tests_logiciels.pdf` p.5–6, 9–10 |
| AssertJ | `assertThat(x).isEqualTo(..)`, `hasSize`, `contains`, `containsExactly`, `isEmpty`, `isBetween`, `isGreaterThan`, `extracting`, `filteredOn`, `isEqualByComparingTo` | `Types_de_tests_logiciels.pdf` p.6–7 |
| Test theory | unit, integration, functional, acceptance, regression, performance, security, manual vs automatic, TDD, BDD, mutation; Arrange → Act → Assert | `Types_de_tests_logiciels.pdf` p.1–3 |
| Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, Bean Validation, Lombok | web stack of the example project | `Spring_*.pdf`, example project |
| Jakarta EE: Servlet, JSP/JSTL | `@WebServlet`, `doGet`, `<c:forEach>` | `jee_spring_boot_pi.pdf` p.5–7 |

### 1.2 Not in the course material (general junior Java knowledge)

None of these appear in the PDFs or in the example project. You can use them as "things a junior
Java developer is expected to know", but you will have to explain them yourself.

| Concept | Remark |
|---|---|
| Enums | Not shown. The Thymeleaf course switches on a role stored as a String (`'ADMIN'`, `'MANAGER'`) |
| Streams (`stream().filter().map().collect()`, `average()`, `count()`) | Not shown. Only lambdas and method references are |
| `Map` / `HashMap`, `Set` | Not shown. Only `List` / `ArrayList` |
| Writing your own generic type (`Repository<T, ID>`) | Generics are only *used* (`List<User>`, `Optional<User>`, `JpaRepository<User, Long>`), never written |
| Console menu with `Scanner` | Not shown. All her runnable apps are web apps. The only console programs are the record-pattern exercises, which call methods and print |
| `java.time` (`LocalDateTime`, `Duration`) | Not shown |
| Custom exception classes | Not shown. She uses `IllegalArgumentException` (and JPA's `EntityNotFoundException`) |
| `switch` over a sealed interface with **no** `default` (exhaustiveness check) | Not shown as such, but it follows directly from the sealed lesson + the pattern-switch lesson |
| Raw JDBC (`Connection`, `PreparedStatement`, `ResultSet`) | **Not shown.** Persistence is done with Spring Data JPA on H2. The Jakarta EE slide has a `ProductDao` class but its code is not visible. A `jdbc:postgresql://...` string appears only as a sample value in the StableValue slide |

## 2. Coding style and conventions in her examples

### Package layout
- Root package `com.example.<app>` (`com.example.usermanagement`, `com.example.productapp`,
  `com.example.productapi`).
- One sub-package per layer: `controller`, `model` (named `entity` in the example project),
  `repository`, `service`, and implementations in `service.impl` (`service/serviceimp` on one slide).
- Main class in the root package: `ProductApp`, `UserManagementApplication`.
- Tests mirror the main packages, e.g.
  `src/test/java/com/example/productapi/service/serviceimp/ProductServiceImplTest.java`.

### Naming
- Model: `Product`, `User`. Data access: `ProductRepository`, `UserRepository` (or `ProductDao`).
  Service: interface `ProductService` + class `ProductServiceImpl`. Web layer: `ProductController`.
- Service methods = verb + noun: `findAllUsers()`, `findUserById(Long id)`, `saveUser(User)`,
  `updateUser(User)`, `deleteUserById(Long id)`.
- Repository methods: `findAll`, `findById`, `findByEmail`, `existsById`, `save`, `deleteById`.
- "Maybe not found" is returned as `Optional<T>`.
- Ids are `Long`. Money is `Double` (Jakarta example) or `BigDecimal` (test example).
- Test methods: `method_shouldResult_whenCondition`, e.g. `get_shouldReturn404_whenNotFound`,
  `delete_shouldCaptureArgument`. Simpler ones: `additionTest()`.

### Code style
- 4-space indentation, opening brace on the same line.
- A short Javadoc on each class (`/** Service for user management operations. */`) and on each
  interface method, with `@throws` when the method can fail.
- Short section comments inside a class: `// List`, `// Add`, `// Edit`, `// Delete`.
- Service methods check the business rules first (exists? duplicate?), throw
  `IllegalArgumentException` with a readable message if a rule is broken, then call the repository.
- The layer above catches the exception and shows `e.getMessage()` to the user.
- Each layer depends on the *interface* of the layer below (DIP). In Spring she uses `@Autowired`
  field injection; without Spring the same thing is done by passing the object in the constructor.
- Console output in exercises: `System.out.println("Label: " + value);`
- Exercise programs: records declared inside one class, one `static void exerciseN(Object obj)`
  method per exercise, and `main` calls them one after the other.

### Tests
- JUnit 5 (Jupiter), with AssertJ and Mockito.
- Arrange / Act / Assert in each test.
- `@BeforeEach void setUp() { service = new CalculatorService(); }` gives each test a fresh object.
- Service tests mock the repository (`@Mock` repository + `@InjectMocks` service), stub with
  `when(...).thenReturn(...)`, then check with `assertThat(...)` and `verify(repo, times(1))...`.
- Error cases: `assertThrows(IllegalArgumentException.class, () -> ...)`.

### `main` and menus
- **No console menu anywhere in the course.** Her applications are web apps: Servlet + JSP, or
  Spring Boot + Thymeleaf with a one-line `main` (`SpringApplication.run(...)`).
- For a console app, the closest match to her structure is: a short `main` that creates the
  objects and starts the menu, and a menu class that only reads input, calls services and prints
  (the "controller + view" role of her MVC slides).
- Java 25's `void main()` (compact source file) is in the course but **does not compile on JDK 21**.

### Watch out: mistakes in the teacher's example project
Found by reading the code; I did not build it.
- `UserController` and `UserServiceImpl` use `@Autowired` but never import
  `org.springframework.beans.factory.annotation.Autowired`, so they do not compile as given.
  They import Lombok's `@RequiredArgsConstructor` but never use it.
- `UserRepository.existsByEmailAndIdNot(String email)` has one parameter, but that method name
  needs two (email and id). Spring Data rejects it when the application starts.

Do not copy these into SmartPark.

## 3. Build setup and environment

| Item | What the course uses | What is on this PC | For SmartPark |
|---|---|---|---|
| Build tool | Maven: `pom.xml` in the example, Maven logo in the Jakarta EE slides, dependencies given as Maven XML in the test course | Maven 3.9.9 through the Maven Wrapper (`~/.m2/wrapper`). No global `mvn` on PATH | Maven, run with `mvnw` / `mvnw.cmd` |
| JDK | The courses teach Java 21 (sealed, records, record patterns, virtual threads) and Java 25 ("WELCOME JDK 25 LTS on September 16th, 2025"). The example pom says `<java.version>17</java.version>` | JDK 21.0.13 at `C:\Users\MSI\.jdks\jdk-21.0.13+9` (this is `JAVA_HOME`). The `java` on PATH is 17.0.12. No JDK 25 installed | **Java 21.** Every Java 21 topic of the course works. Java 25-only features (`void main()`, `import module`, flexible constructor bodies, primitive patterns, ScopedValue, StableValue) will not compile, so they stay out |
| Database | H2 in-memory (`jdbc:h2:mem:userdb`) through Spring Data JPA. No MySQL anywhere | H2 2.3.232 is in the local Maven cache | In-memory collections. H2 only if you later decide to add JDBC (JDBC itself is not in the course) |
| Test libraries | JUnit 5, Mockito 5.11.0 (`mockito-core`, `mockito-junit-jupiter`), AssertJ 3.26.0 | In the Maven cache: JUnit Jupiter up to 5.11.4, Mockito 5.11.0, AssertJ 3.26.3 | JUnit 5 + AssertJ. Mockito only where a test really needs a mock |
| Frameworks | Spring Boot 3.2.5 (example), Spring Boot 4 (Thymeleaf course), Lombok, Thymeleaf, Bootstrap WebJars | — | Not used (your rule: no Spring, no Lombok) |
| IDE | IntelliJ IDEA (her code screenshots) | IntelliJ IDEA 2025.2.2 | IntelliJ, with JDK 21 as the project SDK |
| Folder layout | Maven standard: `src/main/java`, `src/main/resources`, `src/test/java`, `pom.xml`, `README.md` | | Same |

## 4. What this means for SmartPark

- **Model as records** → the records lesson.
- **Sealed interface for payment methods** → her own "real use case" is
  `sealed interface Payment permits CardPayment, CashPayment, ...`. A sealed type for events or
  notifications works the same way.
- **`switch` with record patterns** over those sealed types (and over spot states) → the
  record-pattern lesson and your TP.
- **Layers** `model` / `repository` / `service` (interface + `Impl`) / `ui`, as in her
  example. The console menu plays the controller + view role.
- **Business errors** as exceptions with clear messages. Lookups return `Optional`.
- **Tests**: JUnit 5 + AssertJ, Arrange/Act/Assert, `@BeforeEach` setup, names like
  `calculateFee_shouldReturnZero_whenUnderGracePeriod`.
- **Virtual thread** for the sensor simulator is possible (it is in the course), but only if it
  stays simple. A sensor triggered from the menu is easier to demo and to test.
