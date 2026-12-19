# Bridge

> **Intent:** Split a class that varies in two independent ways into two hierarchies joined by composition, so each side can grow without multiplying classes.

## The problem

Every Orbital Freight ship carries beacons. A position beacon tells the traffic around it where the ship is; a distress beacon calls for help. Ships send them over two transmitters: a radio that every ship in range hears, and a laser that aims a tight beam at one station, such as Tycho.

The first beacon software had one class for each combination:

```mermaid
classDiagram
    class RadioDistressBeacon {
        +broadcast()
    }
    class LaserDistressBeacon {
        +broadcast()
    }
    class RadioPositionBeacon {
        +broadcast()
    }
    class LaserPositionBeacon {
        +broadcast()
    }
```

```java
class RadioDistressBeacon {
    void broadcast() {
        channel.accept("[radio, all ships in range] MAYDAY " + ship + ": " + problem);
    }
}

class LaserDistressBeacon {
    void broadcast() {
        channel.accept("[laser to " + target + "] MAYDAY " + ship + ": " + problem);
    }
}

class RadioPositionBeacon {
    void broadcast() {
        channel.accept("[radio, all ships in range] POSITION " + ship + ": " + position);
    }
}

class LaserPositionBeacon {
    void broadcast() {
        channel.accept("[laser to " + target + "] POSITION " + ship + ": " + position);
    }
}
```

Three problems followed:

1. **Classes multiply.** Two beacons and two transmitters make four classes. A cargo beacon makes six; a neutrino transmitter on top makes nine.
2. **Transmitter details are copied.** How the radio frames a message lives in every radio class. Changing it means editing every beacon that uses the radio, and missing one.
3. **No switch in flight.** When a solar flare knocks out a ship's radio, its `RadioDistressBeacon` can't start using the laser. The transmitter is fixed by the class.

This design breaks two principles:

- [Favour composition over inheritance](../../principles.md#favour-composition-over-inheritance): the transmitter is baked into each class instead of held as a part, so every pairing needs its own class (problem 1) and can't be changed at runtime (problem 3).
- [Open-closed](../../principles.md#open-closed): a new beacon or a new transmitter means writing classes for every pairing, and a change to one transmitter means editing classes that already work (problems 1 and 2).

## The pattern

Split the two ways of varying into two hierarchies, and let one hold the other:

- **`Beacon`** is the *abstraction*. It decides *what* to say, holds a `Transmitter` and calls it in `broadcast()`.
- **`DistressBeacon`** and **`PositionBeacon`** are *refined abstractions*: each builds its own message.
- **`Transmitter`** is the *implementor*: one method, `send(text)`, that decides *how* the message travels.
- **`RadioTransmitter`** and **`LaserTransmitter`** are the *concrete implementors*. The radio broadcasts to all ships in range; the laser aims at its target.

The link between the two hierarchies is the bridge. Any beacon works with any transmitter, so a new beacon is one class and a new transmitter is one class. When the radio fails, `switchTo(laser)` moves the beacon to the laser.

## Structure

```mermaid
classDiagram
    class Beacon {
        <<abstract>>
        -Transmitter transmitter
        +broadcast()
        +switchTo(transmitter)
        #message()* String
    }
    class DistressBeacon
    class PositionBeacon
    class Transmitter {
        <<interface>>
        +send(text)
    }
    class RadioTransmitter
    class LaserTransmitter {
        -String target
    }

    Beacon <|-- DistressBeacon
    Beacon <|-- PositionBeacon
    Beacon o-- Transmitter : sends through
    Transmitter <|.. RadioTransmitter
    Transmitter <|.. LaserTransmitter
```

| Role | In this example |
|---|---|
| Abstraction | `Beacon` |
| Refined abstractions | `DistressBeacon`, `PositionBeacon` |
| Implementor | `Transmitter` |
| Concrete implementors | `RadioTransmitter`, `LaserTransmitter` |

### What changed

| Before | After |
|---|---|
| One class per beacon and transmitter pair | One class per beacon, one per transmitter |
| 2 beacons × 2 transmitters = 4 classes; 3 × 3 = 9 | 2 + 2 = 4 classes; 3 + 3 = 6 |
| Radio framing copied into every radio class | Radio framing lives only in `RadioTransmitter` |
| A beacon's transmitter is fixed by its class | `switchTo(...)` changes it at runtime |
| Beacons *are* radio or laser beacons (inheritance) | A beacon *has* a transmitter (composition) |

## When to use it

- A class varies along two independent lines, and subclassing for both is making one class per combination.
- Both sides are expected to grow on their own.
- The implementation must be chosen, or changed, at runtime.
- You want to hide platform or vendor details behind one interface while the higher-level code keeps its own hierarchy.

## When not to use it

- Only one side really varies. Then a plain interface, or a Strategy, is enough.
- There are only a couple of combinations and no sign of more. Two hierarchies cost more to read than two classes.
- The two sides aren't independent: if each beacon only ever works with one transmitter, splitting them adds indirection without freedom.

## Often confused with

- **Adapter** makes an *existing* class fit an interface it wasn't written for, after the fact. Bridge is designed *up front* so two hierarchies can vary independently.
- **Strategy** also holds a swappable object, but to vary *one* behaviour of a single context. Bridge separates *two hierarchies*: the abstraction has its own subclasses as well as the implementations it holds.

## Principles applied

- [Favour composition over inheritance](../../principles.md#favour-composition-over-inheritance): a beacon holds its transmitter instead of inheriting it, so any pair works and the transmitter can be swapped in flight.
- [Open-closed](../../principles.md#open-closed): a new beacon or a new transmitter is one new class. Nothing that already works has to be edited.

## Example

All three languages run the same demo. The courier *Swift* is on its way to Mars. It sends a position beacon by radio. A solar flare knocks out the radio, so Swift switches its beacons to a laser aimed at Tycho and sends a distress beacon, then its position again:

```
Swift reports its position by radio.
[radio, all ships in range] POSITION Swift: 2 days out of Luna, bound for Mars
A solar flare knocks out the radio. Swift switches its beacons to laser.
[laser to Tycho] MAYDAY Swift: hull damaged by the flare
[laser to Tycho] POSITION Swift: 2 days out of Luna, bound for Mars
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :bridge-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :bridge-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/bridge/python && python -m bridge.demo` |

## In Java

The implementor is a single method:

```java
@FunctionalInterface
public interface Transmitter {

    void send(String text);
}
```

Each transmitter decides how a message travels, and writes it to a channel it is given:

```java
@Override
public void send(String text) {
    channel.accept("[laser to " + target + "] " + text);
}
```

The abstraction holds a transmitter, lets it be switched, and leaves the message to its subclasses. A blank ship name is rejected:

```java
public abstract class Beacon {

    private final String ship;
    private Transmitter transmitter;

    protected Beacon(String ship, Transmitter transmitter) {
        if (ship.isBlank()) {
            throw new IllegalArgumentException("A beacon needs a ship name");
        }
        this.ship = ship;
        this.transmitter = transmitter;
    }

    public final void switchTo(Transmitter transmitter) {
        this.transmitter = transmitter;
    }

    public final void broadcast() {
        transmitter.send(message());
    }

    protected final String ship() {
        return ship;
    }

    protected abstract String message();
}
```

A refined abstraction only says what to send:

```java
@Override
protected String message() {
    return "MAYDAY " + ship() + ": " + problem;
}
```

## In Kotlin

The structure stays the same, but there is less of it. A `var` property replaces `switchTo`, `require` replaces the explicit checks, and the constructor parameters become the fields:

```kotlin
abstract class Beacon(protected val ship: String, var transmitter: Transmitter) {

    init {
        require(ship.isNotBlank()) { "A beacon needs a ship name" }
    }

    fun broadcast() = transmitter.send(message())

    protected abstract fun message(): String
}
```

The transmitter is a `fun interface`, so the tests can pass a lambda where a transmitter is expected:

```kotlin
class RadioTransmitter(private val channel: (String) -> Unit) : Transmitter {

    override fun send(text: String) = channel("[radio, all ships in range] $text")
}
```

Switching is a plain assignment: `distress.transmitter = laser`.

## In Python

Python checks interfaces by shape, so the implementor is a `Protocol`, and the transmitters never declare that they implement it:

```python
class Transmitter(Protocol):
    def send(self, text: str) -> None: ...
```

The abstraction is an `ABC`, so a beacon without a `message` can't be created:

```python
class Beacon(ABC):
    def __init__(self, ship: str, transmitter: Transmitter) -> None:
        if not ship.strip():
            raise ValueError("A beacon needs a ship name")
        self.ship = ship
        self.transmitter = transmitter

    def broadcast(self) -> None:
        self.transmitter.send(self.message())

    @abstractmethod
    def message(self) -> str: ...
```

`transmitter` is a public attribute, so switching is an assignment, as in Kotlin. Errors are `ValueError`s with the same messages as in Java and Kotlin.

## In the wild

- **Java:** AWT, where each `Component` delegates drawing to a platform-specific peer; JDBC, where the same `java.sql` code runs on any vendor's `Driver`.
- **Python:** `logging`, where each `Handler` decides where a record goes and delegates its layout to a `Formatter`.
