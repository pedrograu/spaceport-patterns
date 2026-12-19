# Composite

> **Intent:** Compose objects into trees and let clients treat a single object and a group of objects the same way.

## The problem

Orbital Freight's fleet is a tree. The fleet is made of squadrons, a squadron holds ships and sometimes smaller squadrons, and every ship is assembled from modules. Mission control needs the total mass of any part of it before a launch window, and a printed breakdown to check against the manifests. The first `FleetReport` walked the tree by hand:

```mermaid
classDiagram
    class FleetReport {
        +totalMass(squadron) int
        +describe(squadron) List~String~
    }
    class Squadron {
        +members() List~Object~
    }
    class Ship {
        +modules() List~ShipModule~
    }
    class ShipModule {
        +massTonnes() int
    }

    FleetReport --> Squadron
    FleetReport --> Ship
    FleetReport --> ShipModule
    Squadron o-- Ship
    Squadron o-- Squadron
    Ship o-- ShipModule
```

```java
class FleetReport {

    int totalMass(Squadron squadron) {
        int total = 0;
        for (Object member : squadron.members()) {
            if (member instanceof Ship ship) {
                for (ShipModule module : ship.modules()) {
                    total += module.massTonnes();
                }
            } else if (member instanceof Squadron inner) {
                total += totalMass(inner);
            }
        }
        return total;
    }
}
```

`describe()` repeated the same loops and type checks, adding indentation at each level. Three problems followed:

1. **Every client tells leaves from groups.** `FleetReport`, and any other code that reads the fleet, has to check at each level whether it holds a module, a ship or a squadron.
2. **A new level edits every client.** When convoys were added inside squadrons, every loop that walks the fleet needed a new branch.
3. **The walk is written again for each question.** Mass, the printed breakdown and every new report carry their own copy of the same nested loops.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): a new kind of group means editing every client that walks the fleet (problem 2).
- [Program to an interface](../../principles.md#program-to-an-interface-not-an-implementation): clients are written against `Ship`, `Squadron` and `ShipModule` and switch on them (problem 1), so there is no common type to put the walk behind (problem 3).

## The pattern

Give everything in the tree one interface, and let groups answer by asking their parts:

- **`FleetPart`** is the interface: a name, a mass and a description.
- **`ShipModule`** is a leaf. It answers from its own data.
- **`Group`** is the composite. Its mass is the sum of its parts' masses, and its description is its own line followed by each part's lines, indented. **`Ship`** (a group of modules) and **`Squadron`** (a group of any fleet parts) only say what they may hold.

Mission control holds a `FleetPart` and calls `massTonnes()` or `describe()`, whether it holds one engine, one ship or the whole fleet. The walk lives in `Group`, once. A convoy is a new `Group` subclass, and no client changes.

Child management lives only on the composites: a group takes its parts in its constructor, and `FleetPart` has no `add` method. This is the *safe* choice, since nobody can add a part to an engine. The *transparent* choice puts `add` on `FleetPart` so clients never need to know what they hold, at the cost of leaves that must refuse it at runtime.

## Structure

```mermaid
classDiagram
    class FleetPart {
        <<interface>>
        +name() String
        +massTonnes() int
        +describe() List~String~
    }
    class ShipModule {
        -String name
        -int massTonnes
    }
    class Group {
        <<abstract>>
        -List~FleetPart~ parts
    }
    class Ship
    class Squadron
    class MissionControl

    FleetPart <|.. ShipModule
    FleetPart <|.. Group
    Group o-- FleetPart : parts
    Group <|-- Ship
    Group <|-- Squadron
    MissionControl --> FleetPart : asks
```

| Role | In this example |
|---|---|
| Component | `FleetPart` |
| Leaf | `ShipModule` |
| Composite | `Group`, with `Ship` and `Squadron` |
| Client | Mission control (the demo): any code holding a `FleetPart` |

### What changed

| Before | After |
|---|---|
| `FleetReport` checks the type of every member | Every member is a `FleetPart` and answers for itself |
| Nested loops, one per level | Each group asks its parts; the depth doesn't matter |
| A new level adds a branch to every loop | A new level is one new `Group` subclass |
| Each report repeats the walk | The walk lives in `Group`, once |

## When to use it

- The data is a part-whole hierarchy: things that contain things of the same kind, to any depth.
- Clients should not care whether they hold one item or a whole group.
- The same questions (size, cost, mass, rendering) are asked at every level.

## When not to use it

- The structure is flat or always exactly two levels deep: a list of lists is simpler.
- Leaves and groups have little in common. Forcing them under one interface leaves methods that make sense for only one side.
- The safe choice adds type checks back when clients must add parts to something they only know as a `FleetPart`. If that happens often, the transparent choice, or no pattern, may fit better.

## Often confused with

- **Decorator** also wraps objects behind the same interface, but a decorator holds exactly one child and adds behaviour to it. A composite holds many children and combines their answers.
- **Iterator** visits the items of a collection one by one without exposing how it is stored. A composite is often the structure an iterator walks; Composite is about treating a part and a whole alike, Iterator about visiting the items in order.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new level of the fleet is a new `Group` subclass; mission control's code stays untouched.
- [Program to an interface](../../principles.md#program-to-an-interface-not-an-implementation): clients hold a `FleetPart` and never ask whether it is a module, a ship or a squadron.

## Example

All three languages run the same demo. The squadron Lunar Freight has two ships: the hauler Dust Runner and the courier Swift, each with three modules. Mission control prints the squadron's breakdown, then its total mass, with the same two calls it would use on a single module.

```
Lunar Freight: 1268 t
  Dust Runner: 1190 t
    Engine: 300 t
    Life support: 40 t
    Cargo bay: 850 t
  Swift: 78 t
    Engine: 60 t
    Life support: 8 t
    Comms: 10 t
Total mass: 1268 t
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :composite-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :composite-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/composite/python && python -m composite.demo` |

## In Java

The component interface is shared by modules, ships and squadrons. A default method formats the one line every part starts with:

```java
public interface FleetPart {

    String name();

    int massTonnes();

    List<String> describe();

    default String summary() {
        return name() + ": " + massTonnes() + " t";
    }
}
```

The leaf is a record that describes itself in one line:

```java
public record ShipModule(String name, int massTonnes) implements FleetPart {

    public ShipModule {
        if (massTonnes <= 0) {
            throw new IllegalArgumentException("Mass must be positive: " + massTonnes + " t");
        }
    }

    @Override
    public List<String> describe() {
        return List.of(summary());
    }
}
```

The composite answers by asking its parts. It never checks what they are:

```java
@Override
public int massTonnes() {
    return parts.stream().mapToInt(FleetPart::massTonnes).sum();
}

@Override
public List<String> describe() {
    var lines = new ArrayList<String>();
    lines.add(summary());
    for (var part : parts) {
        part.describe().forEach(line -> lines.add("  " + line));
    }
    return lines;
}
```

`Ship` and `Squadron` only fix what they may hold, so a ship can't be given another ship:

```java
public Ship(String name, ShipModule... modules) {
    super(name, List.of(modules));
}
```

```java
public Squadron(String name, FleetPart... parts) {
    super(name, List.of(parts));
}
```

## In Kotlin

The pattern is the same; Kotlin makes it shorter. `name` and `massTonnes` become properties, a group's mass is a computed property, `flatMap` turns the description into one expression, and `vararg` constructors make each group a single line:

```kotlin
abstract class Group(override val name: String, private val parts: List<FleetPart>) : FleetPart {

    override val massTonnes get() = parts.sumOf { it.massTonnes }

    override fun describe() = listOf(summary()) + parts.flatMap { part -> part.describe().map { "  $it" } }
}

class Ship(name: String, vararg modules: ShipModule) : Group(name, modules.toList())

class Squadron(name: String, vararg parts: FleetPart) : Group(name, parts.toList())
```

## In Python

`FleetPart` is a `Protocol`, so modules and groups match it by shape, without inheriting from it. Its read-only properties are satisfied by the fields of a frozen dataclass and by a group's `@property` alike:

```python
class FleetPart(Protocol):
    @property
    def name(self) -> str: ...

    @property
    def mass_tonnes(self) -> int: ...

    def describe(self) -> list[str]: ...
```

```python
class Group:
    def __init__(self, name: str, parts: Iterable[FleetPart]) -> None:
        self.name = name
        self._parts = list(parts)

    @property
    def mass_tonnes(self) -> int:
        return sum(part.mass_tonnes for part in self._parts)

    def describe(self) -> list[str]:
        return [summary(self)] + [f"  {line}" for part in self._parts for line in part.describe()]


class Ship(Group):
    def __init__(self, name: str, *modules: ShipModule) -> None:
        super().__init__(name, modules)
```

Type hints are not enforced at runtime, so `Ship("Swift", another_ship)` would run; a type checker such as mypy catches it.

## In the wild

- **Java:** AWT's `Container`, which is a `Component` that holds other components; JavaFX's `Parent`, a `Node` whose children are nodes.
- **Spring:** `CompositeCacheManager` and `CompositePropertySource`, which combine several managers or sources behind the single-item interface.
- **Python:** `xml.etree.ElementTree.Element`, where an element holds child elements of the same type; tkinter frames, which are widgets that contain widgets.
