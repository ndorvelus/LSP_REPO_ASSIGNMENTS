# Question 2 – Answers

## Part C – Design Explanation and Justification

### Patterns used and how the implementation demonstrates them

I used two design patterns: **Factory Method** for creating documents and **Singleton** for the shared registry.

**Factory Method (document creation)**

| Role | Class |
|---|---|
| Product interface | `Document`, which declares `String generate()` |
| Concrete products | `PdfDocument`, `WordDocument`, `TextDocument`. Each returns its original message, e.g. `"Generating PDF document"`. |
| Abstract creator | `DocumentGenerator`, which declares the factory method `protected abstract Document createDocument()` |
| Concrete creators | `PdfDocumentGenerator`, `WordDocumentGenerator`, `TextDocumentGenerator`. Each overrides `createDocument()` to return `new PdfDocument()` (or Word, or Text). |

`DocumentGenerator.generate()` is the code that *uses* documents:

1. It calls `createDocument()`.
2. It calls `document.generate()` on the result.
3. It records the document in the registry.

It only depends on the `Document` interface and never knows which concrete class it received. The subclasses decide that through inheritance and polymorphism. So creating documents is separated from using them, and the original `if (type.equalsIgnoreCase("PDF")) ... else if ...` chain is gone.

**Singleton (shared registry)**

`DocumentRegistry` has:

- a **private constructor**, so no other class can write `new DocumentRegistry()`;
- one `private static final DocumentRegistry INSTANCE`, created eagerly when the class loads;
- a `public static DocumentRegistry getInstance()` method that always returns that same object.

`recordDocument()` and `getDocumentCount()` are `synchronized`, so the shared counter stays correct even if generators run on different threads. The class is `final` so it cannot be subclassed to get around the single instance. `testSharedRegistryIdentity` checks with `assertSame` that two calls to `getInstance()` return the same object.

### Justification of design choices

- **Why Factory Method:** the requirement is that new document types can be added by writing new classes without editing the existing creators. With Factory Method, each document type has its own product class and creator class. Supporting a new format means adding a subclass, not editing a conditional (Open/Closed Principle).
- **Why `generate()` lives in the abstract class and is `final`:** the shared steps (create, generate, record) are written once, and no subclass can override `generate()` and forget to update the count. A subclass's only job is to choose the product.
- **Why Singleton:** the original bug was that every `DocumentGenerator` ran `new DocumentRegistry()`, so `generator1` reported 2 and `generator2` reported 1. The requirements say only one registry may exist and application code must not be able to create more. A private constructor plus a static accessor enforces this in the compiler instead of relying on programmers to pass the right object around.
- **Why eager initialization:** the registry is tiny and always needed, so creating it at class-load time is simple and thread-safe without double-checked locking.
- **Counting failures correctly:** `recordDocument()` is called only after `createDocument()` and `document.generate()` both return. If either throws, the count is not incremented. An unsupported type can no longer be requested at all, because there is no creator class for it, so the old "unsupported type" failure is now caught at compile time.

### How the patterns work together

The Factory Method's template, `DocumentGenerator.generate()`, is the single place where a successful generation is recorded, and it always records into `DocumentRegistry.getInstance()`. Every concrete creator inherits that method unchanged, so the Factory Method guarantees that every generator follows the same counting steps, and the Singleton guarantees that those steps all write to the same counter.

As a result, a PDF, a Word and a Text generator each report the same total. `getDocumentCount()` on any generator reads the single registry, so the client now prints `Generator 1 count: 3` and `Generator 2 count: 3`. `testApplicationWideDocumentCount` checks that three generations through three different generators raise the shared count by exactly 3, and that all three generators report the same value.

## Part D – Requirements Evolution (HTML and CSV)

**Add four classes:**

1. `HtmlDocument implements Document`, whose `generate()` returns `"Generating HTML document"`.
2. `CsvDocument implements Document`, whose `generate()` returns `"Generating CSV document"`.
3. `HtmlDocumentGenerator extends DocumentGenerator`, which overrides `createDocument()` to return `new HtmlDocument()`.
4. `CsvDocumentGenerator extends DocumentGenerator`, which overrides `createDocument()` to return `new CsvDocument()`.

Also add JUnit tests for the two new formats, e.g. `testHTMLGeneration`, `testCSVGeneration`, and a count test that includes them.

**Unchanged:**

- `Document`.
- `DocumentGenerator`, including `generate()` and `getDocumentCount()`.
- `DocumentRegistry`.
- `PdfDocument`, `WordDocument`, `TextDocument` and their generators.

**Shared registry requirement:** this is met automatically. The new generators inherit the `final` `generate()` method, which records every document in `DocumentRegistry.getInstance()`. Because the registry's constructor is private, the new classes could not create a separate registry even by mistake.
