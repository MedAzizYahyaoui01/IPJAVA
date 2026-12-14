# SmartPark: project status

## Progress (plan: `PLAN.md` §5)

| Step | State | Tests | Notes |
|---|---|---|---|
| 0. Restructure in the teacher's style | ✅ done 2026-12-13 | 12 / 12 pass | No logic change: the `--demo` output is identical, line for line, to before |
| 1. M1 Users & authentication | ✅ done 2026-12-13 | 25 / 25 pass | Login + one menu per role; checked with a scripted console session |
| 2. M2 Parking infrastructure | ✅ done 2026-12-13 | 38 / 38 pass | State rules of 6.3 in one place; agent and admin options checked with a scripted console session |
| 3. M3 Sensors | ✅ done 2026-12-13 | 43 / 43 pass | Sensor simulator menu; checked with a scripted session that fills all 20 spots |
| 4. M4 Reservation | ✅ done 2026-12-13 | 54 / 54 pass | Reserve, remind, use, cancel, expire; checked with a scripted session on the simulated clock |
| 5. M5 Access control | ✅ done 2026-12-13 | 64 / 64 pass | Entry → spot → exit → payment → barrier; checked with a scripted session and the demo |
| 6. M6 Billing & payment | ✅ done 2026-12-13 | 70 / 70 pass | Card, cash, wallet; invoice; bugs 2 and 7 fixed; checked with the demo and a scripted session |
| 7. M7 Analytics | ✅ done 2026-12-13 | 76 / 76 pass | Statistics screen (agent), revenue report (admin), 7 days of sample history; checked with the demo and a scripted session |
| 8. M8 Notifications | ✅ done 2026-12-13 | 79 / 79 pass | Alerts list (agent), messages (driver), every trigger checked; demo and a scripted session |
| 9. README + teacher Q&A | ✅ done 2026-12-13 | 79 / 79 pass | README rewritten; its demo scenario was played through the menus, and its build commands were run |

### Features now (only the ones changed since the audit; the rest are as in §5 below)

| Code | Status | Where |
|---|---|---|
| F1.1 Create a driver account | DONE | Main menu 4 → `UserService.saveUser` (checks in the `User` record) |
| F1.2 Log in / log out | DONE | Main menu 5 → `UserService.login`; menu 0 = log out |
| F1.3 Manage vehicles | DONE (simplified: add a plate) | Driver menu 6 → `UserService.addPlate`, `User.withPlate` |
| F1.4 Staff accounts and roles | DONE (simplified: create + list, no role change) | Admin menu 11, 12 |
| F2.1 Car parks, levels, zones | DONE (simplified: one car park, built at startup) | `SampleData.loadSpots` |
| F2.2 Add / remove spots | DONE | Admin menu 13, 14 → `ParkingService.addSpot`, `removeSpot` (only a FREE or OUT_OF_SERVICE spot) |
| F2.3 Define tariffs | DONE (simplified: hourly rate + daily cap) | Admin menu 15 → `BillingService.getTariff`, `updateTariff`, `Tariff.withPrices` |
| F2.4 Spot out of service | DONE | Agent menu 2, 3 → `ParkingService.putOutOfService`, `putBackInService` |
| F3.1 Real-time spot status | DONE | Main menu 6 (sensor simulator) → `SensorSimulator` → `SensorService.handle`: switch with `when` guards; ignored events are reported |
| F3.3 Sensor fault | DONE (simplified: the fault is sent from the simulator, no timeout detection) | Simulator option 3 → spot OUT_OF_SERVICE + agent alert |
| F4.1 Search free spots | DONE (simplified: by type, now; forecast for the chosen hour) | Driver menu 1 → `ParkingService.findFreeSpots`, `AnalyticsService.forecast` |
| F4.2 Reserve (held 15 min after start) | DONE (start today, within 24 h; one reservation per plate; no end time, as in the spec) | Driver menu 2 → `ReservationService.reserve`. A spot that is not free → the free spots of the same type are suggested (workflow 6.2, "spot free? no") |
| F4.3 Cancel or modify | DONE (simplified: cancel; modify = cancel + reserve again) | Driver menu 4 (own), agent menu 5 (any) → `ReservationService.cancel` |
| F4.4 Expire automatically | DONE | Main menu 7 (advance time) → `SchedulerService` → `ReservationService.expireOverdue` every simulated minute |
| F5.1 Plate at the entry, barrier opens | DONE | Main menu 2 → `AccessService.enter`: sends the car to its reserved spot (if it arrives within 15 min of the start) or to the first free standard spot; the simulator parks it |
| F5.2 Visitor ticket | DONE | Same: unknown plate → ticket `T...` |
| F5.3 Record the exit | DONE | Main menu 3 → `computeExitFee`, then `exit(plate, payment, now)`: payment first, then the session closes; the simulator frees the spot |
| F5.4 Manual barrier | DONE (simplified: an alert to the agents, no real barrier) | Agent menu 6 → `AccessService.openBarrierManually` |
| F6.1 Compute the fee | DONE | `BillingService.computeFee`: started hours, peak x1.5, each block of 24 h capped at the daily cap |
| F6.2 Pay (card, cash, wallet) | DONE (simulated gateway: a card is always accepted) | Exit (main menu 3) → `BillingService.pay`: sealed switch with a `when` guard for cash; the wallet only for the plate owner (`AccessServiceImpl.exit`, record pattern in `instanceof`) |
| F6.3 Invoice | DONE (console) | `ParkingSession.Closed.invoice()`, printed at the pay station; a registered driver also gets it as a notification |
| F6.4 Monthly pass | DROPPED (see `PLAN.md` §2) | — |
| F7.1 Occupancy statistics | DONE (simplified: now, per zone, average per hour; no per-day report) | Agent menu 7 → `AnalyticsService.occupancyRate`, `occupancyByZone`, `forecast` |
| F7.2 Revenue report per period | DONE | Admin menu 16 (first and last day, Enter = today) → `AnalyticsService.revenueBetween`, `totalRevenue`, from the closed sessions |
| F7.3 Availability forecast | DONE | Agent menu 7 and driver search → `AnalyticsService.forecast` = average of the snapshots at that hour (sample history + one snapshot per simulated hour + one per sensor event) |
| F7.4 Dynamic pricing | DONE (suggested only, not applied) | Agent menu 7 → `AnalyticsService.suggestedMultiplier`: x1.5 from 80 %, x1.2 from 60 % |
| F8.1 Driver messages | DONE (console, kept) | Printed when sent; driver menu 7 "My messages" → `NotificationService.findMessagesOf`. Triggers: see the table below |
| F8.2 Agent alerts | DONE (console, kept; "barrier blocked" dropped) | Printed when sent; agent menu 8 "Alerts" → `NotificationService.findAgentAlerts`. Triggers: see the table below |
| F3.2 Live map | DONE | Menu option 1 everywhere → `ConsoleView.printLiveMap`: one line per level and zone, free count per zone |

### Every message trigger (M8, checked in step 8)

Each message has the time of the simulated clock (`Notification` record).

| To | When | Sent by | Test |
|---|---|---|---|
| Driver | Reservation confirmed | `ReservationServiceImpl.reserve` | `ReservationServiceImplTest.reserve_shouldSendTheConfirmationToTheDriver` |
| Driver | Reminder, 15 min before the start (once) | `SchedulerService` → `ReservationServiceImpl.sendReminders` | `ReservationServiceImplTest.sendReminders_shouldRemindOnlyOnce_whenCalledEveryMinute` |
| Driver | Reservation expired (no-show after 15 min) | `SchedulerService` → `ReservationServiceImpl.expireOverdue` | `ReservationServiceImplTest.expireOverdue_shouldFreeSpotAndTellDriver_whenDriverDoesNotComeWithin15Minutes` |
| Driver | Reservation cancelled (by the driver or an agent) | `ReservationServiceImpl.cancel` | `ReservationServiceImplTest.cancel_shouldRefuseAnotherDriver_butAllowAnAgent` |
| Driver | Reservation cancelled: the spot's sensor broke | `SensorServiceImpl.handle` → `ReservationServiceImpl.cancelReservationOn` | `SensorServiceImplTest.handle_shouldCancelTheReservationAndTellTheDriver_whenAReservedSpotBreaks` |
| Driver | Invoice at the exit | `AccessServiceImpl.exit` | `AccessServiceImplTest.exit_shouldAcceptTheOwnersWallet_andSendTheInvoice` |
| Agents | Sensor fault | `SensorServiceImpl.handle` | `SensorServiceImplTest.handle_shouldPutSpotOutOfServiceAndAlertAgents_whenSensorFails` |
| Agents | Car park FULL (once, when it becomes full) | `SensorServiceImpl.handle` | `SensorServiceImplTest.handle_shouldAlertFullOnlyOnce_whenCarParkStaysFull`, `handle_shouldAlertFullAgain_whenAnAgentReopenedASpotInBetween` |
| Agents | Barrier opened by hand | `AccessServiceImpl.openBarrierManually` | `AccessServiceImplTest.openBarrierManually_shouldTellTheAgents` |
| Agents | Barrier blocked | — dropped: there is no barrier hardware. A refused payment keeps the barrier closed and is shown at the pay station | — |

### Bugs from the audit (§3)

| # | State |
|---|---|
| 1 Menu crash | ✅ fixed in step 1: `MenuController.loop` catches the error and prints its message. The demo runs only with `--demo`, always on fresh data |
| 6 `createStaff` overwrote an account | ✅ fixed in step 1: every account goes through `saveUser`, which refuses a used email or plate |
| 3 Sensor moves a spot that is OUT_OF_SERVICE | ✅ fixed: in step 2 `ParkingSpot.changeStatus` started refusing illegal moves; in step 3 `SensorServiceImpl.handle` ignores every car event on a closed spot (only the agent reopens it), and a "car left" on a RESERVED spot keeps the reservation |
| 8 "Car park FULL" repeated after every event | ✅ fixed in step 3: the alert is sent only by the event that takes the last free spot |
| 4 Reservation used up at the entry whatever its time, spot stuck RESERVED | ✅ fixed in step 4: the entry barrier no longer touches reservations. A reservation ends when its car is detected on its spot (`useReservationOn`, called by the sensor service), or by cancel, expiry or a sensor fault. So a spot is never stuck: no car on it 15 min after the start → FREE |
| 5 Same plate entering twice replaced its session | ✅ fixed in step 5: `enter` refuses a plate that has an active session ("already inside") |
| 2 Daily cap off by one (24 h → 30.00) | ✅ fixed in step 6: the cap applies to each block of 24 hours, so 24 h → 15.00 and 25 h → 15.00 + the 25th hour |
| 7 Mixed decimal separators (`5,25` and `4.75`) | ✅ fixed in step 6: every amount goes through `Money.format` (`Locale.ROOT`), on every computer `5.25 TND` |

### Points noted for later steps
- ~~Step 4: closing a reserved spot~~ ✅ solved in step 4: an agent must cancel the reservation first (the driver is told); a sensor fault on a reserved spot cancels it and tells the driver.
- ~~Step 5: tell a driver with a reservation where their spot is~~ ✅ done in step 5.
- ~~Step 6 (bug 7): prices print with a comma~~ ✅ fixed in step 6.

### Step 9 changes (README)
- `README.md` rewritten:
  - build and run (Bash and Windows, IntelliJ, without Maven) and the sample accounts
  - a 28-step demo scenario through the menus (workflows 6.1 and 6.2, a no-show, the admin)
  - how the code is organised, with the path of one exit through the layers
  - a table F1.1 … F8.2 → status, menu, class and method
  - the business rules, the Java features with where they are used, and the tests per class
  - likely teacher questions with short answers
  - limits and roadmap
- Checks:
  - The demo scenario was played as a script through the menus, step by step.
  - `mvnw compile exec:java` (with typed input), `--demo` and `mvnw test -Dtest=...` were run as
    written.
  - Each class, method, test name and menu number in the README was checked against the code.
- One small code change, found while writing the scenario: workflow 6.2 has a "spot free? no →
  suggest another" box, but the driver only got the error. `DriverController.reserve` now prints
  the free spots of the same type when the chosen spot is taken (controller only, no rule change).
- `STATUS.md`: F1.3 is driver menu 6 (was written 2).
- After the merge into `main`: the Windows commands are `.\mvnw.cmd` (PowerShell refuses
  `mvnw.cmd` without `.\`; checked in cmd and PowerShell), and the Git workflow line says what
  was really done (steps on `develop`, merged into `main`; no feature branches).

### Step 8 changes (M8)
- New record `model/Notification` (time, to, text). `to` is a driver email, or `AGENTS` for an
  alert. `toString()` gives one line, e.g. `26/10 09:30 [AGENT ALERT] Sensor fault on L2-A-05: no signal`.
- `NotificationServiceImpl` gets the `SimulatedClock` (the time of each message) and keeps a
  `List<Notification>`. New methods: `findAllNotifications`, `findAgentAlerts`, `findMessagesOf(email)`
  (a stream `filter`). The method names that send did not change, so no service had to change.
- Agent menu 8 "Alerts", driver menu 7 "My messages" (`ConsoleView.printNotifications`).
- The clock is created first in `SmartParkApplication`, so the notification service can use it.
  In `--demo` it starts at `DemoScenario.START` (26/10 08:30) and the demo moves it forward
  with `at(hh, mm)`, so the times of the messages match the story. The sample history is
  then the 7 days before the demo day. The demo ends with the alert list and Lina's messages.
- Every trigger was checked (table above); 1 test was missing (the booking confirmation) and is added.
- Tests: `NotificationServiceImplTest` (2): alert list with the clock time, a driver's messages
  only; `ReservationServiceImplTest` +1 (confirmation) and the agent cancel test also checks
  the message. The other tests use `findAgentAlerts` / `findMessagesOf` instead of `sent()`.

### Step 7 changes (M7)
- `AnalyticsServiceImpl` now also gets the `SessionRepository`: the revenue is the sum of the fees
  of the closed sessions (`instanceof ParkingSession.Closed closed`). `revenueBetween(from, to)`
  (both days included, IAE if from is after to) and `totalRevenue()`. The revenue counter in
  `BillingService` is removed, so there is one source for the revenue.
- `occupancyByZone()`: one rate per zone in a `LinkedHashMap` (order of the live map). The rate
  helper counts OCCUPIED + RESERVED over the spots that are not OUT_OF_SERVICE.
- `ParkingSpot.getZoneId()` ("L1-A"), used by the live map and the statistics.
- `SampleData` loads 7 past days, one snapshot per hour, from a fixed typical day (weekends at
  half). No random numbers, so the screens are the same at every run. The suggested peaks
  (x1.2 at 8h and 17h, x1.5 at 9h and 18h) match the tariff's peak windows.
- Agent menu 7 "Statistics and forecast": occupancy now and per zone, then the 24 hours with the
  forecast, a `#` bar and the suggested multiplier. The admin inherits it.
- Admin menu 16 "Revenue report": first and last day (`MenuController.readDate`, Enter = today
  on the simulated clock), then the revenue of the period and since the start.
- `--demo`: the M7 line shows the forecast at 9h, the suggested price and the revenue of the day.
- Tests: `AnalyticsServiceImplTest` (6): rate with OUT_OF_SERVICE ignored, rate per zone,
  forecast = average (empty without data), suggested multiplier, revenue of a period (an active
  session does not count), first day after the last day.

### Step 6 changes (M6)
- `computeFee` (bug 2): the hours are added up day by day, and each block of 24 hours is capped at
  the daily cap. Before, `hours / 24` counted a second day for a stay of exactly 24 h.
- New `model/Money`: `format` (always `5.25 TND`, `Locale.ROOT`) and `round`. Used for every amount:
  payments, errors, invoice, tariff, demo (bug 7). A test sets a French locale to prove it.
- `BillingService.pay` returns how it was paid (`card ****1234`, `cash, change 4.75 TND`,
  `SmartPark wallet of ...`); the error for too little cash shows both amounts.
- Wallet rule (F6.2) in `AccessServiceImpl.exit`: only the owner of the plate can pay with their
  wallet, checked with a record pattern in `instanceof`. `Wallet` needs an email.
- Invoice (F6.3): `ParkingSession.Closed.invoice()` (number = ticket id, plate, spot, entry, exit,
  duration, amount, payment). Printed at the exit; a registered driver also gets a notification.
  `Closed.payment` is renamed `paidBy`.
- The closed sessions are the revenue records: each one has its exit time and fee (used in step 7).
- Exit menu: 1 card, 2 cash, 3 SmartPark wallet. The tariff view prints the peak windows.
- `--demo`: the visitor's wallet and 2 TND cash are refused, 10 TND gives an invoice; Lina pays
  with her wallet; the 24 h and 25 h fees are shown.
- Tests: +2 in `BillingServiceImplTest` (24 h, 25 h), +2 in `AccessServiceImplTest` (wallet refused
  for a visitor, owner's wallet + invoice sent), `MoneyTest` (1), `ParkingSessionTest` (1).

### Step 5 changes (M5)
- `ParkingSession` (sealed): `Active` and `Closed` now keep the `spotId` the car was sent to;
  `Active.close(exit, fee, payment)` gives the `Closed` record. `Closed.payment` is the payment line.
- New `SessionRepository` + `InMemorySessionRepository` (by ticket id; the Closed session replaces the
  Active one). `findActiveByPlate` uses pattern matching for `instanceof`.
- `AccessService`: `enter` refuses a plate already inside (bug 5) and refuses entry when no standard
  spot is free ("Car park FULL"); `computeExitFee`; `exit(plate, payment, now)` takes the payment
  first, so a refused payment keeps the session open and the barrier closed; `openBarrierManually`.
- Spot choice at the entry: the reserved spot if the car arrives from 15 min before to 15 min after
  the start (`Reservation.isInArrivalWindow`), otherwise the first free STANDARD spot. Disabled,
  electric and motorbike spots are only given through a reservation.
- `PaymentMethod.Card` checks its 4 digits, `Cash` a positive amount.
- Main menu renumbered in the plan's order: 1 live map, 2 entry barrier, 3 exit barrier, 4 register,
  5 log in, 6 sensor simulator, 7 advance time. Exit asks card (4 digits) or cash (wallet: step 6).
  Agent menu 6: open the barrier manually.
- `--demo`: Lina is sent to her reserved spot, the visitor to the first free standard spot, the same
  plate is refused at the entry, 2 TND cash is refused at the exit, 10 TND is accepted.
- Tests: `AccessServiceImplTest` (8, Mockito with 6 mocks and a `@Captor`),
  `InMemorySessionRepositoryTest` (1), +1 in `ReservationServiceImplTest` (arrival window).

### Step 4 changes (M4)
- One rule makes everything simple: **a reservation is active exactly while its spot is RESERVED.**
  It ends when its car parks on it (used), when it is cancelled, when it expires (no-show), or when
  its spot's sensor breaks. In the last three cases the spot goes back to FREE and the driver is told.
- `Reservation` record: `id`, `driverEmail`, `plate`, `spotId`, `start`. No end time (the spec:
  "held 15 minutes after the start time"; the driver pays for the real stay). `heldUntil()`,
  `isExpired(now)`, `isStartingSoon(now)`.
- New `ReservationRepository` + `InMemoryReservationRepository` (ids 1, 2, 3, ... like users).
- `ReservationService`: `reserve(driver, plate, spot, start, now)` checks: own plate, start not past
  and within 24 h, one reservation per plate, spot FREE. `cancel(id, user)`: drivers only their own.
  `useReservationOn` / `cancelReservationOn` are called by the sensor service. `sendReminders` uses a
  `Set` of reminded ids (`Set.add` returns false the second time).
- New `SchedulerService` (the spec's "Scheduler" actor): `advanceTime(minutes)` moves the
  `SimulatedClock` one minute at a time and runs the jobs at each minute (reminders, expiry), plus
  an occupancy snapshot each full hour (F7.3).
- `ParkingService.findFreeSpots(type)`; `putOutOfService` refuses a RESERVED spot.
- `AccessService` no longer depends on `ReservationService` (it used up reservations: bug 4).
- Menus: main 5 "Advance time" (the time is shown in the title); driver 1 search, 2 reserve,
  3 my reservations, 4 cancel; agent 4 reservations, 5 cancel any. `MenuController.readTime`
  accepts `9:30` and `09:30`; `toSpotType` is shared by the admin and driver menus.
- `--demo`: Lina's reservation is used when her car parks; Sami's gets a reminder, then expires.
- Tests: `ReservationServiceImplTest` 4 → 9, `SchedulerServiceImplTest` (2, Mockito), +3 in
  `SensorServiceImplTest`, +2 in `ParkingServiceImplTest`.

### Step 3 changes (M3)
- `SensorService.handle` returns `boolean`: `false` when the event is ignored. The rules are the
  `when` guards of the switch on the sealed `SensorEvent`: a car arrives on a FREE or RESERVED
  spot, a car leaves an OCCUPIED spot, a fault closes any spot that is not already closed.
  Everything else (closed spot, "car left" on a reserved spot, a repeated event) is ignored.
- "Car park FULL": sent when the event took the last free spot (count before and after), so it is
  sent once, and again if the car park fills up again later. No flag to keep in sync.
- New package `simulation`: `SimulatedClock` (starts at the real time; step 4 adds "advance time")
  and `SensorSimulator` (creates the events a real sensor would send).
- `SimulatorController`: main menu 4. 1 car arrives, 2 car leaves, 3 sensor stops working, 4 live map.
- Tests: +4 in `SensorServiceImplTest` (closed spot ignores cars, reserved spot kept, full alert
  once, full alert again after an agent reopened a spot), `SensorSimulatorTest` (1, Mockito).

### Step 2 changes (M2)
- `SpotStatus.canMoveTo(next)`: the table of section 6.3, as an arrow `switch` on the enum with no
  `default` (the compiler checks that each state is handled).
- `ParkingSpot`: built from level, zone, number, type (the id `L1-A-03` is computed and the values
  checked). `setStatus` is gone: `changeStatus(next)` is the only way, and it throws
  `IllegalStateException` for a move the table does not allow.
- `ParkingLot` is replaced by `SpotRepository` + `InMemorySpotRepository` (a `TreeMap`, so spots stay
  sorted by id) and `ParkingService` + `ParkingServiceImpl`. The sensor, reservation and analytics
  services now change and read spots only through `ParkingService`.
- `putBackInService` only accepts an OUT_OF_SERVICE spot: OCCUPIED → FREE is allowed by 6.3, but
  that is the sensor's job, not the agent's.
- `Tariff` checks its values; `withPrices` returns a new tariff. `BillingService` has
  `getTariff` / `updateTariff`.
- Menus: agent 2 (out of service), 3 (back in service); admin 13 (add spot), 14 (remove spot),
  15 (tariff). `MenuController.readInt` / `readDouble` turn "abc" into a clear message.
- The `--demo` now also puts L2-A-05 back in service after the sensor fault.
- Tests: `SpotStatusTest` (2), `ParkingSpotTest` (3), `InMemorySpotRepositoryTest` (1),
  `ParkingServiceImplTest` (6, with Mockito), +1 in `BillingServiceImplTest`. The reservation and
  sensor tests now use a real `ParkingServiceImpl` instead of `ParkingLot.demo()`.

### Step 1 changes (M1)
- `User` record: `id`, `firstName`, `lastName`, `email`, `phone`, `password`, `role`, `plates`.
  Its compact constructor applies the rules of the course's `User` entity (names 2–50 characters,
  valid email, phone pattern) and normalizes plates (`" 123 tu 4567"` → `"123 TU 4567"`).
- New `UserRepository` + `InMemoryUserRepository` (gives ids like a database IDENTITY column).
- `UserService`: `findAllUsers`, `findUserByPlate`, `saveUser`, `login`, `addPlate`, in her style.
  A plate can belong to one account only.
- Controllers: `MenuController` (parent class with the common loop), `MainController`,
  `DriverController`, `AgentController`, and `AdminController extends AgentController` (an admin
  has every right of an agent). `ConsoleView` prints, `DemoScenario` holds the `--demo`.
  `ConsoleController` is removed.
- `config/SampleData`: admin, agent, driver accounts; their logins are printed at startup.
- `Role.includes` removed (the inheritance of the admin menu does that job).
- Tests: `UserTest` (4), `InMemoryUserRepositoryTest` (3), `UserServiceImplTest` (6, with Mockito).
- `pom.xml`: Mockito 5.11.0 (test). Surefire runs with `-XX:+EnableDynamicAgentLoading` to hide
  the JDK 21 warning that Mockito causes.

### Step 0 changes
- Packages by layer: `model` (12 classes), `service` (7 interfaces), `service.impl`
  (7 `…Impl` classes), `controller` (`ConsoleController`), and the root package
  (`SmartParkApplication`, which replaces `App`).
- `Snapshot` moved out of `AnalyticsService` into `model`. `occupancyRate` is now an instance
  method, because an interface method can't be static and overridden.
- Tests moved to `service/impl/…ImplTest`, renamed `method_shouldX_whenY`, written with
  `@BeforeEach`, Arrange/Act/Assert and AssertJ `assertThat`.
- `pom.xml`: H2 removed, AssertJ 3.26.0 added (test scope), `exec` main class updated.
- README: run commands and module table corrected (full rewrite in step 9).
- The bugs in §3 below are still open. Each one is fixed in the step listed in `PLAN.md` §5.

---

# Baseline audit (before any change)

Audit of the existing code against the spec, done 2026-12-13. Class and package names below
are the **old** ones (`auth.UserService`, `App`, …); step 0 moved them as described above.

- **Spec:** `C:\Users\MSI\Downloads\SmartPark_Project_Evaluation.pdf` (7 pages). It is *not* in
  the project folder: `Java/Project_evaluation.pdf` is only the teacher's 7-question template.
- **Code:** `src/` at the project root, package `tn.epi.smartparking`, branch `develop`
  (3 commits, last one 2026-11-15). 19 main classes + 3 test classes, about 960 lines.

Status words: **DONE** = works and matches the spec · **PARTLY** = some of it exists, or it
exists in a service but nothing in the app uses it · **MISSING** = no code ·
**BROKEN** = exists but gives wrong results in normal use.

## 1. Summary

- It **compiles** (JDK 21, Maven Wrapper 3.9.9), the **12 tests pass**, and the scripted
  demo (`--demo`) runs from start to end.
- **The interactive menu is almost empty**: live map, run demo, quit. Everything else can only
  be seen in the scripted demo, or is a service method that nothing calls.
- **No repository layer**: data is stored inside the services and in `ParkingLot`.
- **The spot state machine (6.3) is not enforced**: any code can set any status.
- Result for the 29 features: **9 DONE, 17 PARTLY, 3 MISSING, 0 BROKEN**. There are 8 bugs at
  the edges, listed in §3. Nothing is broken on the main path.

## 2. Build and tests

| Check | Result |
|---|---|
| `mvnw clean test` with JDK 21 | BUILD SUCCESS. 19 + 3 files compiled, **12 tests, 0 failures, 0 errors** |
| `mvnw compile exec:java -Dexec.args="--demo"` (README command) | Works |
| Interactive menu | Works (3 options), but crashes in one case, see bug 1 |
| `java` on PATH (JDK 17.0.12) | **Fails**: `UnsupportedClassVersionError` (class file 65 = Java 21). `JAVA_HOME` (already JDK 21) and the IntelliJ project SDK must point to JDK 21 |

Tests that exist: `BillingServiceTest` (6), `ReservationServiceTest` (4), `SensorServiceTest` (2).
No tests for `UserService`, `AccessService`, `AnalyticsService`, `ParkingLot`, or the spot state rules.

## 3. Bugs found

| # | Bug | Where | How I checked |
|---|---|---|---|
| 1 | Choosing "2. Run demo" twice **crashes the program**: `IllegalStateException: Email already used` is not caught. The menu has no error handling at all | `App.java:52`, `App.java:98` | Ran the menu with input `2, 2` → stack trace, exit code 1 |
| 2 | **Daily cap off by one**: a stay of exactly 24 h costs 30.00 TND instead of 15.00 (`days = hours / 24` counts a 2nd day) | `BillingService.java:39` | jshell: 23 h → 15.0, **24 h → 30.0**, 25 h → 30.0 |
| 3 | **Illegal state changes are accepted** (spec 6.3): a sensor event on an OUT_OF_SERVICE spot turns it OCCUPIED or FREE, but only an agent may bring it back. `ParkingSpot.setStatus` is public and is called from 5 places with no check | `ParkingSpot.java:28`, `SensorService.java:27-30` | jshell: OUT_OF_SERVICE + CarDetected → OCCUPIED; OUT_OF_SERVICE + CarLeft → FREE |
| 4 | At the entry, a reservation for the plate is used up **whatever its time** (tomorrow's booking counts today). After that it leaves the active list, so if the car parks elsewhere the spot stays RESERVED forever, because expiry no longer sees it | `ReservationService.checkIn` (l.56), `AccessService.enter` (l.29) | Reading the code |
| 5 | A plate that enters twice silently replaces its open session (no "already inside" check) | `AccessService.enter` (l.33) | Reading the code |
| 6 | `createStaff` does not check for an existing email, so it overwrites that account | `UserService.java:22` | Reading the code |
| 7 | Mixed decimal separators in the output: `Paid 5,25 TND by cash, change 4.75 TND`. `formatted`/`printf` follow the French locale, string concatenation does not | `BillingService.java:54`, `App.java:79` | Seen in the demo output |
| 8 | The "Car park FULL" alert is sent again on every sensor event while the car park stays full | `SensorService.java:38` | Reading the code |

Also unused: the H2 dependency in `pom.xml`. Never called by the app: `Role.includes`,
`UserService.login`, `createStaff`, `ParkingLot.freeSpots`, `removeSpot`,
`ReservationService.cancel`, `expireOverdue` (tests only), `activeReservations`,
`AccessService.vehiclesInside`, `AnalyticsService.suggestedMultiplier`, `addHistory`.

## 4. Architecture compared with the spec

| The spec asks for | What exists |
|---|---|
| Layers: model / repository / service / UI | One package per module (`auth`, `parking`, `sensor`, …), each mixing model and service. **No repository layer**: a `HashMap` in `UserService`, a `List` in `ReservationService`, a `Map` in `AccessService`, the spots inside `ParkingLot` |
| Console menu UI | `App.java`: 3-option menu + a scripted demo. No login, no menu per role |
| In-memory storage first, JDBC later | In memory. H2 is in the pom but unused |
| A sensor simulator | None. The demo builds sensor events by hand |
| Java 21: records, sealed interfaces, pattern-matching `switch`, record patterns | All present: 9 records, 3 sealed interfaces (`SensorEvent`, `ParkingSession`, `PaymentMethod`), 2 pattern switches (`SensorService.handle`, `BillingService.pay`), 1 `when` guard |

The teacher's conventions are not followed yet (see `COURSE_NOTES.md` §2): no `repository`
package, test names are not in the `method_should..._when...` form, and there are no
Arrange/Act/Assert sections.

## 5. Features, module by module

### M1 Users & authentication (`auth`: `User` record, `Role` enum, `UserService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F1.1 | Create a driver account | PARTLY | `UserService.register` | email, password, name, plates. No phone. Not reachable from the menu |
| F1.2 | Log in / log out | PARTLY | `UserService.login` | Returns `Optional<User>`. No logout, no "current user". Never called |
| F1.3 | Manage profile and vehicles | MISSING | — | `User` is immutable and there is no update method |
| F1.4 | Staff accounts and roles | PARTLY | `UserService.createStaff`, `Role` | Creates AGENT/ADMIN. No duplicate check (bug 6), no role change. `Role.includes` (admin has all agent rights) is never used |

### M2 Parking infrastructure (`parking`: `ParkingLot`, `ParkingSpot`, `SpotType`, `SpotStatus`; `billing.Tariff`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F2.1 | Car parks, levels, zones | PARTLY | `ParkingLot`, `ParkingLot.demo()` | One hard-coded car park (2 levels × 2 zones × 5 spots). Level and zone are just fields of a spot. No create/edit |
| F2.2 | Add / remove spots with a type | PARTLY | `ParkingLot.addSpot`, `removeSpot`, `SpotType` | 4 types OK. Not in the menu. Removing does not check that the spot is free |
| F2.3 | Define tariffs | PARTLY | `Tariff` record, `Tariff.standard()` | Hourly rate, daily cap, peak multiplier, free minutes. No subscription. Fixed at startup |
| F2.4 | Spot out of service | PARTLY | `ParkingLot.putOutOfService` | Putting a spot out of service works. Bringing it back is missing |

### M3 Sensors & monitoring (`sensor`: sealed `SensorEvent` = `CarDetected` / `CarLeft` / `SensorFault`, `SensorService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F3.1 | Receive a FREE / OCCUPIED event | DONE (bug 3) | `SensorService.handle` | Pattern `switch` with record patterns. Tested |
| F3.2 | Live map of free spots | DONE | `App.printMap`, `ParkingLot.count` | All spots + count per state. Not grouped by level/zone |
| F3.3 | Detect a faulty sensor, alert | PARTLY | `SensorEvent.SensorFault` | The fault is an explicit event, not detected from a missing signal. The alert is sent. Tested |
| — | Sensor simulator (spec §1) | MISSING | — | Events are built by hand in `App.demo` |

### M4 Reservation (`reservation`: `Reservation` record, `ReservationService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F4.1 | Search free spots by date, time, type | PARTLY | `ParkingLot.freeSpots(type)` | By type only. Never called |
| F4.2 | Reserve (held 15 min after start) | DONE | `ReservationService.reserve`, `Reservation.GRACE_PERIOD` | Tested. The spot is RESERVED from booking, whatever the start time |
| F4.3 | Cancel or modify | PARTLY | `ReservationService.cancel` | Cancel is tested but never called by the app. Modify is missing. An unknown id is silently ignored |
| F4.4 | Expire automatically | PARTLY | `ReservationService.expireOverdue` | Logic done and tested. Nothing calls it (no scheduler, not in the menu) |

### M5 Access control (`access`: sealed `ParkingSession` = `Active` / `Closed`, `AccessService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F5.1 | Read the plate at entry, open the barrier | DONE (bug 4, 5) | `AccessService.enter` | Known plate → session `S…`. Plate is a method argument. No test |
| F5.2 | Visitor ticket | DONE | `AccessService.enter` | Unknown plate → ticket `T…`. No test |
| F5.3 | Record the exit, close the session | DONE | `AccessService.exit` | Computes the fee. Does not wait for payment and does not know the spot. No test |
| F5.4 | Manual barrier (agent) | MISSING | — | |

### M6 Billing & payment (`billing`: `Tariff`, sealed `PaymentMethod` = `Card` / `Cash` / `Wallet`, `BillingService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F6.1 | Fee from duration, tariff, peak hours | DONE (bug 2) | `BillingService.computeFee` | Per started hour, ×1.5 in peak hours, first 15 min free, daily cap. 4 tests |
| F6.2 | Pay by card, cash or wallet | DONE | `BillingService.pay` | Record patterns + `when` guard. 2 tests. Card is always accepted (fake gateway) |
| F6.3 | Invoice | PARTLY | return value of `pay` | One receipt line. No invoice object, nothing is "sent" |
| F6.4 | Monthly pass | MISSING | — | |

### M7 Analytics & prediction (`analytics`: `AnalyticsService`, `Snapshot` record)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F7.1 | Occupancy per hour, day, zone | PARTLY | `AnalyticsService.occupancyRate` | Only the current overall rate (counts RESERVED as used) |
| F7.2 | Revenue per period | PARTLY | `BillingService.totalRevenue` | Total since startup, no period |
| F7.3 | Forecast (average of history) | DONE | `AnalyticsService.forecast` | Average of the snapshots taken at that hour. Snapshots are recorded only on sensor events. No test |
| F7.4 | Dynamic pricing suggestion | PARTLY | `AnalyticsService.suggestedMultiplier` | Computed, never shown or used |

### M8 Notifications (`notification`: `NotificationService`)
| Code | Feature | Status | Where | Notes |
|---|---|---|---|---|
| F8.1 | Remind the driver before start and expiry | PARTLY | `ReservationService` → `notifyDriver` | Booking confirmation and expiry notice. No reminder before the start |
| F8.2 | Alert agents: full, sensor down, barrier blocked | PARTLY | `SensorService` → `alertAgents` | Sensor fault and car park full (repeats, bug 8). Barrier blocked is missing |

## 6. Workflows and the state machine

| Spec | Status | Notes |
|---|---|---|
| 6.1 Parking session, entry to exit | PARTLY | Only in the scripted demo, not playable from the menu. Entry → session or ticket ✓, sensor → OCCUPIED ✓ (typed by hand), exit → fee ✓, payment ✓ but optional (exit does not wait for it), sensor → FREE ✓, invoice = one line |
| 6.2 Reservation | PARTLY | Reserve ✓, entry uses the reservation ✓. No reminder before start. Expiry works in tests but never runs in the app. "Show free spots with forecast" and "suggest another slot" are missing |
| 6.3 Spot states | PARTLY | The 4 states exist. FREE→RESERVED, FREE/RESERVED→OCCUPIED, OCCUPIED→FREE, RESERVED→FREE, any→OUT_OF_SERVICE work. **OUT_OF_SERVICE→FREE by an agent is missing**, and illegal moves are not refused (bug 3) |

Actors: `Role` has DRIVER, AGENT and ADMIN, and the Visitor has no account, as in the spec.
Nothing in the app checks roles.

## 7. Worth keeping

- The Java 21 parts: the 3 sealed interfaces with their records, the two pattern switches,
  and the `when` guard on cash payment.
- The fee algorithm and its 6 tests (only bug 2 needs fixing).
- The reservation and expiry logic with its 4 tests.
- Services take the time as a parameter (`LocalDateTime now`), which makes them easy to test.
- `ParkingLot.demo()` sample data (20 spots on 2 levels and 2 zones).
