# Mediator

> **Intent:** Make a group of objects talk through one coordinator instead of to each other, so their interactions live in one place.

## The problem

Arrivals at Tycho involve three kinds of object: ships that ask to dock, docking pads that are free or occupied, and tugs that guide ships in. The first arrivals software let them sort it out among themselves. A ship looked through every pad for a free one and called a tug directly. A ship that found nothing put itself on every pad's waiting list, and a pad that freed up woke the first ship on its list. Each tug remembered which ship it was serving.

```mermaid
classDiagram
    class Ship {
        +requestDocking(pads, tugs)
    }
    class DockingPad {
        -Ship occupant
        -List~Ship~ waitingShips
        +occupy(ship)
        +release()
    }
    class Tug {
        -Ship serving
        +guide(ship, pad)
    }

    Ship --> DockingPad : finds and occupies
    Ship --> Tug : calls
    DockingPad --> Ship : wakes waiting ship
    Tug --> Ship : serves
    Tug --> DockingPad : guides to
```

```java
class Ship {
    void requestDocking(List<DockingPad> pads, List<Tug> tugs) {
        for (var pad : pads) {
            if (pad.isFree()) {
                pad.occupy(this);
                tugs.stream().filter(Tug::isFree).findFirst().orElseThrow().guide(this, pad);
                return;
            }
        }
        pads.forEach(pad -> pad.addWaitingShip(this));
    }
}

class DockingPad {
    void release() {
        occupant = null;
        if (!waitingShips.isEmpty()) {
            waitingShips.removeFirst().requestDocking(allPads, allTugs);
        }
    }
}
```

Arrivals grew, and so did the trouble:

1. **Everyone knows everyone.** Ships hold pads and tugs, pads hold ships, tugs hold ships and pads. None of them can be built or tested without the other two.
2. **The docking rules have no home.** Who gets the next pad is decided in `DockingPad.release`; when a tug is assigned is decided in `Ship`. When two pads freed up together, both woke the same waiting ship, and it tried to dock twice.
3. **A new participant edits every class.** When customs asked to check ships before they dock, ships, pads and tugs all had to learn about customs.

This design breaks two principles:

- [Loose coupling](../../principles.md#loose-coupling): every kind of object is tied to every other kind, so none can change on its own (problems 1 and 3).
- [Single responsibility](../../principles.md#single-responsibility): each class does its own job *and* carries a piece of the docking rules, so a rule change touches all three (problem 2).

## The pattern

Put one object in the middle and let the others talk only to it:

- **`DockingControl`** is the *mediator*. It hears about events, `requestDocking(ship)` and `departed(ship)`, and decides what happens next: which pad, which tug, who waits and in what order.
- **`Ship`**, **`DockingPad`** and **`Tug`** are the *colleagues*. A ship tells docking control when it wants to dock and when it leaves. Pads and tugs only take orders: occupy, release, assign. None of the three knows the others exist.

Waiting ships form one line inside docking control. When a pad and a tug are both free, the first ship in line gets them; the tug stays with the ship and tows it out when it leaves. Every decision goes to an injected log. A customs check would be one new colleague and a change in one class.

## Structure

```mermaid
classDiagram
    class DockingControl {
        -List~DockingPad~ pads
        -List~Tug~ tugs
        -Deque~Ship~ waiting
        +requestDocking(ship)
        +departed(ship)
    }
    class Ship {
        +requestDocking()
        +depart()
    }
    class DockingPad {
        +isFree() boolean
        +occupy()
        +release()
    }
    class Tug {
        +isFree() boolean
        +assign()
        +release()
    }

    Ship --> DockingControl : reports to
    DockingControl --> DockingPad : directs
    DockingControl --> Tug : directs
```

| Role | In this example |
|---|---|
| Mediator | `DockingControl` |
| Colleagues | `Ship`, `DockingPad`, `Tug` |

There is only one way to run arrivals, so there is no mediator interface. Add one when a second kind of control, such as a backup system, has to plug in.

### What changed

| Before | After |
|---|---|
| Ships, pads and tugs hold references to each other | Each colleague knows only `DockingControl`, or nothing at all |
| Docking rules are split across `Ship` and `DockingPad` | All the rules live in `DockingControl` |
| A ship waits on every pad's list | One line of waiting ships, served in order |
| Each tug tracks the ship it serves | Docking control records which pad and tug each ship has |
| A new participant edits all three classes | A new participant is one colleague and a change to the mediator |

## When to use it

- Several objects interact in tangled ways, and each change to how they cooperate touches many classes.
- The rules about *who does what next* matter more than any one object's work, and deserve a home of their own.
- You want to reuse a colleague, such as a pad, somewhere else without dragging the others along.

## When not to use it

- Two objects talk to each other in one simple way. A direct call is clearer than a coordinator in between.
- The mediator becomes a god object. Every new rule lands in it, and it ends up knowing everything and doing everything. Keep it to coordination; real work belongs in the colleagues, and a mediator that keeps growing should be split, for example arrivals and departures.
- The colleagues just need to hear about changes, with no decision to make. That is Observer, and it is simpler.

## Often confused with

- **Observer** also decouples senders from receivers, but the subject only broadcasts; it has no coordination logic, and each listener decides for itself. A mediator *decides*: it chooses who acts and in what order. A mediator often uses Observer underneath to hear its colleagues' events.
- **Facade** also sits in front of several objects, but it simplifies a subsystem for *outside* callers, and the subsystems never know it exists. Colleagues know their mediator and talk to it; the traffic goes both ways.

## Principles applied

- [Loose coupling](../../principles.md#loose-coupling): ships, pads and tugs no longer know each other. Each can change, or be tested, on its own.
- [Single responsibility](../../principles.md#single-responsibility): the docking rules live only in `DockingControl`; each colleague does just its own job.

## Example

All three languages run the same demo. Tycho has one docking pad and one tug. The courier *Swift* and the hauler *Ore Mule* both ask to dock. Swift gets the pad, Ore Mule waits, and when Swift leaves, Ore Mule docks:

```
Swift asks to dock
Swift docks at Pad 1, guided by Tug 1
Ore Mule asks to dock
Ore Mule waits in line, position 1
Swift leaves Pad 1 with Tug 1
Ore Mule docks at Pad 1, guided by Tug 1
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :mediator-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :mediator-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/mediator/python && python -m mediator.demo` |

## In Java

A ship knows nothing but docking control. Both of its actions are a single call:

```java
public void requestDocking() {
    control.requestDocking(this);
}

public void depart() {
    control.departed(this);
}
```

Docking control receives the events. A request joins the line, and a departure frees the pad and the tug; both then try to dock whoever is waiting:

```java
public void requestDocking(Ship ship) {
    if (docked.containsKey(ship) || waiting.contains(ship)) {
        throw new IllegalStateException(ship.name() + " has already asked to dock");
    }
    log.accept(ship.name() + " asks to dock");
    waiting.addLast(ship);
    dockWaitingShips();
    if (waiting.contains(ship)) {
        log.accept("%s waits in line, position %d".formatted(ship.name(), waiting.size()));
    }
}

public void departed(Ship ship) {
    var berth = docked.remove(ship);
    if (berth == null) {
        throw new IllegalStateException(ship.name() + " is not docked");
    }
    berth.pad().release();
    berth.tug().release();
    log.accept("%s leaves %s with %s".formatted(ship.name(), berth.pad().name(), berth.tug().name()));
    dockWaitingShips();
}
```

The one rule for who docks next lives in one private method:

```java
private void dockWaitingShips() {
    while (!waiting.isEmpty()) {
        var pad = pads.stream().filter(DockingPad::isFree).findFirst();
        var tug = tugs.stream().filter(Tug::isFree).findFirst();
        if (pad.isEmpty() || tug.isEmpty()) {
            return;
        }
        dock(waiting.removeFirst(), pad.get(), tug.get());
    }
}
```

The log is a `Consumer<String>`: the demo passes `System.out::println`, and the tests pass `log::add` on a list.

## In Kotlin

Kotlin changes little about the pattern; it shortens the code around it. `check` and `checkNotNull` replace the explicit throws, and the elvis operator `?: return` stops as soon as a pad or a tug is missing:

```kotlin
fun departed(ship: Ship) {
    val berth = checkNotNull(docked.remove(ship)) { "${ship.name} is not docked" }
    berth.pad.release()
    berth.tug.release()
    log("${ship.name} leaves ${berth.pad.name} with ${berth.tug.name}")
    dockWaitingShips()
}

private fun dockWaitingShips() {
    while (waiting.isNotEmpty()) {
        val pad = pads.firstOrNull { it.isFree } ?: return
        val tug = tugs.firstOrNull { it.isFree } ?: return
        dock(waiting.removeFirst(), pad, tug)
    }
}
```

A colleague's actions are expression bodies, and a pad's state is a property that only the pad can change:

```kotlin
class Ship(val name: String, private val control: DockingControl) {

    fun requestDocking() = control.requestDocking(this)

    fun depart() = control.departed(this)
}

class DockingPad(val name: String) {

    var isFree = true
        private set
```

## In Python

The mediator and the ship refer to each other, which Python modules cannot import in a circle. Docking control imports the colleagues only for type checking, so the dependency at runtime runs one way:

```python
if TYPE_CHECKING:
    from mediator.colleagues import DockingPad, Ship, Tug
```

The log is any callable, and the line of waiting ships is a `deque`:

```python
def request_docking(self, ship: Ship) -> None:
    if ship in self._docked or ship in self._waiting:
        raise RuntimeError(f"{ship.name} has already asked to dock")
    self._log(f"{ship.name} asks to dock")
    self._waiting.append(ship)
    self._dock_waiting_ships()
    if ship in self._waiting:
        self._log(f"{ship.name} waits in line, position {len(self._waiting)}")
```

`next(..., None)` finds the first free pad or tug, and `None` means nothing is free:

```python
def _dock_waiting_ships(self) -> None:
    while self._waiting:
        pad = next((p for p in self._pads if p.is_free), None)
        tug = next((t for t in self._tugs if t.is_free), None)
        if pad is None or tug is None:
            return
        self._dock(self._waiting.popleft(), pad, tug)
```

The demo passes `print` as the log, and the tests pass a list's `append`. Ships are plain objects compared by identity, so they work as dictionary keys without defining `__eq__`.

## In the wild

- **Java:** `javax.swing.ButtonGroup`, which keeps radio buttons from knowing each other: selecting one makes the group deselect the rest.
- **GUI forms:** a dialog's controller listens to its widgets and enables, fills or hides the others, so the widgets never reference each other.
