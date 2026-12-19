# Flyweight

> **Intent:** Share the common part of many similar objects instead of storing it in each one, so huge numbers of them fit in memory.

## The problem

Navigation at Tycho keeps a star chart of every navigation marker between Luna and the asteroid belt: thousands of buoys, but only three kinds of them.

- A **hazard buoy** warns of debris or radiation.
- A **waypoint** marks a fixed point on a published route.
- A **refuelling station** sells fuel to passing ships.

Each kind has a name, a symbol, a colour and a long description that pilots read on approach. The chart is loaded from a survey file with one line per marker, and the first version turned every line into a `Marker` that held its position and all of its kind's data:

```mermaid
classDiagram
    class StarChart {
        +load(lines)
    }
    class Marker {
        x int
        y int
        name String
        symbol String
        colour String
        description String
    }

    StarChart o-- Marker : holds thousands
```

```java
record Marker(int x, int y, String name, String symbol, String colour, String description) {
}

Marker parse(String line) {
    var fields = line.split(";");
    return new Marker(parseInt(fields[0]), parseInt(fields[1]), fields[2], fields[3], fields[4], fields[5]);
}
```

As the survey grew, two problems showed up:

1. **Memory grows with every marker.** Ten thousand markers hold ten thousand copies of the same three descriptions, although only the positions differ.
2. **The copies drift apart.** When the hazard clearance changed, the survey file was fixed in some lines and not others, so two hazard buoys now give pilots different distances.

This design breaks one principle:

- [Don't repeat yourself (DRY)](../../principles.md#dont-repeat-yourself-dry): what a hazard buoy *is* is stored once per buoy instead of once in the system (problem 2), and every copy costs memory (problem 1).

## The pattern

Split each marker in two:

- **`MarkerType`** is the *flyweight*: the name, symbol, colour and description, shared by every marker of that kind. It is immutable, so sharing it is safe.
- **`MarkerTypes`** is the *flyweight factory*. Asked for a type by key, it creates the type the first time and returns that same object every time after.
- **`Marker`** keeps only what is unique to one marker, its position, plus a reference to its type. To draw itself, it passes its position to the type.
- **`StarChart`** is the *client*: it places markers and asks the factory for their types.

Ten thousand markers now share three type objects (problem 1), and each kind's data lives in one place (problem 2).

## Structure

```mermaid
classDiagram
    class StarChart {
        +place(typeKey, x, y) Marker
        +markers() List~Marker~
        +markerCount() int
        +typeCount() int
    }
    class MarkerTypes {
        +get(key) MarkerType
        +count() int
    }
    class MarkerType {
        name String
        symbol String
        colour String
        description String
        +render(x, y) String
    }
    class Marker {
        x int
        y int
        +render() String
    }

    StarChart --> MarkerTypes : asks for types
    StarChart o-- Marker : holds thousands
    MarkerTypes --> MarkerType : creates once per key
    Marker --> MarkerType : shares
```

| Role | In this example |
|---|---|
| Flyweight (shared, intrinsic state) | `MarkerType` |
| Flyweight factory | `MarkerTypes` |
| Context (unique, extrinsic state) | `Marker` |
| Client | `StarChart` |

### What changed

| Before | After |
|---|---|
| Every marker holds its own copy of its kind's data | Every marker holds a reference to one shared `MarkerType` |
| 10,000 markers, 10,000 copies of the type data | 10,000 markers, 3 type objects |
| Fixing a description means fixing every marker | A description lives in one `MarkerType` |
| Markers are created straight from the file | `MarkerTypes` hands out the one instance per key |

## When to use it

- The program needs a very large number of objects, and memory is a real limit.
- Most of each object's state is the same as many others', and the part that differs is small and can be kept outside.
- The shared part can be made immutable.
- Code does not depend on the shared objects being distinct, for example by comparing them by identity.

## When not to use it

- There are hundreds of objects, not hundreds of thousands. The saving is too small to pay for the split.
- Most of the state is unique to each object, so there is little to share.
- The shared part must change per object. Then it isn't shared state, and the flyweight would need copying anyway.
- Measure first: many runtimes already share identical strings or small values for you.

## Often confused with

- **Singleton** also shares an instance, but exactly one for the whole system. A flyweight factory keeps one instance *per key*, and there can be many keys.
- **A cache** keeps results to avoid computing them again, and may drop them at any time. A flyweight keeps shared objects to save memory, and callers rely on getting the same instance.
- **Prototype** copies an existing object to make a new one. Flyweight does the opposite: it avoids copies by sharing one object.

## Principles applied

Flyweight is first a memory optimisation and fixes no SOLID principle. It does give the shared data a single home:

- [Don't repeat yourself (DRY)](../../principles.md#dont-repeat-yourself-dry): each kind's name, symbol, colour and description live in one `MarkerType`, so markers can't disagree about them.

## Example

All three languages run the same demo. It places 10,000 markers, cycling through hazard buoy, waypoint and refuelling station, with positions computed from the marker's number. Then it counts the objects and draws the first three markers:

```
Placed 10000 markers on the star chart
Marker type objects in memory: 3
[!] Hazard buoy (red) at (0, 0)
[*] Waypoint (blue) at (7, 13)
[F] Refuelling station (green) at (14, 26)
Markers 0 and 3 share one type object: yes
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :flyweight-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :flyweight-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/flyweight/python && python -m flyweight.demo` |

## In Java

The flyweight is a record, so its fields are final and it can be shared safely. It draws itself at a position it is given, not one it stores:

```java
public record MarkerType(String name, String symbol, String colour, String description) {

    public String render(int x, int y) {
        return "[" + symbol + "] " + name + " (" + colour + ") at (" + x + ", " + y + ")";
    }
}
```

The factory creates each type on the first request and returns the stored one after that. An unknown key is rejected, and nothing is stored for it:

```java
public MarkerType get(String key) {
    return created.computeIfAbsent(key, MarkerTypes::create);
}
```

A marker is just a position and a reference:

```java
public record Marker(MarkerType type, int x, int y) {

    public String render() {
        return type.render(x, y);
    }
}
```

## In Kotlin

The design is the same; the language trims the factory. `getOrPut` replaces `computeIfAbsent`, and an `operator fun get` lets callers write `types["hazard"]`:

```kotlin
operator fun get(key: String): MarkerType = created.getOrPut(key) { create(key) }
```

A `data class` with only `val` properties gives the immutable flyweight:

```kotlin
data class MarkerType(val name: String, val symbol: String, val colour: String, val description: String) {

    fun render(x: Int, y: Int) = "[$symbol] $name ($colour) at ($x, $y)"
}
```

The demo checks sharing with `===`, Kotlin's identity comparison; `==` would compare the data.

## In Python

A frozen dataclass makes the flyweight immutable, and `slots=True` drops the per-object `__dict__`, which matters when there are thousands of markers:

```python
@dataclass(frozen=True, slots=True)
class MarkerType:
    name: str
    symbol: str
    colour: str
    description: str

    def render(self, x: int, y: int) -> str:
        return f"[{self.symbol}] {self.name} ({self.colour}) at ({x}, {y})"
```

The factory uses `__getitem__` and `__len__`, so it reads like a dictionary: `types["hazard"]` and `len(types)`:

```python
class MarkerTypes:
    def __init__(self) -> None:
        self._created: dict[str, MarkerType] = {}

    def __getitem__(self, key: str) -> MarkerType:
        if key not in self._created:
            self._created[key] = _create(key)
        return self._created[key]

    def __len__(self) -> int:
        return len(self._created)
```

Sharing is checked with `is`, which compares identity.

## In the wild

- **Java:** `Integer.valueOf` returns shared instances for small values, at least from -128 to 127; `Boolean.valueOf` returns one of two shared objects.
- **Java:** `String.intern()` and the string pool, which make equal string literals share one object.
- **Python:** `sys.intern` for strings; CPython also shares the small integers from -5 to 256.
