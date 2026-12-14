# SmartPark: MVP plan

**Approved on 2026-12-13, with "do everything as her style".** The open questions in §6 are
settled that way, and §1 and §4 below follow her examples.

Goal: a finished, working, easy-to-explain console app that plays the spec's main story
(workflows 6.1 and 6.2, spot states 6.3) with a simple version of every module. It reuses the
existing code (see `STATUS.md` §7) and uses only what is in `COURSE_NOTES.md` plus common
junior Java.

## 1. Architecture

```
tn.epi.smartparking
├── SmartParkApplication.java  main (like her UserManagementApplication): creates the objects, starts the console
├── model/                     records, enums, sealed interfaces (+ the ParkingSpot class)
├── repository/                4 interfaces: UserRepository, SpotRepository, ReservationRepository, SessionRepository
│   └── impl/                  InMemoryUserRepository, … (HashMap)
├── service/                   one interface per module + SchedulerService (the spec's "Scheduler" actor)
│   └── impl/                  UserServiceImpl, … (like her UserService / UserServiceImpl)
├── simulation/                SimulatedClock, SensorSimulator (stand-ins for real time and real sensors)
└── controller/                console menus: main, driver, agent/admin (the Controller of her MVC slides)
```

- **Layers as in the teacher's examples** (`model` / `repository` / `service` + `service.impl` /
  `controller`). A table in the README maps each module M1–M8 to its classes.
- **Services: interface + `Impl`**, exactly like her `UserService` / `UserServiceImpl`: Javadoc
  (with `@throws`) on the interface, `@Override` in the Impl. Without Spring, `@Autowired` is
  replaced by passing the dependencies to the constructor in `SmartParkApplication`.
- **Repositories are interfaces** with an in-memory implementation, using her repository method
  names (`findAll`, `findById` → `Optional`, `save`, `deleteById`, `existsById`). That is the DIP
  slide in practice: a JDBC version could be added later without touching the services.
- **Model:** records for immutable data (her Java 21 course). `User` gets `firstName`,
  `lastName`, `email`, `phone` like her `User` entity.
- **Simulated clock.** The menu has an "advance time by N minutes" option, which then runs the
  scheduler (expire reservations, send reminders, record an occupancy snapshot). Without it,
  showing the "no-show after 15 minutes" rule in class would mean waiting 15 real minutes.
  Services keep taking `LocalDateTime now` as a parameter, as they do today, so tests use fixed times.
- **Sample data at startup**: the existing 20 spots, one admin, one agent, one driver with a plate,
  and 7 days of occupancy history so the forecast has data.
- The scripted `--demo` mode stays as a backup for the presentation.

### Menus
- **Main (no login):** live map · entry barrier (type a plate) · exit barrier (type a plate, pay) ·
  register as driver · log in · sensor simulator · advance time · quit
- **Driver:** search free spots + forecast · reserve · my reservations · cancel · add a plate · log out
- **Agent:** live map · alerts · spot out of / back in service · open barrier manually ·
  cancel any reservation · occupancy · log out
- **Admin:** everything the agent has (spec §5) + add/remove spot · create staff account ·
  tariff · revenue · forecast and suggested pricing

## 2. Feature by feature

**14 KEEP · 14 SIMPLIFY · 1 DROP.** Most KEEP items already exist and only need wiring, tests or a bug fix.

| Code | Decision | What the MVP does | Why | Course concept shown |
|---|---|---|---|---|
| F1.1 | KEEP | Register a driver: name, email, phone, password, first plate | A plate must be "known" at the barrier (6.1) | `User` record, validation in the compact constructor, exception on duplicate email |
| F1.2 | KEEP | Log in / log out; the menu depends on the role | The 4 actors need different menus | `Optional<User>` login (her `findUserById` style), `switch` on the `Role` enum |
| F1.3 | SIMPLIFY | Driver adds a plate (no other profile edits) | Plates are the only profile data the workflows use | Records are immutable: a *new* `User` is built and saved |
| F1.4 | SIMPLIFY | Admin creates an agent or admin account; no role change | Enough to show the roles | Enum; inheritance: `AdminController extends AgentController` = admin inherits agent rights (spec §5) |
| F2.1 | SIMPLIFY | One car park created at startup (2 levels × 2 zones × 5 spots), no editing | Editing levels/zones is plain CRUD with no new idea | Existing `demo()` builder: loops + arrow `switch` |
| F2.2 | KEEP | Admin adds / removes a spot with a type (remove only if FREE or OUT_OF_SERVICE) | Small, and uses the repository | `SpotType` enum, repository interface (DIP) |
| F2.3 | SIMPLIFY | One `Tariff`; admin views it and sets a new hourly rate / daily cap. No subscription tariff | Subscriptions are dropped (F6.4) | Record: "changing" it = creating a new one |
| F2.4 | KEEP | Agent puts a spot out of service **and back in service** | Completes the 6.3 table (missing today) | State rules in `SpotStatus.canMoveTo`: exhaustive `switch` on the enum, no `default` |
| F3.1 | KEEP | `SensorService.handle(event)`; illegal moves refused; an OUT_OF_SERVICE spot ignores its sensor (fixes bug 3) | Core of 6.1 and 6.3 | Sealed interface + `switch` with record patterns (already there) |
| F3.2 | KEEP | Live map by level and zone, with free count per zone | Used by all 4 human actors | Streams `filter` / `count` |
| F3.3 | SIMPLIFY | Simulator sends a "no signal" fault → OUT_OF_SERVICE + agent alert. No timeout detection | Detecting silence needs a background timer | Sealed record `SensorFault` |
| — | KEEP (new) | `SensorSimulator`: car parks / car leaves / fault from a menu; after an entry it parks the car on its spot automatically | Spec §1: "a simulator standing in for real IoT sensors" | Creating records of a sealed type |
| F4.1 | SIMPLIFY | Search free spots by type, and show the forecast for the chosen hour. No date search | Spot states are "live"; searching another day would need a timetable per spot | Streams `filter`, `OptionalDouble` |
| F4.2 | KEEP | Reserve a free spot for a start time today → RESERVED, held until start + 15 min | Workflow 6.2 | `Reservation` record, `Duration` constant |
| F4.3 | SIMPLIFY | Cancel only (driver: their own; agent: any). Modify = cancel + book again | Modify adds no new rule | `Optional`, exceptions |
| F4.4 | KEEP | Scheduler expires a reservation 15 min after its start → spot FREE + driver told | Key rule of 6.2 | Streams; tested with fixed times |
| F5.1 | KEEP | Plate typed at the entry barrier. Known plate (account or valid reservation) → barrier opens, session starts, simulator parks the car. Fixes bugs 4 and 5 | Workflow 6.1 | `ParkingSession.Active` record (sealed), `Optional` |
| F5.2 | KEEP | Unknown plate → visitor ticket `T…` | The "no" branch of 6.1 | Same |
| F5.3 | KEEP | Plate typed at the exit: fee → **payment required** → barrier opens → spot FREE → invoice | End of 6.1 (today exit does not wait for payment) | `ParkingSession.Closed` record, record pattern on Active/Closed |
| F5.4 | SIMPLIFY | Agent "open barrier manually" prints and logs a message | There is no real barrier | An agent menu option, so admins get it by inheritance |
| F6.1 | KEEP | Existing fee rule + fix the 24 h cap bug (bug 2) | The most "business" part, already tested | `java.time`, loop; JUnit tests |
| F6.2 | KEEP | Fake payment: card always accepted, cash refused if too little (gives change), wallet for registered drivers only | Her own sealed `Payment` example | Sealed interface + record patterns + `when` guard (already there) |
| F6.3 | SIMPLIFY | Invoice text printed at the exit (number, plate, times, amount, method); "sent" = console | No email in scope | `String.formatted` (fixes bug 7) |
| F6.4 | **DROP** | — | Needs subscription tariffs, validity dates and a new entry rule; not part of the two workflows | — |
| F7.1 | SIMPLIFY | Occupancy now (overall + per zone) and the average per hour from history. No per-day report | Enough to show statistics | Streams `filter`, `count`, `average` |
| F7.2 | KEEP | Revenue between two days (Enter = today) and in total, from closed sessions | A period is just two dates | `for` loop, `instanceof Closed closed` |
| F7.3 | KEEP | Forecast at hour h = average of past snapshots at h (existing). Scheduler adds a snapshot each simulated hour | The spec's method, easy to explain | Streams `average()`, `OptionalDouble` |
| F7.4 | SIMPLIFY | Show the suggested multiplier next to the forecast; not applied automatically | Applying it during a stay is a harder rule | Plain `if` |
| F8.1 | SIMPLIFY | Scheduler sends one reminder when a start is ≤ 15 min away, and a notice on expiry (console) | The "reminder" box of 6.2 | `Set` remembers who was already reminded |
| F8.2 | SIMPLIFY | Agent alerts on sensor fault and on "car park full" (once, when it becomes full; fixes bug 8). Barrier blocked dropped. The agent can view the alert list | No barrier hardware to block | `List`, console output |

## 3. Where each course concept shows up

| Concept (source) | In SmartPark |
|---|---|
| Records (Record_Pattern §I) | `User`, `Tariff`, `Reservation`, `Snapshot`, and every case of the 3 sealed interfaces |
| Sealed interfaces (JAVA21 §A.I) | `SensorEvent`, `ParkingSession`, `PaymentMethod` (her own Payment example) |
| Record patterns in `switch` (Record_Pattern §V.2) | `SensorService.handle`, `BillingService.pay` |
| Record patterns with `instanceof` (Record_Pattern §V.1) | Revenue report over `Closed` sessions |
| `when` guards | Refusing a cash payment that is too small |
| Arrow `switch`, exhaustive with no `default` | `SpotStatus.canMoveTo` (the 6.3 state machine), menus |
| Classes + encapsulation (Jakarta `Product`) | `ParkingSpot`: status changes only through `changeStatus`, which checks the rules |
| Layers, service interface + `Impl`, repository package (her Spring example and structure slides) | `model` / `repository` + `impl` / `service` + `impl` / `controller` |
| SOLID: SRP, DIP, OCP (Principe_SOLID) | One service per module; services depend on repository *interfaces*; a new payment type = a new record |
| `Optional` (her `UserServiceImpl`) | `findByEmail`, `findById`, `login`, `forecast` |
| Exceptions with clear messages (her `UserServiceImpl`) | Services throw `IllegalArgumentException` / `IllegalStateException`; the menu catches and prints `e.getMessage()` (fixes bug 1) |
| Lambdas, method references | Stream statistics, `ParkingSpot::isFree` |
| JUnit 5, Arrange/Act/Assert, `@BeforeEach`, `assertThrows` (Types_de_tests) | ~30 tests, named in her style: `computeFee_shouldBeCapped_whenStayIs24Hours` |
| *General Java (not in course)*: enums, streams, `Map`, `Scanner`, `java.time` | Explained in the README Q&A |

**Not used, on purpose:**
- Spring, Lombok, JPA (your rule).
- JDBC: not in the course; the repository interfaces keep it possible later.
- Virtual threads: a background sensor thread would print in the middle of the menu and need
  thread-safe collections. The simulator runs from the menu instead.
- Mockito: the in-memory repositories are simple enough to use directly in tests.
- Java 25 features: we compile with JDK 21.

## 4. Tests (her test course: JUnit 5 + AssertJ + Mockito)

Style: test packages mirror the main ones (`service/impl/UserServiceImplTest`), `@BeforeEach
void setUp()`, Arrange / Act / Assert, names like `computeFee_shouldBeCapped_whenStayIs24Hours`,
`assertThat(...)` (AssertJ) for values and `assertThrows(...)` (JUnit) for errors.
Mockito (`@Mock` repository + `@InjectMocks` service, `when(...).thenReturn(...)`,
`verify(...)`) is used where a test checks what a service asks its repository, as on her slides.
Tests that follow a whole state change use the real in-memory repositories.

| Test class | What it checks |
|---|---|
| `model/SpotStatusTest` | Every allowed 6.3 move works; illegal moves throw |
| `BillingServiceImplTest` | Existing 6 tests + the 24 h cap + wallet without an account refused |
| `ReservationServiceImplTest` | Existing 4 + reminder sent once + a reservation used at entry is not expired later |
| `SensorServiceImplTest` | Existing 2 + OUT_OF_SERVICE ignores the sensor + "full" alert sent once |
| `AccessServiceImplTest` | Known plate → session; unknown → ticket; same plate twice refused; exit needs payment |
| `UserServiceImplTest` | Duplicate email refused (Mockito); login with a good or bad password |
| `AnalyticsServiceImplTest` | Occupancy rate; forecast = average at that hour |

## 5. Build order (Step 4, one step at a time, waiting for "next" after each)

| Step | Content | Bugs fixed |
|---|---|---|
| 0 ✅ | Move the existing classes into `model` / `service` + `service.impl` / `controller` (no logic change), remove the unused H2 dependency, rewrite the tests in her style. The 12 tests stay green | — |
| 1 ✅ | **M1**: `UserRepository`, phone field, login/logout, menu per role, register, add a plate, create staff, sample accounts | 1, 6 |
| 2 ✅ | **M2**: `SpotRepository` + `ParkingService` (replaces `ParkingLot`), state machine, out of / back in service, add/remove spot, tariff, live map per zone | 3 (part) |
| 3 ✅ | **M3**: `SensorSimulator` + simulator menu, OUT_OF_SERVICE ignores the sensor | 3, 8 |
| 4 ✅ | **M4**: `ReservationRepository`, `SimulatedClock` (already added in step 3), `SchedulerService`, search + forecast, reserve/cancel, expiry, reminders | 4 (part) |
| 5 ✅ | **M5**: `SessionRepository`, entry/exit by plate, visitor ticket, car parked by the simulator, payment before the barrier opens, manual barrier | 4, 5 |
| 6 ✅ | **M6**: payment menu, invoice, revenue records | 2, 7 |
| 7 ✅ | **M7**: statistics screen, revenue today/total, forecast + suggested price, sample history | — |
| 8 ✅ | **M8**: alert list for agents, driver messages, check every trigger | — |
| 9 ✅ | README (build/run, demo scenario, feature → class table) + likely teacher questions | — |

After each step: compile, run the tests, update `STATUS.md`, give a short summary, and wait for "next".

## 6. Decisions ("do everything as her style", 2026-12-13)

1. **Package layout:** by layer, as in her examples: `model`, `repository` + `impl`,
   `service` + `impl`, `controller`.
2. **Services:** an interface + an `Impl` for every service, like her `UserService` /
   `UserServiceImpl`.
3. **Storage:** in memory. Her examples use H2 only through Spring Data JPA, which is out
   (no Spring), and plain JDBC is not in her course. The repository interfaces use her method
   names, so a database version could be added later. The unused H2 dependency is removed.
4. **Tests:** her test course: JUnit 5 + AssertJ + Mockito, written as described in §4.
