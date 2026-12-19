# Builder

> **Intent:** Build a complex object step by step through a separate builder, so the construction reads clearly and the object is only created once it is valid.

## The problem

The shipyard at Tycho Spaceport specifies every ship it builds: a name, an engine, a cargo bay, a crew, life support and comms. Most ships use only some of these parts. A probe has no crew and no cargo bay; a tug has no cargo bay either. The first `Ship` class took every part in one constructor, and grew shorter constructors for the common cases.

```mermaid
classDiagram
    class Ship {
        +Ship(name)
        +Ship(name, engine)
        +Ship(name, engine, cargoTonnes)
        +Ship(name, engine, cargoTonnes, crew, lifeSupport, comms)
    }
```

```java
class Ship {

    Ship(String name) {
        this(name, Engine.ION);
    }

    Ship(String name, Engine engine) {
        this(name, engine, 0);
    }

    Ship(String name, Engine engine, int cargoTonnes) {
        this(name, engine, cargoTonnes, 0, false, Comms.SHORT_RANGE);
    }

    Ship(String name, Engine engine, int cargoTonnes, int crew, boolean lifeSupport, Comms comms) {
        ...
    }
}

var swift = new Ship("Swift", Engine.CHEMICAL, 20, 2, true, Comms.SHORT_RANGE);
var lookout = new Ship("Lookout", Engine.ION, 0, 0, false, Comms.DEEP_SPACE);
var oreMule = new Ship("Ore Mule", Engine.ION, 4, 300, false, Comms.SHORT_RANGE);
```

Three problems showed up:

1. **Unreadable calls.** `20, 2, true` says nothing on its own. The order for *Ore Mule* swapped cargo and crew, and it still compiled.
2. **Invalid ships get built.** Nothing stops a ship with 300 crew and no life support. The mistake is found at launch control, or never.
3. **Every new part reshapes the constructor.** Adding one more part means another argument at every call, or another constructor in the chain.

This design breaks one principle:

- [Single responsibility](../../principles.md#single-responsibility): `Ship` both describes a finished ship and assembles one from loose arguments. Assembly has no home of its own, so no one checks that the parts make sense together (problem 2).

## The pattern

Move the assembly into its own object:

- **`Ship`** is the product. It is immutable and has no public constructor.
- **`Ship.Builder`** is the builder. It has one named step per part (`name`, `engine`, `cargoBay`, `crew`, `lifeSupport`, `comms`), a default for every part that has one, and a `build()` that checks the parts and only then creates the ship.

Each step names the part it sets, so a call reads like the specification. Steps can come in any order, and parts left out keep their default. `build()` is the one place that knows the rules: a ship needs a name, and a crewed ship needs life support. An invalid ship is rejected with a clear message before it exists. A new part is one new step, and existing calls don't change.

## Structure

```mermaid
classDiagram
    class Ship {
        -Ship(builder)
        +builder() Builder$
        +name() String
        +engine() Engine
        +cargoTonnes() int
        +crew() int
        +hasLifeSupport() boolean
        +comms() Comms
    }
    class Builder {
        +name(name) Builder
        +engine(engine) Builder
        +cargoBay(tonnes) Builder
        +crew(crew) Builder
        +lifeSupport() Builder
        +comms(comms) Builder
        +build() Ship
    }

    Builder ..> Ship : creates
```

| Role | In this example |
|---|---|
| Product | `Ship` |
| Builder | `Ship.Builder` |

### What changed

| Before | After |
|---|---|
| A row of positional arguments | One named step per part |
| Unused parts passed as `0`, `false` or a default | Parts left out keep their default |
| Nothing checks that the parts fit together | `build()` rejects an invalid ship before it exists |
| A new part changes every call or adds a constructor | A new part is one new step |
| `Ship` describes and assembles | `Ship` describes; `Ship.Builder` assembles |

## When to use it

- An object has many parts, most of them optional.
- Some combinations of parts are invalid, and the object should never exist in such a state.
- The object should be immutable, but it is specified a bit at a time, for example while reading a form or a file.

## When not to use it

- The object has three or four parts that are all required. A constructor is shorter and just as clear.
- The language has named and default arguments. In Kotlin and Python a constructor with validation covers most of what a builder does; see below.
- A builder is a second class that must list every part again. Every new part is written twice.

## Often confused with

- **Abstract Factory** returns each product of a family in one call, and its point is *which* family. Builder makes *one* object over several calls, in any order, and validates only at the end.
- **Factory Method** lets a subclass decide which class to create, in one call. Builder doesn't change the class; it changes *how* the one class is put together.

## Principles applied

- [Single responsibility](../../principles.md#single-responsibility): `Ship` only describes a finished ship; `Ship.Builder` collects the parts and checks them before the ship exists.

## Example

All three languages run the same demo. The shipyard specifies the courier *Swift* and the probe *Lookout*, then tries to order a hauler with a crew but no life support:

```
Swift    chemical engine, 20 t cargo, crew 2, life support, short-range comms
Lookout  ion engine, 0 t cargo, crew 0, no life support, deep-space comms
Ordering Ore Mule with a crew of 4 and no life support...
Rejected: A crewed ship needs life support
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :builder-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :builder-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/builder/python && python -m builder.demo` |

## In Java

The builder holds the defaults and returns itself from every step:

```java
public static final class Builder {

    private String name;
    private Engine engine = Engine.ION;
    private int cargoTonnes;
    private int crew;
    private boolean lifeSupport;
    private Comms comms = Comms.SHORT_RANGE;

    private Builder() {
    }

    public Builder name(String name) {
        this.name = name;
        return this;
    }
```

`build()` checks the rules, then hands itself to the private `Ship` constructor:

```java
public Ship build() {
    if (name == null || name.isBlank()) {
        throw new IllegalStateException("A ship needs a name");
    }
    if (cargoTonnes < 0) {
        throw new IllegalStateException("Cargo capacity cannot be negative");
    }
    if (crew < 0) {
        throw new IllegalStateException("Crew cannot be negative");
    }
    if (crew > 0 && !lifeSupport) {
        throw new IllegalStateException("A crewed ship needs life support");
    }
    return new Ship(this);
}
```

A specification reads top to bottom, and the probe only names what differs from the defaults:

```java
var swift = Ship.builder()
        .name("Swift")
        .engine(Engine.CHEMICAL)
        .cargoBay(20)
        .crew(2)
        .lifeSupport()
        .build();
var lookout = Ship.builder()
        .name("Lookout")
        .comms(Comms.DEEP_SPACE)
        .build();
```

`Ship` copies the builder's values into `final` fields, so building more ships from the same builder never changes one already built. `build()` throws `IllegalStateException` because the builder, not an argument, is in the wrong state.

## In Kotlin

Kotlin has the builder's features built in. Named arguments make each call readable, default values replace the steps you skip, and `init` checks the rules before the object exists. So there is no builder class, only a data class:

```kotlin
data class Ship(
    val name: String,
    val engine: Engine = Engine.ION,
    val cargoTonnes: Int = 0,
    val crew: Int = 0,
    val lifeSupport: Boolean = false,
    val comms: Comms = Comms.SHORT_RANGE,
) {
    init {
        require(name.isNotBlank()) { "A ship needs a name" }
        require(cargoTonnes >= 0) { "Cargo capacity cannot be negative" }
        require(crew >= 0) { "Crew cannot be negative" }
        require(crew == 0 || lifeSupport) { "A crewed ship needs life support" }
    }
}
```

```kotlin
val swift = Ship(
    name = "Swift",
    engine = Engine.CHEMICAL,
    cargoTonnes = 20,
    crew = 2,
    lifeSupport = true,
)
val lookout = Ship(name = "Lookout", comms = Comms.DEEP_SPACE)
```

The name has no default, so the compiler, not `build()`, rejects a ship without one. `copy(...)` also runs `init`, so a copy can't break the rules either. A builder is still worth writing when the parts arrive over time and the half-specified ship has to be passed around before it is built.

## In Python

Python is the same story as Kotlin: keyword arguments and defaults do the builder's job, and `__post_init__` checks the rules. A frozen dataclass makes the ship immutable, and `kw_only=True` forbids positional arguments, so every call has to name its parts:

```python
@dataclass(frozen=True, kw_only=True)
class Ship:
    name: str
    engine: Engine = Engine.ION
    cargo_tonnes: int = 0
    crew: int = 0
    life_support: bool = False
    comms: Comms = Comms.SHORT_RANGE

    def __post_init__(self) -> None:
        if not self.name.strip():
            raise ValueError("A ship needs a name")
        if self.cargo_tonnes < 0:
            raise ValueError("Cargo capacity cannot be negative")
        if self.crew < 0:
            raise ValueError("Crew cannot be negative")
        if self.crew > 0 and not self.life_support:
            raise ValueError("A crewed ship needs life support")
```

```python
swift = Ship(
    name="Swift",
    engine=Engine.CHEMICAL,
    cargo_tonnes=20,
    crew=2,
    life_support=True,
)
lookout = Ship(name="Lookout", comms=Comms.DEEP_SPACE)
```

`dataclasses.replace` creates a new ship and runs `__post_init__` again, like Kotlin's `copy`. Assigning to a field raises `FrozenInstanceError`.

## In the wild

- **Java:** `StringBuilder`; `HttpRequest.newBuilder()` and `HttpClient.newBuilder()` in `java.net.http`; `Stream.builder()`; `Locale.Builder`.
- **Kotlin:** `buildString { … }` and `buildList { … }` hide a builder behind a lambda.
- **Python:** SQLAlchemy's `select(User).where(…).order_by(…)`, which builds a query one clause at a time.
