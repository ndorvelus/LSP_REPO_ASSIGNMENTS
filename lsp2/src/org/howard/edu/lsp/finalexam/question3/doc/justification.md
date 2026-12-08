# Question 3, Part C – Justification of the Proposed Design

The CRC design in `design.md` fixes each deficiency identified in `evaluation.md`. It keeps the same rates, discounts, error message, output and file format.

## 1. God class / low cohesion → one responsibility per class

The six jobs of `processReservation()` are now spread across cards whose responsibilities fit in a few lines:

| Job | Class |
|---|---|
| Rate lookup and base cost | `Facility` and its subclasses |
| Discount | `DiscountPolicy` implementations, applied through `Requester` |
| Total cost | `Reservation` |
| Confirmation output | `ConfirmationPrinter` |
| Saving | `ReservationRepository` / `FileReservationRepository` |
| Notifying | `ConfirmationNotifier` / `EmailConfirmationNotifier` |
| Ordering the steps and timestamp | `ReservationService` |

Each class now has one reason to change (SRP, Riel H3.2):

- a new rate touches only one `Facility` subclass;
- switching to a database touches only a new `ReservationRepository` implementation.

Because `Reservation` calculates and keeps its own total, the cost can be reused. For example, a price quote no longer requires writing a file or printing a confirmation, which was impossible when the total was a local variable.

## 2. Public data → encapsulated objects

Every card says "know and protect" its data. In the proposed classes:

- `Requester`, `Facility` and `Reservation` receive their values through constructors and keep them private;
- `Reservation`'s requester, facility and hours are set once.

Other classes can no longer put a reservation into an invalid state or change it during processing, and the internal representation can change without breaking clients (Riel H2.1).

## 3. Missing abstractions → `Requester`, `Facility`, `Reservation`

The flattened fields become the three key abstractions of the domain:

- `Requester` owns name, e-mail and discount policy;
- `Facility` owns name and hourly rate;
- `Reservation` links them for a number of hours.

Data now sits with the behavior that uses it (Riel H2.8, H2.9):

- the facility knows its own rate;
- the requester applies its own discount;
- the reservation computes its own total.

A requester or facility is one object that can be shared by many reservations instead of being copied into each one.

## 4. Type codes and `if/else` chains → polymorphism

- The facility `if/else` chain is replaced by the `Facility` hierarchy (`Classroom`, `ConferenceRoom`, `Auditorium`), each supplying its own rate.
- The requester chain is replaced by the `DiscountPolicy` Strategy family (`StudentDiscount`, `FacultyDiscount`, `NoDiscount`).
- `Reservation` calls `facility.baseCost(hours)` and `requester.applyDiscount(...)` without knowing the concrete types.

Adding a "LAB" facility or "STAFF" requester means adding a new subclass or policy class. The only existing code to touch is a single mapping line in `FacilityFactory` or `DiscountPolicyFactory`, which are the one place type names from the outside world are translated into objects. `Reservation` and `ReservationService` never change (OCP). The magic numbers now each live in exactly one class with a clear name.

## 5. Concrete infrastructure → interfaces and injection

`ReservationService` collaborates with the **interfaces** `ReservationRepository` and `ConfirmationNotifier` and with an injected `Clock`, not with `FileWriter`, `System.out` and `LocalDateTime.now()` (DIP):

- the file name and record format are isolated in `FileReservationRepository`;
- e-mail delivery is isolated in `EmailConfirmationNotifier`.

Switching to a database or to SMS is a new implementation class with no change to the business classes. In tests, in-memory fakes and a fixed clock can be passed in, so the pricing and workflow can be checked without touching the disk or console. Each domain class has few collaborators (`Facility` and the discount policies have none), keeping coupling low (Riel H4.1).

## 6. Embedded failure and notification policy → owned by the coordinator

`FileReservationRepository` is responsible for file I/O errors, and `ReservationService` owns the workflow. The decision of whether a failed save should stop the notification is made in one visible place, separate from pricing, and can change without touching any domain class.

## Overall

The original single class becomes small, cohesive classes that model the domain (requester, facility, reservation), use polymorphism instead of type conditionals, and depend on abstractions for output, storage and notification. The behavior is preserved, but each future change (a new facility, a new discount category, a new storage or notification channel) is now a local, additive change instead of an edit to one fragile method.
