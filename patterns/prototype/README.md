# Prototype

> **Intent:** Create new objects by copying a ready-made example, so clients get fully configured objects without knowing their classes or setup steps.

## The problem

The shipyard at Tycho Spaceport builds most of its ships to a few standard configurations: a standard courier has a chemical engine, life support and a 20 t cargo bay; an ore hauler has an ion engine, life support and a 300 t bay. Every system that needs a new ship sets it up itself. The shipyard's order desk switches on a type name, and mission control has its own copy of the courier setup for ordering replacements.

```mermaid
classDiagram
    class ShipyardOrders {
        +order(type, name) Ship
    }
    class MissionControl {
        +replacementCourier(name) Ship
    }
    class Ship {
        +Ship(name, crew)
        +addModule(module)
    }

    ShipyardOrders --> Ship : creates and sets up
    MissionControl --> Ship : creates and sets up
```

```java
class ShipyardOrders {

    Ship order(String type, String name) {
        switch (type) {
            case "courier" -> {
                var ship = new Ship(name, 2);
                ship.addModule("chemical engine");
                ship.addModule("life support");
                ship.addModule("cargo bay 20 t");
                return ship;
            }
            case "hauler" -> {
                var ship = new Ship(name, 4);
                ship.addModule("ion engine");
                ship.addModule("life support");
                ship.addModule("cargo bay 300 t");
                return ship;
            }
            default -> throw new IllegalArgumentException("Unknown ship type " + type);
        }
    }
}

class MissionControl {

    Ship replacementCourier(String name) {
        var ship = new Ship(name, 2);
        ship.addModule("chemical engine");
        ship.addModule("life support");
        return ship;
    }
}
```

Three problems showed up:

1. **The setup is repeated, and the copies drift.** When the standard courier got a cargo bay, the order desk was updated and mission control was not. Its replacement couriers leave with no bay.
2. **Clients know how every ship is put together.** Anyone who needs a courier must know its class, its crew and every module, so a change to the standard configuration touches every client.
3. **New configurations need new code.** When the Mars shipyard sends a "dust courier" configuration in a file, it can't be used until someone adds a `case` and redeploys.

This design breaks two principles:

- [DRY](../../principles.md#dont-repeat-yourself-dry): each standard configuration is written out in several places (problem 1).
- [Dependency inversion](../../principles.md#dependency-inversion): the clients depend on the concrete setup of each ship instead of asking for one by name (problems 2 and 3).

## The pattern

Set each configuration up once, as a finished example, and make new ships by copying it:

- **`Ship`** is the prototype. Its `copy()` returns a new ship with the same name, crew and modules. The copy gets its own module list, so changing a copy never changes the prototype, and changing the prototype never changes earlier copies.
- **`ShipCatalogue`** is the registry. `register(key, prototype)` stores a template under a key, and `create(key)` returns a fresh copy of it. An unknown key is rejected with a clear message.

A client asks the catalogue for a `"standard courier"`, then renames it or adds a module. It never repeats the setup and never names a class. A configuration read from a file at runtime becomes one more `register` call.

## Structure

```mermaid
classDiagram
    class ShipCatalogue {
        -Map templates
        +register(key, prototype)
        +create(key) Ship
    }
    class Ship {
        +copy() Ship
        +rename(name)
        +addModule(module)
        +name() String
        +crew() int
        +modules() List~String~
    }

    ShipCatalogue o-- Ship : templates
    ShipCatalogue ..> Ship : copies
```

| Role | In this example |
|---|---|
| Prototype | `Ship`, through `copy()` |
| Prototype registry | `ShipCatalogue` |
| Client | the demo, asking the catalogue for ships by key |

### What changed

| Before | After |
|---|---|
| Each client repeats the setup calls | Each configuration is set up once, in its template |
| A `switch` on a type name picks the setup | `create(key)` looks the template up and copies it |
| Clients know the class and every module | Clients know a key; the template knows the rest |
| A new configuration means a new `case` | A new configuration is one `register` call, even at runtime |

## When to use it

- Objects are set up in a few standard ways, and many places need new ones.
- Configurations are only known at runtime, for example loaded from a file.
- Setting an object up is expensive or long, and copying a finished one is cheaper.
- Clients should get a ready object without knowing its class.

## When not to use it

- The object is immutable. A shared instance does the job, and there is nothing to copy.
- The object holds things that must not be duplicated, such as an open connection, or graphs with cycles. Writing a correct deep copy becomes the hard part.
- There is one configuration. A factory method or a constructor with defaults is simpler.

## Often confused with

- **Builder** assembles an object step by step from nothing and validates it at the end. Prototype starts from a *finished* object and copies it. They combine well: build the template once, then copy it.
- **Abstract Factory** has one class per family and a method per product. A prototype registry can stand in for one: instead of a factory class per family, register one template per product and copy it, with no new classes.

## Principles applied

- [DRY](../../principles.md#dont-repeat-yourself-dry): each standard configuration is set up once, in its template; every new ship is a copy of it.
- [Dependency inversion](../../principles.md#dependency-inversion): clients ask the catalogue for a key and get a copy; they no longer depend on how each ship is put together.

## Example

All three languages run the same demo. The catalogue holds two templates, a standard courier and an ore hauler. Two couriers are created from the same template; only the first is renamed *Swift* and given deep-space comms. The second courier and the template itself are printed to show that neither changed:

```
Courier 1 -> Swift (crew 2): chemical engine, life support, cargo bay 20 t, deep-space comms
Courier 2 -> Standard courier (crew 2): chemical engine, life support, cargo bay 20 t
Template  -> Standard courier (crew 2): chemical engine, life support, cargo bay 20 t
Hauler    -> Ore Mule (crew 4): ion engine, life support, cargo bay 300 t
Ordering a heavy tug...
Rejected: No template named heavy tug
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :prototype-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :prototype-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/prototype/python && python -m prototype.demo` |

## In Java

`copy()` calls a private copy constructor, which gives the copy its own module list:

```java
private Ship(Ship prototype) {
    this.name = prototype.name;
    this.crew = prototype.crew;
    this.modules = new ArrayList<>(prototype.modules);
}

public Ship copy() {
    return new Ship(this);
}
```

The modules are immutable strings, so copying the list is a full deep copy. Mutable modules would have to be copied one by one as well. `Cloneable` is avoided on purpose: it declares no method, and `Object.clone()` is shallow and bypasses constructors, so a copy constructor is clearer and safer.

The catalogue rejects a duplicate key and an unknown one:

```java
public void register(String key, Ship prototype) {
    if (templates.putIfAbsent(key, prototype) != null) {
        throw new IllegalArgumentException("A template named " + key + " is already registered");
    }
}

public Ship create(String key) {
    var prototype = templates.get(key);
    if (prototype == null) {
        throw new IllegalArgumentException("No template named " + key);
    }
    return prototype.copy();
}
```

## In Kotlin

The obvious tool is a data class, but its generated `copy()` is shallow: the copy shares the original's `MutableList`. A test shows the trap:

```kotlin
val underTest = ShallowShip("Standard courier", mutableListOf("chemical engine"))

underTest.copy(name = "Swift").modules += "deep-space comms"

assertThat(underTest.modules).containsExactly("chemical engine", "deep-space comms")
```

So `Ship` is a plain class that keeps its own copy of the list and hands out read-only snapshots. Its `copy()` goes through the constructor, which copies the list again. A property setter replaces `rename()` and still checks the name:

```kotlin
class Ship(name: String, val crew: Int, modules: List<String>) {

    var name: String = requireName(name)
        set(value) {
            field = requireName(value)
        }

    private val fitted = modules.toMutableList()

    val modules: List<String>
        get() = fitted.toList()

    fun copy() = Ship(name, crew, fitted)

    fun addModule(module: String) {
        fitted += module
    }
}
```

`requireNotNull` turns a missing template into a clear error in one line:

```kotlin
fun create(key: String): Ship {
    val prototype = requireNotNull(templates[key]) { "No template named $key" }
    return prototype.copy()
}
```

## In Python

The standard library already has `copy.copy` and `copy.deepcopy`. `copy.copy` would share the module list, the same trap as Kotlin's data class. `copy.deepcopy` would work, but it copies everything it can reach, including anything added later that should stay shared. An explicit `copy()` method says exactly what is copied:

```python
@dataclass
class Ship:
    name: str
    crew: int
    modules: list[str]

    def __post_init__(self) -> None:
        _require_name(self.name)
        self.modules = list(self.modules)

    def copy(self) -> "Ship":
        return Ship(self.name, self.crew, list(self.modules))
```

The dataclass also gives `==`, so a test can check that a copy equals its prototype with a plain `assert copy == under_test`. A dictionary is the registry:

```python
def create(self, key: str) -> Ship:
    if key not in self._templates:
        raise ValueError(f"No template named {key}")
    return self._templates[key].copy()
```

## In the wild

- **Java:** `Object.clone()`, overridden by arrays and collections such as `ArrayList` and `HashMap` to return a copy of the same class.
- **Kotlin:** the `copy()` of every data class.
- **Python:** the `copy` module, which classes customise through `__copy__` and `__deepcopy__`.
