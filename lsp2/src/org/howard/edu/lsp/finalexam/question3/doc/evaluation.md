# Question 3, Part A – Object-Oriented Design Evaluation of `ReservationProcessor`

`ReservationProcessor` is written in a procedural style inside an object-oriented language. It is one class with six public fields and one method, `processReservation()`, that does every step of the reservation process. The deficiencies below are tied to the principles and heuristics from class (Riel's heuristics, SOLID).

## 1. God class with low cohesion (Single Responsibility Principle; Riel H3.2 "Do not create god classes/objects in your system", H2.8 "A class should capture one and only one key abstraction")

`processReservation()` performs at least six unrelated jobs:

1. looks up the hourly rate for a facility type,
2. computes the base cost (`hourlyRate * hours`),
3. applies a requester discount,
4. formats and prints a confirmation to the console,
5. saves the record to `reservations.txt`,
6. "sends" a confirmation and logs the processing time.

Pricing, discount policy, presentation, persistence and notification are separate concerns that change for separate reasons. A new rate, a database instead of a text file, or e-mail instead of console output would each require editing this one method, and each edit risks breaking the others. Because all the work is in one method that returns `void`, no single piece can be reused. For example, other code cannot ask "what would this reservation cost?" without also writing a file and printing a confirmation.

The class name also signals the problem. Riel warns to be suspicious of classes named for an action (Manager, Processor, Driver) instead of a thing. `ReservationProcessor` is a *function* turned into a class, not a model of anything in the problem domain.

## 2. No encapsulation: all data is public (Riel H2.1 "All data should be hidden within its class")

`requesterName`, `requesterEmail`, `facilityName`, `facilityType`, `requesterType` and `hours` are all `public` and there is no constructor. Any code can:

- put the object in an invalid state (negative `hours`, `null` email, a misspelled facility type);
- change a field halfway through processing.

The class has no way to protect its own invariants. Clients also depend directly on field names and types, so changing the internal representation (for example, storing a `Facility` object instead of two strings) would break every client.

## 3. Missing key abstractions: requester, facility and reservation are flattened into one object (Riel H2.8, H2.9 "Keep related data and behavior in one place", H3.4 on non-communicating behavior)

The problem domain has three clear abstractions: the **person** making the request, the **facility** being reserved, and the **reservation** that links them for some number of hours. Here they are flattened into loose primitive fields on a processing class:

- `requesterName`, `requesterEmail` and `requesterType` belong to a requester;
- `facilityName` and `facilityType` belong to a facility.

Because these objects do not exist:

- a facility cannot know its own hourly rate;
- a requester cannot know its own discount;
- the same person's or room's data must be copied into every reservation, where it can become inconsistent;
- the computed `total`, the most important result, is a local variable that is thrown away when the method ends.

Data (the type fields) and the behavior that depends on it (rate and discount rules) are kept apart instead of together.

## 4. Type codes and conditional logic instead of polymorphism (Open/Closed Principle; Riel H5.12/H5.13 against explicit case analysis on type)

Facility type and requester type are represented as **string type codes** (`"CLASSROOM"`, `"STUDENT"`, ...) and handled with `if / else if` chains:

```java
if (facilityType.equals("CLASSROOM")) { hourlyRate = 50.0; } else if ...
if (requesterType.equals("STUDENT")) { total = total * 0.50; } else if ...
```

This is exactly the situation inheritance and polymorphism are meant to replace. The class is not open for extension and closed for modification:

- adding a "LAB" facility or a "STAFF" requester means editing the middle of `processReservation()`;
- any other code that needs the rate must copy the same chain, and copies drift apart.

The rates (50, 100, 250) and multipliers (0.50, 0.75) are hard-coded magic numbers buried in a method that also does I/O, so the business rules cannot be reused or changed on their own.

## 5. Tight coupling to concrete infrastructure (Dependency Inversion Principle; Riel H4.1 "Minimize the number of classes with which another class collaborates")

The business logic directly depends on low-level details:

- `new FileWriter("reservations.txt", true)`: a concrete class with a hard-coded file name and record format;
- `System.out.println`, for both the confirmation and the "notification";
- `LocalDateTime.now()`: the system clock.

The class depends on concrete implementations instead of abstractions (a reservation repository, a notifier, a clock). Moving to a database, sending a real e-mail or SMS, or changing the file location all require modifying the business class. It also cannot be tested in isolation: every call writes to disk and prints to the console, and the timestamp cannot be controlled.

## 6. Persistence and notification policy embedded in business logic

The decision of what to do when saving fails is made inside the reservation logic (`catch (IOException e) { e.printStackTrace(); }`), and the method then goes on to "send" a confirmation. Whether a failed save should stop the notification is a workflow decision. It belongs to a coordinating object, not hidden inside a class that also calculates prices. With no separation, the policy cannot be changed without touching the pricing code.

## Summary

| Deficiency | Principle / heuristic violated |
|---|---|
| One method does pricing, discounts, printing, saving, notifying and logging | SRP, Riel H3.2 (god class), H2.8 |
| Six public fields, no constructor | Riel H2.1 (hide data), encapsulation |
| No `Requester`, `Facility`, `Reservation` abstractions; total is discarded | Riel H2.8, H2.9 |
| String type codes and `if/else` chains for rate and discount | OCP, polymorphism (Riel H5.12/H5.13) |
| Hard-wired `FileWriter`, `System.out`, `LocalDateTime.now()` | DIP, Riel H4.1 (coupling) |
| Failure and notification workflow decided inside pricing code | Separation of concerns |
