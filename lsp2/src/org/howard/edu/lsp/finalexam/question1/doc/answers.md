# Question 1 – Answers

## Part C – Design Explanation and Justification

### A. Pattern Identification

My refactored implementation uses the **Strategy** design pattern.

Strategy defines a family of interchangeable algorithms, puts each one in its own class behind a common interface, and lets a *context* object delegate to whichever one is currently selected. My implementation has the three roles:

| Strategy role | My class |
|---|---|
| Strategy interface | `PaymentStrategy`, which declares `String pay(double amount)` |
| Concrete strategies | `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment` |
| Context | `PaymentProcessor` |

- Each concrete strategy holds one payment behavior. For example, `CreditCardPayment.pay()` returns `"Credit Card payment: $" + amount`, the same expression the original `if` branch used, so the messages and number formatting are unchanged.
- `PaymentProcessor` has a `currentStrategy` field of type `PaymentStrategy`. `processPayment(double amount)` only checks that a strategy was selected (throwing `IllegalStateException` otherwise) and then calls `currentStrategy.pay(amount)`. It has no `if`/`else` on the payment type.
- `setPaymentType(String)` swaps the strategy at runtime. It upper-cases the name and looks it up in a `Map<String, PaymentStrategy>` that the constructor fills with `"CREDIT"`, `"PAYPAL"` and `"BANK"`. An unknown name (or `null`) throws `IllegalArgumentException("Unsupported payment type")` and leaves the current selection unchanged. Because the lookup happens here and is stored in a field, the same `PaymentProcessor` object can switch from Credit Card to PayPal to Bank Transfer and back again, which `testSwitchingPaymentTypes` and `testSwitchBackToOriginalPaymentType` verify.
- `setPaymentStrategy(PaymentStrategy)` lets a client plug in a strategy object directly, and `registerPaymentType(String, PaymentStrategy)` lets a client add a new named type.

### B. Design Justification

I chose Strategy because the problem is exactly what it is meant for. There are several ways to do the same job (take a payment), the choice has to change at runtime on the same object, and more ways will be added later. Other patterns from class do not fit as well:

- **Factory** would only remove the conditional from *creating* an object. It would not give a processor whose behavior can be swapped while it is running.
- **Singleton** solves a different problem: guaranteeing one instance.

How my implementation improves on the original `PaymentProcessor`:

1. **No type conditionals in `processPayment()`.** The original method had an `if / else if / else` chain on `paymentType`. Mine is one delegation call. Choosing a type is a map lookup in `setPaymentType()`, which is data rather than a branching chain.
2. **Open/Closed Principle.** In the original, a new payment method meant editing the `if` chain inside `processPayment()`, which risked breaking the existing branches. Now a new method is a new class that implements `PaymentStrategy`. `PaymentStrategy`, the three existing strategy classes and `processPayment()` never change. Registration happens either through `registerPaymentType(...)`, with no change to `PaymentProcessor` at all, or through one added `put` line in the constructor.
3. **High cohesion and encapsulation.** Each payment behavior lives in its own small class with one responsibility. In the original, all three behaviors were mixed into one method. `PaymentProcessor` is now responsible only for remembering the selected method and delegating to it, and its fields are `private`.
4. **Runtime flexibility.** The original passed the type on every call. The new API selects a behavior once and keeps it until it is changed, and switching just reassigns `currentStrategy`, so no new `PaymentProcessor` is needed.
5. **Testability.** Each strategy can be unit-tested on its own. Any `PaymentStrategy`, such as a test double, can be injected with `setPaymentStrategy`.
6. **Behavior preserved.** Messages, case-insensitive type names, the `"Unsupported payment type"` message and the handling of zero and negative amounts are all unchanged. I added no amount validation. `testZeroAndNegativeAmounts` checks `"Credit Card payment: $0.0"` and `"PayPal payment: $-10.0"`.

## Part D – Requirements Evolution (Apple Pay and Google Pay)

**Add:**

1. `ApplePayPayment implements PaymentStrategy`, whose `pay(double amount)` returns `"Apple Pay payment: $" + amount`.
2. `GooglePayPayment implements PaymentStrategy`, whose `pay(double amount)` returns `"Google Pay payment: $" + amount`.
3. JUnit tests for the two new types, in `PaymentProcessorTest` or a new test class.

**Register the new type names.** There are two ways:

- **Modify the `PaymentProcessor()` constructor:** add `strategies.put("APPLEPAY", new ApplePayPayment());` and `strategies.put("GOOGLEPAY", new GooglePayPayment());`, so every processor supports them by default. This is the only edit to an existing class, and it is in the constructor's setup code, not in any payment logic.
- **Or change no existing class at all:** the client calls `processor.registerPaymentType("APPLEPAY", new ApplePayPayment())`, or passes the object straight to `processor.setPaymentStrategy(new GooglePayPayment())`.

**Unchanged:**

- The `PaymentStrategy` interface.
- `CreditCardPayment`, `PayPalPayment` and `BankTransferPayment`.
- `PaymentProcessor.processPayment(double)`, `setPaymentType(String)` (the map lookup picks up new names automatically), `setPaymentStrategy(...)` and `registerPaymentType(...)`.
- All existing tests.

This is the main benefit of the refactoring: the change is additive, and none of the existing payment code has to be reopened or retested.
