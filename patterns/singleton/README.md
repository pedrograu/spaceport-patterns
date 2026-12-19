# Singleton

> **Intent:** Make sure a class has exactly one instance, and give every part of the system the same way to reach it.

## The problem

Every system at Tycho stamps its events with mission time. When launch control and docking control were written, each team created its own `MissionClock`:

- Launch control advances its clock during every engine burn.
- Docking control reads its clock to log when a ship makes contact.
- Each clock starts at `T+0 s` and only knows about its own system's work.

```mermaid
classDiagram
    class MissionClock {
        +advance(seconds)
        +reading() String
    }
    class LaunchControl {
        +burn(seconds)
    }
    class DockingControl {
        +missionTime() String
    }

    LaunchControl --> MissionClock : creates its own
    DockingControl --> MissionClock : creates its own
```

```java
class LaunchControl {
    private final MissionClock clock = new MissionClock();

    void burn(long seconds) {
        clock.advance(seconds);
    }
}

class DockingControl {
    private final MissionClock clock = new MissionClock();

    String missionTime() {
        return clock.reading();
    }
}
```

After a 30-second burn, launch control says `T+30 s` and docking control still says `T+0 s`:

1. **Two systems report different mission times.** Logs from launch and docking can't be lined up, so nobody can tell what happened first.
2. **Nothing stops new instances being created.** Any new system can write `new MissionClock()` and start a third, private timeline.

This design breaks no SOLID principle. What it lacks is a guarantee: one shared source of truth for mission time.

## The pattern

Let the clock own the rule that there is only one of it:

- **`MissionClock`** cannot be created from outside. It creates its single instance itself and offers it to everyone.
- **`LaunchControl`** and **`DockingControl`** don't create a clock; they reach the one that exists.

When launch control advances the clock, docking control sees the new time, because there is no other clock to read (problem 1). There is also no way to make a second one (problem 2).

## Structure

```mermaid
classDiagram
    class MissionClock {
        <<singleton>>
        INSTANCE$
        -elapsedSeconds long
        +advance(seconds)
        +elapsedSeconds() long
        +reading() String
    }
    class LaunchControl {
        +burn(seconds)
        +clock() MissionClock
    }
    class DockingControl {
        +missionTime() String
        +clock() MissionClock
    }

    LaunchControl --> MissionClock : MissionClock.INSTANCE
    DockingControl --> MissionClock : MissionClock.INSTANCE
```

| Role | In this example |
|---|---|
| Singleton | `MissionClock` |
| Clients | `LaunchControl`, `DockingControl` |

### What changed

| Before | After |
|---|---|
| Each system calls `new MissionClock()` | Every system reaches `MissionClock.INSTANCE` |
| Two clocks, two mission times | One clock, one mission time |
| Anyone can create another clock | The clock creates its only instance itself |

## When to use it

- There must be exactly one of something, and a second copy would be a bug: one mission clock, one hardware port, one process-wide registry.
- Many unrelated parts of the system need that same object, and passing it through every layer is impractical.

## When not to use it

- Usually, create one instance at startup and pass it in to whoever needs it (dependency injection). You still have one clock, but every dependency is visible in a constructor.
- Tests share the singleton's state. The tests here can only check differences in elapsed time, never an absolute reading; a `reset()` method used only by tests would be a sign that the singleton is in the way.
- The instance is not safe to use from many threads. Making only creation thread-safe, as the idioms below do, doesn't make `advance` safe; that is out of scope here.

## Often confused with

- **A class with only static methods** also gives one shared place, but it is not an object: it can't implement an interface or be passed around. A singleton is a real instance.
- **Flyweight** also shares instances, but many of them, one per distinct value. Singleton has exactly one.
- **A singleton-scoped bean** in a DI container is one per container, created and handed out by the container. The class itself does not enforce it.

## Principles applied

Singleton fixes no SOLID principle. It is often criticised for hiding a global dependency: `LaunchControl` reaches for `MissionClock.INSTANCE` instead of receiving it, which works against [dependency inversion](../../principles.md#dependency-inversion).

## Example

All three languages run the same demo. Launch control burns for 30 seconds, then docking control reads the clock:

```
Mission clock starts at T+0 s
Launch control: engine burn of 30 s
Docking control reads T+30 s
Same clock instance: yes
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :singleton-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :singleton-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/singleton/python && python -m singleton.demo` |

## In Java

An `enum` with one constant is the simplest singleton. The JVM creates `INSTANCE` once, thread-safely, when the class is first used, and nothing can create another, not even reflection or serialisation:

```java
public enum MissionClock {
    INSTANCE;

    private long elapsedSeconds;

    public void advance(long seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("The mission clock cannot run backwards");
        }
        elapsedSeconds += seconds;
    }

    public long elapsedSeconds() {
        return elapsedSeconds;
    }

    public String reading() {
        return "T+" + elapsedSeconds + " s";
    }
}
```

Each client reaches the instance by name:

```java
public final class LaunchControl {

    private final MissionClock clock = MissionClock.INSTANCE;

    public void burn(long seconds) {
        clock.advance(seconds);
    }

    public MissionClock clock() {
        return clock;
    }
}
```

If the singleton must extend a class, an enum can't. Use a private constructor and a nested holder class whose static field holds the instance; the JVM creates it lazily and thread-safely on first access.

## In Kotlin

The language has singletons built in: an `object` declaration is a class and its one instance in a single step. Its initialisation is thread-safe, and there is no constructor to call:

```kotlin
object MissionClock {

    var elapsedSeconds: Long = 0
        private set

    fun advance(seconds: Long) {
        require(seconds >= 0) { "The mission clock cannot run backwards" }
        elapsedSeconds += seconds
    }

    fun reading() = "T+$elapsedSeconds s"
}
```

`elapsedSeconds` becomes a property with a private setter, and clients use the object's name as the instance:

```kotlin
class LaunchControl {

    val clock = MissionClock

    fun burn(seconds: Long) = clock.advance(seconds)
}
```

## In Python

A module is already a singleton: Python runs it once, on the first import, and every later import gets the same module object. So the singleton is simply an instance created at module level:

```python
class _MissionClock:
    def __init__(self) -> None:
        self._elapsed_seconds = 0

    def advance(self, seconds: int) -> None:
        if seconds < 0:
            raise ValueError("The mission clock cannot run backwards")
        self._elapsed_seconds += seconds

    def elapsed_seconds(self) -> int:
        return self._elapsed_seconds

    def reading(self) -> str:
        return f"T+{self._elapsed_seconds} s"


mission_clock = _MissionClock()
```

Clients import the instance, not the class:

```python
from singleton.mission_clock import mission_clock


class LaunchControl:
    def __init__(self) -> None:
        self.clock = mission_clock

    def burn(self, seconds: int) -> None:
        self.clock.advance(seconds)
```

Python can't forbid a second `_MissionClock()`. The leading underscore marks the class as private, and the convention is to use only `mission_clock`.

## In the wild

- **Java:** `Runtime.getRuntime()` returns the one `Runtime` of the running JVM.
- **Spring:** beans are singleton-scoped by default: one instance per application context, injected into constructors. This is the dependency-injection alternative to a hand-written singleton.
- **Kotlin:** `Unit` is an `object`; so is every `companion object`.
- **Python:** `None`, and the module cache `sys.modules`, which is what makes every module a singleton.
