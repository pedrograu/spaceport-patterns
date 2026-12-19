# Template Method

> **Intent:** Fix the steps of an algorithm in one method, and let subclasses fill in or adjust some steps without changing the order.

## The problem

Every ship that leaves Tycho Spaceport runs a pre-flight checklist: check the hull, check the fuel, check the cargo, brief the crew. Launch control only clears a ship once its checklist is done.

Each ship type got its own checklist class, and each class wrote out the whole list. The cargo check really is different for every ship, so copying the rest along with it seemed harmless:

```mermaid
classDiagram
    class HaulerPreflight {
        +run()
    }
    class CourierPreflight {
        +run()
    }
    class ProbePreflight {
        +run()
    }
```

```java
class HaulerPreflight {
    void run() {
        log("Hauler: hull sealed");
        log("Hauler: fuel tanks full");
        log("Hauler: bulk cargo strapped down");
        log("Hauler: crew briefed");
        log("Hauler: cleared for launch");
    }
}

class ProbePreflight {
    void run() {
        log("Probe: fuel tanks full");
        log("Probe: instruments stowed");
        log("Probe: cleared for launch");
    }
}
```

`CourierPreflight` is a third copy. Three problems followed:

1. **The common steps are written three times.** Hull, fuel and clearance are the same for every ship, but each class has its own copy.
2. **Nothing enforces the checklist.** Each class decides for itself what runs and in what order. When the probe's copy was written, the hull check was left out, and no one noticed until a probe launched with a cracked panel.
3. **A fix to a common step is a fix in every copy.** When the fuel check changed, it had to be edited in three places, and a missed copy keeps the old check.

This design breaks two principles:

- [Don't repeat yourself](../../principles.md#dont-repeat-yourself-dry): the shared steps have no single home, so the copies drift apart (problems 1 and 3).
- [The Hollywood principle](../../principles.md#the-hollywood-principle): each ship class drives the whole flow itself, instead of a shared checklist calling the ship only for the parts it knows (problem 2).

## The pattern

Write the checklist once, in an abstract class, and let each ship fill in only what is its own:

- **`PreflightChecklist`** is abstract. Its `run()` is the *template method*: it calls the steps in a fixed order, and subclasses cannot override it.
- **`checkHull()`** and **`checkFuel()`** are implemented once in `PreflightChecklist`. Every ship gets them, in that order.
- **`checkCargo()`** is abstract. Each ship must say how its cargo is checked.
- **`needsCrewBriefing()`** is a *hook*: it returns `true` by default, and a subclass overrides it only to change that. The probe has no crew, so it returns `false` and `run()` skips `briefCrew()`.
- **`HaulerPreflight`**, **`CourierPreflight`** and **`ProbePreflight`** contain only their cargo check, and the probe its hook.

The base class calls the subclasses, never the other way round. A new ship type is a new subclass with one method, and it cannot skip the hull check.

## Structure

```mermaid
classDiagram
    class PreflightChecklist {
        <<abstract>>
        +run()
        #checkCargo()*
        #needsCrewBriefing() bool
        -checkHull()
        -checkFuel()
        -briefCrew()
    }
    class HaulerPreflight {
        #checkCargo()
    }
    class CourierPreflight {
        #checkCargo()
    }
    class ProbePreflight {
        #checkCargo()
        #needsCrewBriefing() bool
    }

    PreflightChecklist <|-- HaulerPreflight
    PreflightChecklist <|-- CourierPreflight
    PreflightChecklist <|-- ProbePreflight
```

| Role | In this example |
|---|---|
| Abstract class | `PreflightChecklist` |
| Template method | `run()` |
| Primitive operations | `checkCargo()` |
| Hook | `needsCrewBriefing()` |
| Concrete classes | `HaulerPreflight`, `CourierPreflight`, `ProbePreflight` |

### What changed

| Before | After |
|---|---|
| Each class writes out the whole checklist | `run()` holds the checklist once |
| Hull and fuel checks are copied into every class | They live only in `PreflightChecklist` |
| A ship can leave out a step or reorder them | `run()` is final; subclasses fill in steps only |
| The probe skips the briefing by not writing it | The probe overrides the `needsCrewBriefing()` hook |
| A new ship copies the whole list | A new ship writes only `checkCargo()` |

## When to use it

- Several classes run the same steps in the same order, and differ in one or two of them.
- The order or the presence of some steps must be guaranteed, not left to each subclass.
- Copies of one procedure have started to drift apart.

## When not to use it

- The variants differ in the whole algorithm, not in a step. Strategy fits better.
- The varying step should change at runtime, or be shared across unrelated classes. Passing it in as an object or a function avoids a subclass per variant.
- There is a deep hierarchy already. Every template method adds a contract that subclasses must respect, and many levels of overrides are hard to follow.

## Often confused with

- **Strategy** also varies part of a job, but through composition: the client passes in an object that does the *whole* algorithm, and can swap it at runtime. Template Method varies *steps* of an algorithm through inheritance, fixed when the object is created.
- **Factory Method** is a template method whose varying step creates an object. Here the steps do work; there, one step decides what to build.

## Principles applied

- [The Hollywood principle](../../principles.md#the-hollywood-principle): `run()` calls the ship's steps; the ship never drives the checklist.
- [DRY](../../principles.md#dont-repeat-yourself-dry): the shared steps and their order live once, in `PreflightChecklist`.

## Example

All three languages run the same demo. A hauler and a probe each run their checklist; the probe has no crew, so it skips the briefing:

```
Hauler: hull sealed
Hauler: fuel tanks full
Hauler: bulk cargo strapped down
Hauler: crew briefed
Hauler: cleared for launch
Probe: hull sealed
Probe: fuel tanks full
Probe: instruments stowed
Probe: cleared for launch
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :template-method-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :template-method-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/template-method/python && python -m template_method.demo` |

## In Java

`run()` is `final`, so no ship can change the order. The shared steps are `private`, the cargo check is `abstract`, and the hook has a default:

```java
public final void run() {
    checkHull();
    checkFuel();
    checkCargo();
    if (needsCrewBriefing()) {
        briefCrew();
    }
    record("cleared for launch");
}

protected abstract void checkCargo();

protected boolean needsCrewBriefing() {
    return true;
}

protected final void record(String step) {
    log.accept(ship + ": " + step);
}
```

The probe fills in its step and turns the hook off:

```java
public final class ProbePreflight extends PreflightChecklist {

    public ProbePreflight(Consumer<String> log) {
        super("Probe", log);
    }

    @Override
    protected void checkCargo() {
        record("instruments stowed");
    }

    @Override
    protected boolean needsCrewBriefing() {
        return false;
    }
}
```

Steps are written to a `Consumer<String>`. The demo passes `System.out::println`; the tests pass a list's `add`, and a contract test checks that every checklist starts with hull, then fuel.

## In Kotlin

Kotlin flips the defaults: members are final unless marked `open`, so `run()` needs no `final` keyword, and the hook must be declared `open` to be overridable at all. Each subclass fits in a few lines:

```kotlin
abstract class PreflightChecklist(private val ship: String, private val log: (String) -> Unit) {

    fun run() {
        checkHull()
        checkFuel()
        checkCargo()
        if (needsCrewBriefing()) {
            briefCrew()
        }
        record("cleared for launch")
    }

    protected abstract fun checkCargo()

    protected open fun needsCrewBriefing() = true

    protected fun record(step: String) = log("$ship: $step")

    private fun checkHull() = record("hull sealed")

    private fun checkFuel() = record("fuel tanks full")

    private fun briefCrew() = record("crew briefed")
}
```

```kotlin
class ProbePreflight(log: (String) -> Unit = ::println) : PreflightChecklist("Probe", log) {
    override fun checkCargo() = record("instruments stowed")

    override fun needsCrewBriefing() = false
}
```

## In Python

The pattern carries over with `ABC` and `@abstractmethod`: a subclass that forgets `check_cargo()` cannot be instantiated. The ship's name is a class attribute:

```python
class PreflightChecklist(ABC):
    ship: str

    def __init__(self, log: Callable[[str], None] = print) -> None:
        self.log = log

    def run(self) -> None:
        self.check_hull()
        self.check_fuel()
        self.check_cargo()
        if self.needs_crew_briefing():
            self.brief_crew()
        self.record("cleared for launch")

    @abstractmethod
    def check_cargo(self) -> None: ...

    def needs_crew_briefing(self) -> bool:
        return True
```

```python
class ProbePreflight(PreflightChecklist):
    ship = "Probe"

    def check_cargo(self) -> None:
        self.record("instruments stowed")

    def needs_crew_briefing(self) -> bool:
        return False
```

Python has no `final` or `private` that the language enforces. A subclass *could* override `run()` or `check_hull()`; the pattern holds by convention, and the contract test catches a checklist that breaks the order.

## In the wild

- **Java:** `InputStream.read(byte[], int, int)` is built on the abstract single-byte `read()`; `AbstractList` implements iteration and `indexOf` on top of `get(int)` and `size()`; `HttpServlet.service()` dispatches to the `doGet()` or `doPost()` a subclass overrides.
- **Kotlin:** `kotlin.collections.AbstractList` does the same as Java's: implement `size` and `get`, and the rest is provided.
- **Python:** `unittest.TestCase.run()` calls the `setUp()` and `tearDown()` hooks around each test, and `socketserver.BaseRequestHandler` calls `setup()`, `handle()` and `finish()` in order.
