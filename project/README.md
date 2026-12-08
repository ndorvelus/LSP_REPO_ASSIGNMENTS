# Howard University Event Registration System

CSCI 363 Large Scale Programming, semester capstone (Option 2).

## Overview

A Java application that manages events, attendees and registrations for Howard University Student Affairs. Staff can create and update events, register attendees, and cancel registrations. The system enforces the rules from the spec: no duplicate IDs, no registering twice for the same event, and no going over an event's capacity.

## Project layout

```
lsp2/src/org/howard/edu/lsp/project/    application classes
lsp2/test/org/howard/edu/lsp/project/   JUnit 5 tests
project/LSP_Project.zip                 official code submission
project/CloudArchitecture.pdf           cloud architecture document
```

## Requirements

- Java 17 or newer (JUnit 6 requires 17; the code also uses `Stream.toList()` from Java 16)
- JUnit 5: `lib/junit-platform-console-standalone-6.1.3.jar`

## How to compile and run the tests

From the repository root:

```bash
mkdir -p out
javac -d out -cp lib/junit-platform-console-standalone-6.1.3.jar \
  $(find lsp2/src/org/howard/edu/lsp/project lsp2/test/org/howard/edu/lsp/project -name "*.java")
java -jar lib/junit-platform-console-standalone-6.1.3.jar \
  --class-path out --select-package org.howard.edu.lsp.project
```
