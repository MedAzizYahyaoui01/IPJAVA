# SmartPark — Intelligent Parking System

Java 21 project for the *Project evaluation* of the Java course (École Polytechnique Internationale, IRM).

SmartPark manages one car park in real time: a live map of the spots (sensors), reservations,
entry and exit by licence plate, a fee with peak hours, payment and invoice, occupancy
statistics, revenue, an availability forecast, and messages to drivers and agents.
It is a console application with one menu per actor, data in memory and no framework.

1. [Build and run](#1-build-and-run)
2. [Demo scenario, step by step](#2-demo-scenario-step-by-step)
3. [How the code is organised](#3-how-the-code-is-organised)
4. [Features → classes and methods](#4-features--classes-and-methods)
5. [Business rules](#5-business-rules)
6. [Java features from the course](#6-java-features-from-the-course)
7. [Tests](#7-tests)
8. [Likely teacher questions](#8-likely-teacher-questions)
9. [Limits and roadmap](#9-limits-and-roadmap)

## 1. Build and run

Requirements: **JDK 21** (`JAVA_HOME` must point to it). Maven is not needed: the Maven
Wrapper (`mvnw`, `mvnw.cmd`) downloads Maven 3.9.9 the first time.

| What | Git Bash, Linux, macOS | Windows cmd / PowerShell |
|---|---|---|
| Run the 79 tests | `./mvnw test` | `.\mvnw.cmd test` |
| Interactive menus | `./mvnw -q compile exec:java` | `.\mvnw.cmd -q compile exec:java` |
| Scripted demo (backup) | `./mvnw -q compile exec:java -Dexec.args="--demo"` | `.\mvnw.cmd -q compile exec:java "-Dexec.args=--demo"` |
| One test class | `./mvnw test -Dtest=BillingServiceImplTest` | `.\mvnw.cmd test -Dtest=BillingServiceImplTest` |

In PowerShell the `.\` is required: it does not run a program from the current folder without it.

**IntelliJ IDEA:** open the folder, set the project SDK to 21, run `SmartParkApplication`
(add `--demo` in *Program arguments* for the script).

**Without Maven:**

```bash
javac -d out $(find src/main -name "*.java")
java -cp out tn.epi.smartparking.SmartParkApplication --demo
```

At startup the program loads 20 spots (2 levels × 2 zones × 5 spots; number 01 is for disabled
drivers, 02 is electric, the others are standard), 7 days of occupancy history for the forecast,
and three accounts:

| Role | Email | Password | Notes |
|---|---|---|---|
| Administrator | `admin@smartpark.tn` | `admin123` | |
| Parking agent | `agent@smartpark.tn` | `agent123` | Amira Trabelsi |
| Driver | `sami@mail.tn` | `sami123` | Sami Ben Salah, plate `123 TU 4567` |

The data lives in memory: it is lost when the program stops.

## 2. Demo scenario, step by step

About 10 minutes, all through the menus (`mvnw compile exec:java`). **T** is the time shown in
the menu title at startup: the simulated clock starts at the real time and only moves with
"7. Advance time". Type times as `HH:MM`. `0` goes back or logs out. A broken rule never stops
the program: the menu prints `Error: ...` and waits for the next choice.

If something goes wrong in class, `--demo` plays the same story by itself on a fixed morning
(26/10, 08:30 to 11:50) and ends with the agent alerts and the driver's messages.

### A. A driver registers and reserves (workflow 6.2)

| # | Type | You see | Shows |
|---|---|---|---|
| 1 | `1` | Live map: one line per level and zone, all spots `[ ]` free | F3.2 |
| 2 | `4`, `Lina`, `Haddad`, `lina@mail.tn`, Enter, `lina123`, `456 TU 7890` | `Account created. You can now log in.` | F1.1 |
| 3 | `5`, `lina@mail.tn`, `lina123` | The driver menu | F1.2 |
| 4 | `1`, Enter, T+20 | The free spots now, and the forecast for that hour | F4.1, F7.3 |
| 5 | `2`, `L1-A-03`, T+20 | `>> [DRIVER lina@mail.tn] Reservation #1: spot L1-A-03 at ..., held until ...` | F4.2, F8.1 |
| 6 | `2`, `L1-A-03` | `Spot L1-A-03 is RESERVED. Free STANDARD spots now: ...` (the "spot free? no" box) | 6.2 |
| 7 | `3`, `7`, `0` | Her reservation, her messages, then log out | F8.1 |
| 8 | `7`, `10` | The scheduler sends the reminder: the start is less than 15 minutes away | F8.1 |

### B. Entry by plate (workflow 6.1)

| # | Type | You see | Shows |
|---|---|---|---|
| 9 | `2`, `456 TU 7890` | `Welcome! Session S1.` and `Please park on spot L1-A-03` (her reserved spot). The simulator parks the car: `[X]` | F5.1, F3.1 |
| 10 | `2`, `999 TU 1111` | Unknown plate: visitor ticket `T2`, sent to the first free standard spot | F5.2 |
| 11 | `2`, `999 TU 1111` | `Error: Plate 999 TU 1111 is already inside (ticket T2)` | F5.1 |

### C. A sensor breaks, the agent works

| # | Type | You see | Shows |
|---|---|---|---|
| 12 | `6`, `3`, `L2-A-05`, `0` | Sensor simulator: the spot becomes OUT_OF_SERVICE, `>> [AGENT ALERT] Sensor fault on L2-A-05` | F3.3, F8.2 |
| 13 | `5`, `agent@smartpark.tn`, `agent123` | The agent menu | F1.2 |
| 14 | `8` | The alert list, with times | F8.2 |
| 15 | `3`, `L2-A-05` | `Spot L2-A-05 is now FREE.` | F2.4 |
| 16 | `7` | Occupancy now and per zone, then the 24 hours: forecast, `#` bar, suggested price | F7.1, F7.3, F7.4 |
| 17 | `6`, `camera cannot read a plate`, `0` | `Barrier opened.` and an alert to the agents; log out | F5.4, F8.2 |

### D. Exit and payment (workflow 6.1)

| # | Type | You see | Shows |
|---|---|---|---|
| 18 | `7`, `90` | The time moves 90 minutes | |
| 19 | `3`, `999 TU 1111`, `3` | The fee, then `Error: The wallet is for registered drivers`: the barrier stays closed | F6.1, F6.2 |
| 20 | `3`, `999 TU 1111`, `2`, `10` | The invoice (ticket, plate, spot, times, amount, change), then `Barrier opens` | F5.3, F6.2, F6.3 |
| 21 | `3`, `456 TU 7890`, `3` | Lina pays with her SmartPark wallet; the invoice is also sent to her | F6.2, F6.3, F8.1 |

The fee depends on the hour: peak hours (08–10 and 17–19) cost ×1.5. After each exit the
simulator frees the spot.

### E. A no-show

| # | Type | You see | Shows |
|---|---|---|---|
| 22 | `5`, `sami@mail.tn`, `sami123`, `2`, `L1-B-03`, (now + 5 min), `0` | Sami reserves L1-B-03 | F4.2 |
| 23 | `7`, `25` | A reminder, then `Reservation #2 expired: you did not arrive by ... Spot L1-B-03 is free again.` | F4.4, F8.1 |

### F. The administrator

| # | Type | You see | Shows |
|---|---|---|---|
| 24 | `5`, `admin@smartpark.tn`, `admin123` | Agent options 1–8, then admin options 11–16 | F1.2 |
| 25 | `16`, Enter, Enter | Revenue of today and since the start | F7.2 |
| 26 | `15`, `n` | The tariff | F2.3 |
| 27 | `13`, `1`, `C`, `1`, `1` | `Spot L1-C-01 added.` and the live map with zone L1-C | F2.2 |
| 28 | `12`, then `11` | Create a staff account, then the list of accounts | F1.4 |

## 3. How the code is organised

Layered, as in the course examples. Each layer only knows the **interfaces** of the layer
below. `SmartParkApplication.main` creates every object and gives it to the others through their
constructors: dependency injection by hand, which is what `@Autowired` does in Spring.

```
controller   console menus (the Controller and View of MVC)
    |  calls the interfaces of
service      one interface per module          <- service.impl: the business rules
    |  calls the interfaces of
repository   storage                           <- repository.impl: in-memory maps
    |  stores
model        records, enums, sealed interfaces

simulation   SimulatedClock, SensorSimulator   (stand-ins for real time and real sensors)
config       SampleData                        (spots, accounts, history at startup)
```

| Package | Content |
|---|---|
| `model` | records, enums, sealed interfaces, `ParkingSpot`, `Money` (prints amounts) |
| `repository` | storage interfaces: `UserRepository`, `SpotRepository`, `ReservationRepository`, `SessionRepository` |
| `repository.impl` | their in-memory versions (`InMemoryUserRepository`, …) |
| `service` | one interface per module (`UserService`, …) + `SchedulerService` (the timed jobs) |
| `service.impl` | their implementations (`UserServiceImpl`, …) |
| `controller` | console menus: `MenuController` (abstract parent), `MainController`, `DriverController`, `AgentController`, `AdminController`, `SimulatorController`; `ConsoleView` prints; `DemoScenario` = `--demo` |
| `simulation` | `SimulatedClock`, `SensorSimulator` |
| `config` | `SampleData` |
| (root) | `SmartParkApplication`: `main`, creates the objects |

**Example: what happens at the exit barrier (main menu 3)**

1. `MainController.exitBarrier` reads the plate, shows `AccessService.computeExitFee` and reads the payment.
2. `AccessServiceImpl.exit` checks the wallet rule, then calls `BillingService.pay`. If the payment
   is refused, `pay` throws, the session stays open and the barrier stays closed.
3. The session is closed: a `ParkingSession.Closed` replaces the `Active` one in `SessionRepository`,
   and a registered driver gets the invoice through `NotificationService`.
4. `MainController` prints the invoice, then `SensorSimulator.carLeaves` sends `CarLeft` to
   `SensorService.handle`, and the spot becomes FREE.

| # | Module | Main classes |
|---|--------|--------------|
| M1 | Users & authentication | `User` (record), `Role`, `UserService` |
| M2 | Parking infrastructure | `ParkingSpot`, `SpotType`, `SpotStatus`, `ParkingService` |
| M3 | Sensors & monitoring | `SensorEvent` (sealed), `SensorService`, `SensorSimulator` |
| M4 | Reservation | `Reservation` (record), `ReservationService`, `SchedulerService` |
| M5 | Access control | `ParkingSession` (sealed), `AccessService` |
| M6 | Billing & payment | `Tariff` (record), `PaymentMethod` (sealed), `BillingService`, `Money`, `ParkingSession.Closed.invoice()` |
| M7 | Analytics & prediction | `Snapshot` (record), `AnalyticsService` (occupancy, forecast, suggested price, revenue), `SampleData` history |
| M8 | Notifications | `Notification` (record), `NotificationService` (driver messages, agent alerts, both kept with their time) |

Actors: human: **Visitor**, **Driver**, **Parking agent**, **Administrator** (who inherits every
agent right). System: **Spot sensor** and **Plate camera** (typed in the menus), **Payment
gateway** (simulated in `BillingService`), **Scheduler** (`SchedulerService`).

## 4. Features → classes and methods

✅ done · ◐ done in a simpler form · ✗ dropped. "Main", "Driver", "Agent", "Admin" are the menus.

| Code | Feature (spec §3) | | Menu | Class → method |
|---|---|---|---|---|
| F1.1 | Create a driver account | ✅ | Main 4 | `UserService.saveUser` (checks in the `User` record; email and plates must be free) |
| F1.2 | Log in / log out | ✅ | Main 5, `0` | `UserService.login` → `Optional<User>`; `MainController.openMenuFor` switches on the role |
| F1.3 | Manage profile and vehicles | ◐ add a plate | Driver 5, 6 | `UserService.addPlate`, `User.withPlate` |
| F1.4 | Manage staff accounts and roles | ◐ create + list | Admin 11, 12 | `UserService.saveUser`, `findAllUsers` |
| F2.1 | Car parks, levels, zones | ◐ one car park at startup | — | `SampleData.loadSpots` |
| F2.2 | Add / remove spots with a type | ✅ | Admin 13, 14 | `ParkingService.addSpot`, `removeSpot` |
| F2.3 | Define tariffs | ◐ hourly rate + daily cap | Admin 15 | `BillingService.getTariff`, `updateTariff`, `Tariff.withPrices` |
| F2.4 | Spot out of service | ✅ | Agent 2, 3 | `ParkingService.putOutOfService`, `putBackInService` |
| F3.1 | Receive a sensor event | ✅ | Main 6 (simulator) | `SensorService.handle` (switch with `when` guards) |
| F3.2 | Live map per level and zone | ✅ | Main 1, Agent 1 | `ConsoleView.printLiveMap`, `ParkingService.findAllSpots` |
| F3.3 | Faulty sensor → alert | ◐ fault sent by the simulator | Simulator 3 | `SensorService.handle(SensorFault)` → `NotificationService.alertAgents` |
| F4.1 | Search free spots | ◐ by type, now + forecast | Driver 1 | `ParkingService.findFreeSpots`, `AnalyticsService.forecast` |
| F4.2 | Reserve (held 15 min) | ✅ | Driver 2 | `ReservationService.reserve` |
| F4.3 | Cancel or modify | ◐ cancel only | Driver 4, Agent 5 | `ReservationService.cancel` |
| F4.4 | Expire automatically | ✅ | Main 7 | `SchedulerService.advanceTime` → `ReservationService.expireOverdue` |
| F5.1 | Read the plate at the entry | ✅ | Main 2 | `AccessService.enter` |
| F5.2 | Visitor ticket | ✅ | Main 2 | `AccessService.enter` (unknown plate → ticket `T…`) |
| F5.3 | Record the exit | ✅ | Main 3 | `AccessService.computeExitFee`, `exit` |
| F5.4 | Open the barrier manually | ◐ an alert, no hardware | Agent 6 | `AccessService.openBarrierManually` |
| F6.1 | Compute the fee | ✅ | Main 3 | `BillingService.computeFee` |
| F6.2 | Pay (card, cash, wallet) | ◐ simulated gateway | Main 3 | `BillingService.pay`; wallet rule in `AccessServiceImpl.exit` |
| F6.3 | Invoice | ◐ printed + sent as a message | Main 3 | `ParkingSession.Closed.invoice` |
| F6.4 | Monthly pass | ✗ | — | — |
| F7.1 | Occupancy per hour, day, zone | ◐ now, per zone, per hour | Agent 7 | `AnalyticsService.occupancyRate`, `occupancyByZone`, `forecast` |
| F7.2 | Revenue per period | ✅ | Admin 16 | `AnalyticsService.revenueBetween`, `totalRevenue` |
| F7.3 | Forecast (average of the history) | ✅ | Agent 7, Driver 1 | `AnalyticsService.forecast` |
| F7.4 | Suggest dynamic pricing | ◐ shown, not applied | Agent 7 | `AnalyticsService.suggestedMultiplier` |
| F8.1 | Remind the driver | ✅ | Driver 7 | `ReservationService.sendReminders`, `NotificationService.findMessagesOf` |
| F8.2 | Alert agents | ◐ no "barrier blocked" | Agent 8 | `NotificationService.alertAgents`, `findAgentAlerts` |

Every message trigger, with the test that proves it, is listed in `STATUS.md`
("Every message trigger").

## 5. Business rules

**Spot states** (spec §6.3), in `SpotStatus.canMoveTo` and `ParkingSpot.changeStatus`:

| From | Allowed to |
|---|---|
| FREE | RESERVED, OCCUPIED, OUT_OF_SERVICE |
| RESERVED | OCCUPIED, FREE, OUT_OF_SERVICE |
| OCCUPIED | FREE, OUT_OF_SERVICE |
| OUT_OF_SERVICE | FREE (back in service) |

Any other move throws `IllegalStateException`. A sensor event that does not fit (a car on a
closed spot, the same event twice) is ignored and reported.

**Reservations**
- The driver must own the plate. The start is not in the past and at most 24 h away. One
  reservation per plate, and only on a FREE spot.
- The spot is held until 15 minutes after the start; then the scheduler expires the reservation
  and frees the spot (no-show).
- A car that arrives from 15 minutes before to 15 minutes after the start is sent to its
  reserved spot. Otherwise it gets a free standard spot.
- A reservation is active exactly while its spot is RESERVED.

**Entry and exit**
- A known plate gets a ticket `S…`, an unknown plate a visitor ticket `T…`. A plate already
  inside is refused. No free standard spot → `Car park FULL`, the barrier stays closed.
- At the exit, the payment comes first. If it is refused, the session stays open.

**Fee** (`BillingServiceImpl.computeFee`, `Tariff.standard()`)
- 1.50 TND per started hour; ×1.5 for an hour that starts between 08:00–10:00 or 17:00–19:00.
- Free under 15 minutes. Each block of 24 hours costs at most 15 TND.
- Example: 09:10 → 11:40 = 3 started hours = 2.25 (peak) + 1.50 + 1.50 = **5.25 TND**.

**Payment:** a card is always accepted (4 digits; the gateway is simulated). Cash must cover the
fee. The wallet is only for the driver who owns the plate.

**Forecast:** forecast at hour *h* = average of the occupancy snapshots taken at hour *h*
(sample history, plus one each simulated hour and one at each sensor event). Suggested price
×1.5 from 80 %, ×1.2 from 60 %, else ×1.0.

**Alerts:** "Car park FULL" is sent once, when the last free spot is taken, not after every event.

## 6. Java features from the course

| Feature | Where |
|---|---|
| Records, checks in the compact constructor | `User`, `Reservation`, `Tariff`, `Snapshot`, `Notification`, and the cases of the sealed interfaces |
| Sealed interfaces | `SensorEvent`, `ParkingSession`, `PaymentMethod` (like the course's `Payment` example) |
| `switch` with type and record patterns, `when` guards | `SensorServiceImpl.handle`, `BillingServiceImpl.pay` (`case Cash(double given) when given < amount`) |
| Record pattern in `instanceof` | `AccessServiceImpl.exit`: `payment instanceof PaymentMethod.Wallet(String email)` |
| Type pattern in `instanceof` | `InMemorySessionRepository.findActiveByPlate`, `AnalyticsServiceImpl.revenueBetween` |
| Exhaustive arrow `switch` on an enum | `SpotStatus.canMoveTo`, `MainController.openMenuFor` |
| Interface + `Impl`, dependency inversion | every service and repository |
| Inheritance, abstract class, `@Override` | `MenuController` → menus; `AdminController extends AgentController` |
| `Optional` | `UserService.login`, `findUserByPlate`, repositories' `findById`, `ReservationService.findReservationForArrival` |
| Exceptions with readable messages | services throw `IllegalArgumentException` / `IllegalStateException`; `MenuController.loop` prints them |
| Lambdas, method references | `ConsoleView`, the services (`ParkingSpot::getId`, `Notification::isAgentAlert`) |
| Text blocks, `String.formatted` | the menus, `ParkingSession.Closed.invoice` |

Also used, as general junior Java (not in the slides): enums, streams, `Map` / `Set`, `Scanner`,
`java.time`. See `COURSE_NOTES.md`.

## 7. Tests

**79 tests**, all passing: JUnit 5, AssertJ, Mockito. Each test has Arrange / Act / Assert
comments and a name like `method_shouldResult_whenCondition`.

| Test class | Tests | Checks |
|---|---|---|
| `UserTest`, `SpotStatusTest`, `ParkingSpotTest`, `MoneyTest`, `ParkingSessionTest` | 4, 2, 3, 1, 1 | Record checks, the state rules, amounts with a dot on a French computer, the invoice |
| `InMemoryUserRepositoryTest`, `InMemorySpotRepositoryTest`, `InMemorySessionRepositoryTest` | 3, 1, 1 | Ids, plate search, spots sorted by id, a closed session is no longer active |
| `UserServiceImplTest` | 6 | Mockito: duplicate email or plate, login, add a plate |
| `ParkingServiceImplTest` | 8 | Mockito: add / remove spots, out of service and back |
| `SensorServiceImplTest` | 8 | Events and guards, reservation used or cancelled, FULL alert once |
| `ReservationServiceImplTest` | 11 | Reserve rules, confirmation, reminder once, expiry, arrival window, cancel rights |
| `SchedulerServiceImplTest` | 2 | Mockito: minute by minute, one snapshot per hour |
| `AccessServiceImplTest` | 10 | Mockito (6 mocks, `@Captor`): entry, reserved spot, visitor, same plate twice, full, payment refused, wallet, invoice, manual barrier |
| `BillingServiceImplTest` | 9 | Free minutes, peak hours, daily cap (23 h, 24 h, 25 h), cash change and refusal |
| `AnalyticsServiceImplTest` | 6 | Occupancy (overall, per zone), forecast, suggested price, revenue of a period |
| `NotificationServiceImplTest` | 2 | Alert list with the clock time, one driver's messages |
| `SensorSimulatorTest` | 1 | The simulator sends the event with the clock time |

## 8. Likely teacher questions

**Architecture**

- **Why no Spring?** It was a rule for this project. The same ideas are there by hand:
  `SmartParkApplication.main` creates the objects and passes them through the constructors.
  That is dependency injection, the job `@Autowired` does in Spring.
- **Why an interface for each service and repository?** Dependency inversion (the D of SOLID):
  the menus know `AccessService`, not `AccessServiceImpl`. The tests can then mock a service, and
  a database version of a repository could replace the in-memory one without touching a service.
- **Some constructors are long (`AdminController` has 9 parameters). Is that a problem?** It is
  the price of wiring by hand: each parameter is a service the menu really uses. Spring would
  hide it. Splitting the admin menu into several classes would shorten it, but would add classes.
- **Why does `AdminController` extend `AgentController`?** The spec says an administrator has
  every right of an agent. The admin menu adds its options (`printOptions` calls `super`), and
  any choice it does not know goes to `super.handle`.
- **Where is MVC?** Model = `model`, Controller = the menu classes, View = `ConsoleView` and the
  menu text. The business rules sit in the services, between them.
- **How are errors handled?** A service checks its rules first and throws
  `IllegalArgumentException` (bad input) or `IllegalStateException` (wrong state) with a clear
  message. `MenuController.loop` catches both and prints `Error: ...`, so the program never stops.

**Java 21**

- **Why records?** Most data never changes after creation, and a record gives the constructor,
  accessors, `equals` and `toString` for free. Checks go in the compact constructor
  (`User` refuses a bad email). To add a plate, `User.withPlate` builds a *new* `User`.
- **Why is `ParkingSpot` a class, not a record?** Its status changes all the time, and every
  change must follow the state rules. A class keeps the field private and checks each change in
  `changeStatus`.
- **Why sealed interfaces?** The set of cases is closed: an event is `CarDetected`, `CarLeft` or
  `SensorFault`, nothing else. A `switch` over it can then cover every case, and the compiler
  checks that none is forgotten. `PaymentMethod` is the course's `Payment` example.
- **Show a record pattern and a guard.** `BillingServiceImpl.pay`:
  `case Cash(double given) when given < amount -> throw ...`. And
  `AccessServiceImpl.exit`: `payment instanceof PaymentMethod.Wallet(String email)` tests the type
  and reads the email in one step.

**Business rules**

- **Why a simulated clock?** To show "a reservation expires 15 minutes after its start" without
  waiting 15 real minutes. Main menu 7 moves the clock, and the scheduler runs every simulated
  minute. Services take the time as a parameter (`now`), so the tests use fixed times.
- **How is the fee computed?** See §5. Bug 2 was in it: a stay of exactly 24 h cost two daily
  caps (30 TND). Now each block of 24 h is capped, and three tests cover 23, 24 and 25 hours.
- **Why does `5.25` print with a dot on a French computer?** `Money.format` uses `Locale.ROOT`.
  Before, `%.2f` printed `5,25` next to `4.75` in the same line (bug 7).
- **Why `double` for money, not `BigDecimal`?** The course's main example uses `Double`, and
  every amount is rounded to the millime (`Money.round`). For real money `BigDecimal` would be
  the safer choice.
- **How does the system know a car really parked?** The entry only chooses the spot. The sensor
  event `CarDetected` makes it OCCUPIED (and uses up the reservation if the spot was RESERVED).
- **How does the forecast work?** The average of what happened at that hour on past days. 7 days
  are loaded at startup from a fixed typical day, so the result is the same at every run. The
  suggested price is only shown: changing the price during a stay is a harder rule.
- **Where is the revenue stored?** Each closed session keeps its exit time, fee and payment, so
  the closed sessions are the payment records. `revenueBetween` adds up the fees by exit day.
- **How is "Car park FULL" sent only once?** `SensorServiceImpl.handle` checks "was it full
  before this event?" and "is it full after?". It alerts only when the answer changes to full.

**Tests**

- **What does Mockito do in your tests?** In `AccessServiceImplTest` the 6 dependencies are
  `@Mock`s. `when(...).thenReturn(...)` gives their answers. `verify(billingService, never()).pay(...)`
  proves nobody is charged when the wallet is refused. `@Captor` reads the session that was saved.
- **`thenThrow` is not on the slides.** It is the `when(...)` form of `doThrow`, which is.
- **Why are some service tests without mocks?** `ReservationServiceImplTest` and
  `SensorServiceImplTest` use the real in-memory repositories: the rule being tested *is* the
  link between the reservation and the spot status, so mocking it would test nothing.

**Scope**

- **Why no database?** JDBC was not in the course, so the storage is in memory, behind
  repository interfaces. A JDBC version would be one new class per repository.
- **What did you leave out, and why?**
  - F6.4 monthly pass: it needs subscription tariffs, validity dates and a new entry rule.
  - "Barrier blocked": there is no barrier hardware.
  - The occupancy report per day.
  - Changing a reservation: cancel it and reserve again.
  - Detecting a silent sensor by timeout.

  `PLAN.md` §2 gives the reason for each choice.
- **Which bugs did you find?** The audit (`STATUS.md` §3) found 8 bugs, all fixed (`STATUS.md`
  says how):
  - a menu crash
  - a staff account that overwrote another account
  - a closed spot that a sensor could change
  - reservations used up at the entry whatever their time
  - the same plate entering twice
  - the 24 h cap
  - mixed decimal separators
  - a repeated FULL alert

## 9. Limits and roadmap

Limits: one car park; data in memory; passwords stored as typed (a real system would hash
them); the sensors, camera and payment gateway are simulated from the menus; console only.

- [ ] Replace in-memory storage with JDBC (H2 embedded)
- [ ] Sensor simulator as a background (virtual) thread, or real ESP32 sensors over MQTT
- [ ] JavaFX dashboard or REST API (Spring Boot)
- [ ] Monthly subscriptions (F6.4)

Project files: `PLAN.md` (the approved plan, feature by feature), `STATUS.md` (progress, bugs,
changes of each step), `COURSE_NOTES.md` (what the course covers).

## Git workflow

- `main` stable · `develop` integration (every build step is committed on `develop`, then merged into `main`)
- One issue per functionality (F1.1 … F8.2), labelled by module
- Milestones: Sprint 1 (M1–M3), Sprint 2 (M4–M6), Sprint 3 (M7–M8)
- History: one commit per build step on `develop` (`Step 0` … `Step 9`, see `git log`)

## Author

Mohamed Aziz Yahyaoui — [GitHub](https://github.com/MedAzizYahyaoui01)
