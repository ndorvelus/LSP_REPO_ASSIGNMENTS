# Question 3, Part B – Proposed Improved Design (CRC Cards)

The redesign splits `ReservationProcessor` into domain classes and service classes:

- **Domain classes:** `Requester`, `Facility` and its subclasses, `DiscountPolicy` and its implementations, and `Reservation`. Each knows its own data and rules.
- **Service classes:** each has a single job. `ReservationService` coordinates the workflow and depends on interfaces (`ReservationRepository`, `ConfirmationNotifier`) and an injected clock instead of concrete I/O.

The design keeps the existing functionality:

- the same rates (50 / 100 / 250 per hour);
- the same discounts (students pay 50%, faculty pay 75%, everyone else pays full price);
- the same "Unsupported facility type" error;
- the same confirmation lines, `reservations.txt` record format, notification message and timestamp, in the same order.

---

**Class:** Facility (abstract)
**Responsibilities:**
- Know and protect its name
- Know its hourly rate (supplied by each subclass)
- Calculate the base cost for a given number of hours (hourly rate × hours)

**Collaborators:** None

---

**Class:** Classroom (subclass of Facility)
**Responsibilities:**
- Provide the classroom hourly rate ($50.00)

**Collaborators:** None

---

**Class:** ConferenceRoom (subclass of Facility)
**Responsibilities:**
- Provide the conference room hourly rate ($100.00)

**Collaborators:** None

---

**Class:** Auditorium (subclass of Facility)
**Responsibilities:**
- Provide the auditorium hourly rate ($250.00)

**Collaborators:** None

---

**Class:** FacilityFactory
**Responsibilities:**
- Create the correct `Facility` subclass from a facility type name and facility name (e.g. "CLASSROOM" → `Classroom`)
- Reject unsupported facility types with "Unsupported facility type"
- Be the only place that maps facility type names to classes

**Collaborators:** Classroom, ConferenceRoom, Auditorium

---

**Class:** DiscountPolicy (interface)
**Responsibilities:**
- Apply a requester category's discount to a base cost and return the discounted cost

**Collaborators:** None

---

**Class:** StudentDiscount (implements DiscountPolicy)
**Responsibilities:**
- Charge students 50% of the base cost

**Collaborators:** None

---

**Class:** FacultyDiscount (implements DiscountPolicy)
**Responsibilities:**
- Charge faculty 75% of the base cost

**Collaborators:** None

---

**Class:** NoDiscount (implements DiscountPolicy)
**Responsibilities:**
- Charge the full base cost (all other requester types, matching the original behavior)

**Collaborators:** None

---

**Class:** DiscountPolicyFactory
**Responsibilities:**
- Return the `DiscountPolicy` for a requester type name ("STUDENT" → `StudentDiscount`, "FACULTY" → `FacultyDiscount`, anything else → `NoDiscount`)
- Be the only place that maps requester type names to discount policies

**Collaborators:** StudentDiscount, FacultyDiscount, NoDiscount

---

**Class:** Requester
**Responsibilities:**
- Know and protect the requester's name and e-mail address
- Know the requester's discount policy
- Apply its discount policy to a base cost

**Collaborators:** DiscountPolicy

---

**Class:** Reservation
**Responsibilities:**
- Know the requester, the facility and the number of hours (set once, through the constructor)
- Calculate the total cost by asking the facility for the base cost and the requester to apply its discount
- Provide reservation details (requester name, facility name, hours, total) to other classes

**Collaborators:** Requester, Facility

---

**Class:** ConfirmationPrinter
**Responsibilities:**
- Format and display the reservation confirmation ("Reservation Confirmation", Requester, Facility, Hours, Total)

**Collaborators:** Reservation

---

**Class:** ReservationRepository (interface)
**Responsibilities:**
- Save a reservation record

**Collaborators:** Reservation

---

**Class:** FileReservationRepository (implements ReservationRepository)
**Responsibilities:**
- Append the reservation to `reservations.txt` as `name,facility,hours,total`
- Manage the file resource and handle file I/O errors

**Collaborators:** Reservation

---

**Class:** ConfirmationNotifier (interface)
**Responsibilities:**
- Send a reservation confirmation to the requester

**Collaborators:** Reservation, Requester

---

**Class:** EmailConfirmationNotifier (implements ConfirmationNotifier)
**Responsibilities:**
- Send the confirmation to the requester's e-mail address (currently reported as "Sending confirmation to <email>")

**Collaborators:** Reservation, Requester

---

**Class:** ReservationService
**Responsibilities:**
- Coordinate processing of a reservation, in order:
  1. have the confirmation displayed;
  2. have the reservation saved;
  3. have the requester notified;
  4. report when processing finished.
- Obtain the processing time from an injected clock instead of the system clock directly
- Decide the workflow policy (for example, what happens if saving fails)

**Collaborators:** Reservation, ConfirmationPrinter, ReservationRepository, ConfirmationNotifier, Clock (`java.time.Clock`)

---

## How the classes work together

1. The client (or an input layer) uses `FacilityFactory` and `DiscountPolicyFactory` to turn the request's type names into a `Facility` and a `Requester` with the right `DiscountPolicy`.
2. The client creates a `Reservation(requester, facility, hours)`.
3. The client calls `ReservationService.process(reservation)`.
4. `Reservation` computes its total polymorphically: `facility.baseCost(hours)` followed by `requester.applyDiscount(baseCost)`. There are no type conditionals.
5. `ReservationService` passes the reservation to `ConfirmationPrinter`, `ReservationRepository` and `ConfirmationNotifier` in turn, then reports the processing time from its `Clock`.
