# SmartPark — Intelligent Parking System

Java 21 project for the *Project evaluation* of the Java course (École Polytechnique Internationale, IRM).

SmartPark manages a car park in real time: live map of free spots (sensors), reservations,
automatic entry/exit by licence plate, fee calculation with peak hours, payment, occupancy
statistics and an availability forecast.

## Run it

Requirements: JDK 21+ (`JAVA_HOME` must point to it). Maven is not needed: the
Maven Wrapper (`mvnw` / `mvnw.cmd`) downloads Maven 3.9.9 on first run.

```bash
./mvnw test                                     # run the unit tests
./mvnw compile exec:java -Dexec.args="--demo"   # scripted scenario (workflows 6.1 and 6.2)
./mvnw compile exec:java                        # interactive menu
```

On Windows (cmd / PowerShell) use `mvnw.cmd` instead of `./mvnw`.

Storage: in memory (no database).

Without Maven:

```bash
javac -d out $(find src/main -name "*.java")
java -cp out tn.epi.smartparking.SmartParkApplication --demo
```

## Packages

Layered, as in the course examples (work in progress, see `PLAN.md` and `STATUS.md`):

| Package | Content |
|---|---|
| `model` | records, enums, sealed interfaces, `ParkingSpot`, `Money` (prints amounts) |
| `repository` | storage interfaces: `UserRepository`, `SpotRepository`, `ReservationRepository`, `SessionRepository` |
| `repository.impl` | their in-memory versions (`InMemoryUserRepository`, …) |
| `service` | one interface per module (`UserService`, …) + `SchedulerService` (the timed jobs) |
| `service.impl` | their implementations (`UserServiceImpl`, …) |
| `controller` | console menus: `MainController`, `DriverController`, `AgentController`, `AdminController`; `ConsoleView` prints; `DemoScenario` = `--demo` |
| `simulation` | `SimulatedClock`, `SensorSimulator`: stand-ins for real time and real sensors |
| `config` | `SampleData`: the car park (20 spots) and the accounts loaded at startup |
| (root) | `SmartParkApplication`: `main`, creates the objects |

Sample accounts: `admin@smartpark.tn / admin123`, `agent@smartpark.tn / agent123`,
`sami@mail.tn / sami123` (driver, plate `123 TU 4567`).

## Modules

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

## Actors

Human: **Visitor**, **Driver**, **Parking agent**, **Administrator**.
System: **Spot sensor**, **Plate camera (ANPR)**, **Payment gateway**, **Scheduler**.

## Java 21 features used

- **Records** — `User`, `Reservation`, `Tariff`, `SensorEvent.*`, `ParkingSession.*`
- **Sealed interfaces** — `SensorEvent`, `ParkingSession`, `PaymentMethod`
- **Pattern matching for `switch` + record patterns** — `SensorService.handle`, `BillingService.pay`
- **Guarded patterns (`when`)** — refusing a cash payment that is too small
- **Text blocks, `String.formatted`, `Stream.toList()`**

## Business rules

- A spot is in one of 4 states: `FREE`, `RESERVED`, `OCCUPIED`, `OUT_OF_SERVICE`.
- A reservation holds the spot 15 minutes after its start time, then expires.
- Fee: 1.50 TND per started hour, ×1.5 during peaks (08:00–10:00, 17:00–19:00),
  first 15 minutes free, capped at 15 TND per day.
- Forecast at hour *h* = average occupancy of past snapshots taken at hour *h*.

## Git workflow

- `main` stable · `develop` integration · `feature/<module>` per module
- One issue per functionality (F1.1 … F8.2), labelled by module
- Milestones: Sprint 1 (M1–M3), Sprint 2 (M4–M6), Sprint 3 (M7–M8)

## Roadmap

- [ ] Replace in-memory storage with JDBC (H2 embedded)
- [ ] Sensor simulator as a background thread (today: a console menu), or real ESP32 sensors over MQTT
- [ ] JavaFX dashboard or REST API (Spring Boot)
- [ ] Monthly subscriptions (F6.4)

## Author

Mohamed Aziz Yahyaoui — [GitHub](https://github.com/MedAzizYahyaoui01)
