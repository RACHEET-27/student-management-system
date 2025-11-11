# JVM Architecture Overview

This document summarizes the portions of the Java Virtual Machine (JVM) that are most relevant to the Student Management System.

## Class Loading

The JVM resolves classes lazily through the class loader hierarchy (bootstrap, platform, application). Maven packages the system into a shaded JAR, so the application relies on the application class loader to load compiled bytecode and shaded dependencies (Jackson, JUnit). The repositories load domain classes dynamically when the JVM first references them, keeping startup times predictable.

## Execution Model: Interpreter and JIT

The JVM initially interprets bytecode using the template interpreter. Frequently executed methods are profiled and compiled by the HotSpot Just-In-Time (JIT) compiler into native machine code. In this project, service methods (e.g., GPA calculation) and CLI loops benefit from JIT compilation during long REPL sessions. Short-lived one-shot commands typically run in interpreted mode, but the small code size keeps performance responsive.

## Memory Layout

- **Heap**: Stores objects such as DTOs, domain entities, and cached repository lists. Jackson deserialization populates heap structures when reading JSON files.
- **Stack**: Each thread has its own stack; frames hold local variables and references during command execution. The CLI runs on the main thread, so stack depth remains shallow.
- **Metaspace**: Holds class metadata generated at load time. The shaded JAR reduces class loader complexity, keeping metaspace usage predictable.

## Garbage Collection

HotSpot defaults to the G1 collector in Java 17. The application produces modest, short-lived objects during command execution (e.g., DTOs, table rows). G1 efficiently handles these allocations, performing concurrent marking with minimal pauses. Persistent structures (repository maps) remain reachable for the entire process lifespan, so they survive GC cycles.

## Application Considerations

- **Immutability vs. Mutability**: Entities are mutable for persistence convenience, but services guard invariants with validation. The JVM efficiently handles these patterns with escape analysis, potentially allocating some short-lived DTOs on the stack.
- **I/O Interaction**: JSON persistence uses blocking file I/O through NIO.2. The JVM maps these calls to native operations while maintaining safe points for GC.
- **Logging**: `java.util.logging` uses native code to write to stdout. The logger resides in the heap, but handlers interact with OS-level streams managed outside the JVM.

Overall, the application's workload is CPU-light and I/O-bound, leveraging the JVM's optimisations without requiring manual tuning beyond default heap settings.
