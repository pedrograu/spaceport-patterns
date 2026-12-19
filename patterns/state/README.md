# State

> **Intent:** Let an object change its behaviour when its internal state changes, by moving each state's behaviour into its own class.

## The problem

Launch control at Tycho tracks every ship through the same lifecycle: docked, launching, in orbit, landing, and docked again. The first version kept a `status` enum inside `Ship`, and every action checked it with a `switch`:

```mermaid
classDiagram
    class Ship {
        -Status status
        +launch()
        +reachOrbit()
        +beginLanding()
        +touchDown()
    }
    class Status {
        <<enumeration>>
        DOCKED
        LAUNCHING
        IN_ORBIT
        LANDING
    }

    Ship --> Status
```

```java
class Ship {
    private Status status = Status.DOCKED;

    void launch() {
        switch (status) {
            case DOCKED -> status = Status.LAUNCHING;
            case LAUNCHING, IN_ORBIT -> { }
            case LANDING -> throw new IllegalStateException("Not now");
        }
    }

    void beginLanding() {
        switch (status) {
            case IN_ORBIT -> status = Status.LANDING;
            case DOCKED -> { }
            case LAUNCHING, LANDING -> throw new IllegalStateException("Cannot land");
        }
    }
}
```

`reachOrbit()` and `touchDown()` had the same shape. Three problems showed up:

1. **Every new state touched every action.** When the Mars shipyard asked for an "under repair" state, all four `switch` statements had to grow a case, and every action had to be retested.
2. **One state's rules were scattered.** To find out what a docked ship may do, you had to read all four methods.
3. **Invalid actions were handled by accident.** Each method decided on its own: some threw a vague error, others did nothing. A docked *Swift* was told to begin landing, and nobody noticed that nothing happened.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): adding a state means editing every action that already works (problem 1).
- [Single responsibility](../../principles.md#single-responsibility): every method of `Ship` holds a piece of every state's rules, so the rules of one state have no single home (problem 2), and each method makes its own choice about what is not allowed (problem 3).

## The pattern

Give each state its own class, and let the ship hand every action to the state it is in:

- **`ShipState`** is the interface: one method per action. By default each method rejects the action with a clear message.
- **`Docked`**, **`Launching`**, **`InOrbit`** and **`Landing`** are the states. Each one overrides only the action it allows, and returns the state that comes next.
- **`Ship`** is the *context*. It holds its current state, delegates every action to it, and keeps whatever state comes back.

The ship no longer contains a single `switch`. A new state is a new class, and everything a state allows is in that one class.

## Structure

```mermaid
classDiagram
    class Ship {
        -ShipState state
        +status() String
        +launch()
        +reachOrbit()
        +beginLanding()
        +touchDown()
    }
    class ShipState {
        <<interface>>
        +status() String
        +launch(ship) ShipState
        +reachOrbit(ship) ShipState
        +beginLanding(ship) ShipState
        +touchDown(ship) ShipState
    }
    class Docked {
        +launch(ship) ShipState
    }
    class Launching {
        +reachOrbit(ship) ShipState
    }
    class InOrbit {
        +beginLanding(ship) ShipState
    }
    class Landing {
        +touchDown(ship) ShipState
    }

    Ship o-- ShipState : delegates to
    ShipState <|.. Docked
    ShipState <|.. Launching
    ShipState <|.. InOrbit
    ShipState <|.. Landing
```

The lifecycle the states implement:

```mermaid
stateDiagram-v2
    [*] --> Docked
    Docked --> Launching : launch
    Launching --> InOrbit : reachOrbit
    InOrbit --> Landing : beginLanding
    Landing --> Docked : touchDown
```

| Role | In this example |
|---|---|
| Context | `Ship` |
| State | `ShipState` |
| Concrete states | `Docked`, `Launching`, `InOrbit`, `Landing` |

### What changed

| Before | After |
|---|---|
| A `status` enum and a `switch` in every action | One class per state; `Ship` delegates to the current one |
| A new state edits every action | A new state is a new class, plus the transitions that lead to it |
| A state's rules are spread over four methods | Everything a state allows is in its own class |
| Each method handles invalid actions its own way | One default rejects every action a state does not allow, with the same message |
| `Ship` changes its own status | Each state returns the state that comes next |

## When to use it

- An object behaves differently depending on its state, and most of its methods check that state.
- The same `switch` over a status appears in several methods.
- New states keep being added, or each state has rules worth testing on their own.
- Invalid actions must be rejected consistently.

## When not to use it

- Two or three states with almost no behaviour: an enum and a `switch` are shorter and just as clear.
- The states differ only in data, such as a label or a list of allowed next states. A table is enough.
- Transitions are configured by users or change often. A state machine library, or a table read at runtime, fits better than classes.

## Often confused with

- **Strategy** has the same structure: a context delegating to an interchangeable object. The difference is who chooses. With Strategy the *client* picks the behaviour and the strategies know nothing about each other. With State the *object changes it itself*: each state decides which state comes next, so the states know each other.
- **An enum with a transition table**, such as a map from each status to the next one, also models a lifecycle. It is the better choice when states only differ in which transitions they allow. Use State when each state also has its own behaviour.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new state is a new class; the ship and the other actions stay as they are.
- [Single responsibility](../../principles.md#single-responsibility): each state class owns the rules of one state, and `Ship` only keeps track of which one is current.

## Example

All three languages run the same demo. The courier *Swift* starts docked, goes through its whole lifecycle, and is told to touch down while still in orbit:

```
Swift is docked
launch        -> launching
reach orbit   -> in orbit
touch down    -> Swift cannot touch down: it is in orbit
begin landing -> landing
touch down    -> docked
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :state-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :state-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/state/python && python -m state.demo` |

## In Java

The state interface rejects every action by default, so each state only writes what it allows:

```java
public interface ShipState {

    String status();

    default ShipState launch(Ship ship) {
        throw cannot(ship, "launch");
    }

    default ShipState reachOrbit(Ship ship) {
        throw cannot(ship, "reach orbit");
    }

    default ShipState beginLanding(Ship ship) {
        throw cannot(ship, "begin landing");
    }

    default ShipState touchDown(Ship ship) {
        throw cannot(ship, "touch down");
    }

    private IllegalStateException cannot(Ship ship, String action) {
        return new IllegalStateException(ship.name() + " cannot " + action + ": it is " + status());
    }
}
```

Each state is one small class that names its one way out:

```java
public final class InOrbit implements ShipState {

    @Override
    public String status() {
        return "in orbit";
    }

    @Override
    public ShipState beginLanding(Ship ship) {
        return new Landing();
    }
}
```

The context delegates and keeps whatever state comes back:

```java
public void launch() {
    state = state.launch(this);
}
```

A rejected action throws before the assignment, so the ship stays in the state it was in.

## In Kotlin

A `sealed interface` keeps every state in one place, and since the states hold no data, each one is an `object`: one shared instance instead of a new one per transition. `error(...)` throws the `IllegalStateException`, and its `Nothing` return type lets it stand in for any state:

```kotlin
sealed interface ShipState {
    val status: String

    fun launch(ship: Ship): ShipState = cannot(ship, "launch")
    fun reachOrbit(ship: Ship): ShipState = cannot(ship, "reach orbit")
    fun beginLanding(ship: Ship): ShipState = cannot(ship, "begin landing")
    fun touchDown(ship: Ship): ShipState = cannot(ship, "touch down")

    private fun cannot(ship: Ship, action: String): Nothing =
        error("${ship.name} cannot $action: it is $status")
}

object Docked : ShipState {
    override val status = "docked"
    override fun launch(ship: Ship) = Launching
}
```

The ship exposes its status as a property and keeps the state itself private:

```kotlin
class Ship(val name: String) {

    private var state: ShipState = Docked

    val status get() = state.status

    fun launch() { state = state.launch(this) }

    fun reachOrbit() { state = state.reachOrbit(this) }

    fun beginLanding() { state = state.beginLanding(this) }

    fun touchDown() { state = state.touchDown(this) }
}
```

## In Python

There are no interfaces, so `ShipState` is a base class whose methods reject every action, and each state is a subclass that overrides one of them. Python has no built-in "invalid state" error, so the module defines its own:

```python
class InvalidAction(Exception):
    pass


class ShipState:
    status: str

    def launch(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "launch")

    def reach_orbit(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "reach orbit")

    def begin_landing(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "begin landing")

    def touch_down(self, ship: Ship) -> ShipState:
        raise self._cannot(ship, "touch down")

    def _cannot(self, ship: Ship, action: str) -> InvalidAction:
        return InvalidAction(f"{ship.name} cannot {action}: it is {self.status}")


class Docked(ShipState):
    status = "docked"

    def launch(self, ship: Ship) -> ShipState:
        return Launching()
```

The status is a class attribute, and `Ship.status` is a read-only property:

```python
class Ship:
    def __init__(self, name: str) -> None:
        self.name = name
        self._state: ShipState = Docked()

    @property
    def status(self) -> str:
        return self._state.status
```

`Ship` and the states refer to each other, so `ship_state.py` imports `Ship` only for type checking, under `if TYPE_CHECKING:`.

## In the wild

- **Java:** an Akka actor changes how it handles messages with `getContext().become(...)`; in Akka Typed, each message handler returns the `Behavior` for the next message.
