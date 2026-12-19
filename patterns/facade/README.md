# Facade

> **Intent:** Give a complex set of subsystems one simple entry point, so callers can do the common job without knowing how the parts fit together.

## The problem

Launching a ship from Tycho takes four subsystems: the fuel system, comms, the flight computer and the docking clamps. Launch control has one script for couriers and another for haulers, and each one drives the subsystems itself, step by step.

```mermaid
classDiagram
    class CourierLaunchScript {
        +launch(ship)
    }
    class HaulerLaunchScript {
        +launch(ship)
    }
    class FuelSystem {
        +fill(ship)
    }
    class Comms {
        +checkLink(ship)
    }
    class FlightComputer {
        +loadCourse(ship)
        +ignite(ship)
    }
    class DockingClamps {
        +release(ship)
    }

    CourierLaunchScript --> FuelSystem
    CourierLaunchScript --> Comms
    CourierLaunchScript --> FlightComputer
    CourierLaunchScript --> DockingClamps
    HaulerLaunchScript --> FuelSystem
    HaulerLaunchScript --> Comms
    HaulerLaunchScript --> FlightComputer
    HaulerLaunchScript --> DockingClamps
```

```java
class CourierLaunchScript {
    void launch(String ship) {
        fuel.fill(ship);
        comms.checkLink(ship);
        flightComputer.loadCourse(ship);
        clamps.release(ship);
        flightComputer.ignite(ship);
    }
}

class HaulerLaunchScript {
    void launch(String ship) {
        fuel.fill(ship);
        comms.checkLink(ship);
        flightComputer.loadCourse(ship);
        clamps.release(ship);
        flightComputer.ignite(ship);
    }
}
```

The scripts worked, but they were fragile:

1. **Every caller must know the order.** A new probe script skipped the comms check, and a probe left the pad with no link to Tycho.
2. **Every caller depends on every subsystem.** A script that only wants "launch this ship" has to hold, and be tested with, all four.
3. **A change to the sequence edits every caller.** If safety asks for the comms check to come before fuelling, every launch script has to be found and changed.

This design breaks two principles:

- [Least knowledge](../../principles.md#least-knowledge): each script reaches into four subsystems and must know how they work together (problems 1 and 2).
- [Loose coupling](../../principles.md#loose-coupling): the launch steps are tied to every caller, so changing the sequence means changing them all (problem 3).

## The pattern

Put the common job behind one class:

- **`LaunchSequence`** is the *facade*. `launch(ship)` runs the steps in the right order; `abort(ship)` shuts down the engines, locks the clamps and drains the tanks.
- **`FuelSystem`**, **`Comms`**, **`FlightComputer`** and **`DockingClamps`** are the *subsystems*. They do the real work and know nothing about the facade.
- The launch scripts are the *clients*. Each one now makes a single call.

The facade simplifies; it does not hide. The subsystems stay public, so the fuel crew can still call `FuelSystem.drain` directly for maintenance. Only the common job goes through the facade.

## Structure

```mermaid
classDiagram
    class LaunchSequence {
        +launch(ship)
        +abort(ship)
    }
    class FuelSystem {
        +fill(ship)
        +drain(ship)
    }
    class Comms {
        +checkLink(ship)
    }
    class FlightComputer {
        +loadCourse(ship)
        +ignite(ship)
        +shutDown(ship)
    }
    class DockingClamps {
        +release(ship)
        +lock(ship)
    }
    class LaunchScript

    LaunchScript --> LaunchSequence : launch(ship)
    LaunchSequence --> FuelSystem
    LaunchSequence --> Comms
    LaunchSequence --> FlightComputer
    LaunchSequence --> DockingClamps
```

| Role | In this example |
|---|---|
| Facade | `LaunchSequence` |
| Subsystems | `FuelSystem`, `Comms`, `FlightComputer`, `DockingClamps` |
| Client | Each launch script |

### What changed

| Before | After |
|---|---|
| Each script calls five steps on four subsystems | Each script calls `launch(ship)` |
| Every script must know the right order | The order lives only in `LaunchSequence` |
| Every script depends on all four subsystems | Scripts depend only on `LaunchSequence` |
| A new step means editing every script | A new step means editing one method |
| Each script would need its own abort steps | `abort(ship)` is shared by every caller |

## When to use it

- Callers keep repeating the same sequence of calls across several objects.
- Most callers want one common job, and only a few need the fine-grained parts.
- You want a clear entry point into a subsystem, or a layer, so the inside can change without touching callers.

## When not to use it

- There is only one caller. Moving its steps into a facade just adds a hop.
- Callers need different orders or options every time. A facade full of flags is harder to use than the subsystems.
- The facade starts gathering logic of its own. It should coordinate, not decide; real rules belong in the subsystems.

## Often confused with

- **Adapter** also wraps other objects, but to *change* an interface into the one a caller expects. A facade *simplifies*: it offers a smaller interface over many objects, and nothing has to match an existing one.
- **Mediator** also sits in the middle of several objects, but those objects talk *to the mediator* and through it to each other. With a facade the subsystems never know it exists; the calls go one way only.

## Principles applied

- [Least knowledge](../../principles.md#least-knowledge): a launch script talks only to `LaunchSequence`, not to the four subsystems behind it.
- [Loose coupling](../../principles.md#loose-coupling): the launch steps can change inside the facade without touching any caller.

## Example

All three languages run the same demo. Launch control launches the courier *Swift* through the facade with one call, `launch("Swift")`. An engine warning then comes in before lift-off, and launch control calls `abort("Swift")`:

```
Fuel system     | Swift: tanks filled
Comms           | Swift: link to launch control checked
Flight computer | Swift: course loaded
Docking clamps  | Swift: released
Flight computer | Swift: engines ignited
Engine warning before lift-off: launch control aborts.
Flight computer | Swift: engines shut down
Docking clamps  | Swift: locked
Fuel system     | Swift: tanks drained
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :facade-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :facade-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/facade/python && python -m facade.demo` |

## In Java

The facade holds the four subsystems and knows the order of the steps:

```java
public void launch(String ship) {
    fuel.fill(ship);
    comms.checkLink(ship);
    flightComputer.loadCourse(ship);
    clamps.release(ship);
    flightComputer.ignite(ship);
}

public void abort(String ship) {
    flightComputer.shutDown(ship);
    clamps.lock(ship);
    fuel.drain(ship);
}
```

Each subsystem is an ordinary public class that writes to a `Consumer<String>` screen:

```java
public final class DockingClamps {

    private final Consumer<String> screen;

    public DockingClamps(Consumer<String> screen) {
        this.screen = screen;
    }

    public void release(String ship) {
        screen.accept("Docking clamps  | %s: released".formatted(ship));
    }

    public void lock(String ship) {
        screen.accept("Docking clamps  | %s: locked".formatted(ship));
    }
}
```

The subsystems are passed in, not created inside the facade, so the tests give all four the same list as their screen and check the order of the steps from what was recorded.

## In Kotlin

Kotlin changes little about the pattern. The primary constructor declares the subsystems as properties, and a secondary constructor wires all four to one screen for the common case:

```kotlin
class LaunchSequence(
    private val fuel: FuelSystem,
    private val comms: Comms,
    private val flightComputer: FlightComputer,
    private val clamps: DockingClamps,
) {

    constructor(screen: (String) -> Unit) :
        this(FuelSystem(screen), Comms(screen), FlightComputer(screen), DockingClamps(screen))
```

Each subsystem method is a one-line expression body:

```kotlin
class DockingClamps(private val screen: (String) -> Unit) {

    fun release(ship: String) = screen("Docking clamps  | $ship: released")

    fun lock(ship: String) = screen("Docking clamps  | $ship: locked")
}
```

The demo then needs just `LaunchSequence(::println)`.

## In Python

Python has no secondary constructors, so a class method plays that part and wires the four subsystems to one screen:

```python
class LaunchSequence:
    def __init__(self, fuel: FuelSystem, comms: Comms, flight_computer: FlightComputer, clamps: DockingClamps) -> None:
        self.fuel = fuel
        self.comms = comms
        self.flight_computer = flight_computer
        self.clamps = clamps

    @classmethod
    def on(cls, screen: Screen) -> "LaunchSequence":
        return cls(FuelSystem(screen), Comms(screen), FlightComputer(screen), DockingClamps(screen))

    def launch(self, ship: str) -> None:
        self.fuel.fill(ship)
        self.comms.check_link(ship)
        self.flight_computer.load_course(ship)
        self.clamps.release(ship)
        self.flight_computer.ignite(ship)
```

The demo passes `print` as the screen, `LaunchSequence.on(print)`, and the tests pass a list's `append`. A Python module can be a facade too: a package's `__init__.py` often re-exports a few functions so callers never import the modules behind them.

## In the wild

- **Java:** `java.net.URL.openStream()`, which hides the connection, protocol handler and stream setup behind one call.
- **Spring:** `JdbcTemplate`, which runs a query in one call over connections, statements and result sets.
- **Kotlin:** `kotlin.io` extensions such as `File.readText()`, which open, read and close the stream for you.
- **Python:** `shutil.copytree` and `shutil.make_archive` over `os`, `stat` and the archive modules; `requests.get` over sessions, adapters and connection pools.
