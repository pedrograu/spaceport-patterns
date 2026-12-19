# Abstract Factory

> **Intent:** Provide one interface for creating a family of related objects, so a client can switch whole families without naming concrete classes.

## The problem

Orbital Freight fits every hauler with an engine, life support and comms. The modules must suit the world the hauler operates from: on Mars they have to survive dust, on Europa radiation and cold. The Mars shipyard and the Europa shipyard share one `ShipAssembly`, and it checks the site once for every module it fits.

```mermaid
classDiagram
    class ShipAssembly {
        +buildHauler(site) Hauler
    }
    class DustFilteredEngine
    class ShieldedEngine
    class DryAirRecycler
    class HeatedAirRecycler
    class StormProofRelay
    class HardenedTransceiver

    ShipAssembly --> DustFilteredEngine : creates
    ShipAssembly --> ShieldedEngine : creates
    ShipAssembly --> DryAirRecycler : creates
    ShipAssembly --> HeatedAirRecycler : creates
    ShipAssembly --> StormProofRelay : creates
    ShipAssembly --> HardenedTransceiver : creates
```

```java
class ShipAssembly {

    Hauler buildHauler(Site site) {
        Engine engine = site == Site.MARS ? new DustFilteredEngine() : new ShieldedEngine();
        LifeSupport lifeSupport = site == Site.MARS ? new DryAirRecycler() : new HeatedAirRecycler();
        Comms comms = site == Site.MARS ? new StormProofRelay() : new HardenedTransceiver();
        return new Hauler(engine, lifeSupport, comms);
    }
}
```

Three problems showed up:

1. **Mixed families.** Each module is chosen on its own, so nothing keeps them together. One wrong check and a hauler leaves Mars with a dust-filtered engine and Europa's heated air recycler.
2. **Every new site edits every branch.** When Orbital Freight opens a third shipyard, each of the three checks has to be found and changed, and the two working sites retested.
3. **The assembly knows every module.** `ShipAssembly` names all six concrete classes, so it changes whenever any module does, and it can't be tested without real ones.

This design breaks two principles:

- [Dependency inversion](../../principles.md#dependency-inversion): the high-level assembly depends on the concrete modules instead of on abstractions (problem 3).
- [Open-closed](../../principles.md#open-closed): adding a site means editing code that already works (problem 2).

## The pattern

Put the creation of the whole family behind one interface:

- **`ModuleSupplier`** is the abstract factory: it creates an engine, a life support and a comms.
- **`MarsModules`** and **`EuropaModules`** are the concrete factories. Each one creates only modules for its own site.
- **`Engine`**, **`LifeSupport`** and **`Comms`** are the products the assembly works with. It never sees their concrete classes.
- **`ShipAssembly`** is the client. It is given one supplier and asks it for every module.

Because a single supplier makes every module of a hauler, the modules always come from the same family: problem 1 can no longer happen. The Mars shipyard builds its assembly with `MarsModules`, the Europa shipyard with `EuropaModules`, and the assembly code is the same. A new site is a new supplier with its modules, and nothing existing changes.

## Structure

```mermaid
classDiagram
    class ShipAssembly {
        -ModuleSupplier supplier
        +buildHauler() Hauler
    }
    class ModuleSupplier {
        <<interface>>
        +engine() Engine
        +lifeSupport() LifeSupport
        +comms() Comms
    }
    class MarsModules
    class EuropaModules
    class Engine {
        <<interface>>
        +site() Site
        +description() String
    }
    class LifeSupport {
        <<interface>>
    }
    class Comms {
        <<interface>>
    }
    class DustFilteredEngine
    class ShieldedEngine

    ShipAssembly o-- ModuleSupplier : uses
    ModuleSupplier <|.. MarsModules
    ModuleSupplier <|.. EuropaModules
    ModuleSupplier ..> Engine : creates
    ModuleSupplier ..> LifeSupport : creates
    ModuleSupplier ..> Comms : creates
    Engine <|.. DustFilteredEngine
    Engine <|.. ShieldedEngine
    MarsModules ..> DustFilteredEngine : creates
    EuropaModules ..> ShieldedEngine : creates
```

The diagram shows only the engines; life support and comms follow the same shape.

| Role | In this example |
|---|---|
| Abstract factory | `ModuleSupplier` |
| Concrete factories | `MarsModules`, `EuropaModules` |
| Abstract products | `Engine`, `LifeSupport`, `Comms` |
| Concrete products | Mars: `DustFilteredEngine`, `DryAirRecycler`, `StormProofRelay`; Europa: `ShieldedEngine`, `HeatedAirRecycler`, `HardenedTransceiver` |
| Client | `ShipAssembly` |

### What changed

| Before | After |
|---|---|
| `ShipAssembly` checks the site once per module | `ShipAssembly` asks one supplier for every module |
| Modules from two sites could end up in one hauler | One supplier makes the whole family, so the modules always match |
| A new site edits every check | A new site is a new supplier and its modules; nothing else changes |
| `ShipAssembly` names six concrete classes | `ShipAssembly` knows only `ModuleSupplier`, `Engine`, `LifeSupport` and `Comms` |

## When to use it

- Several objects must be used together, and mixing them across families is a bug.
- The same client code has to work with more than one family, chosen by configuration or environment.
- A `switch` on the same value repeats wherever one of the related objects is created.

## When not to use it

- There is only one family. Plain constructors are simpler.
- The objects are not related. If any engine works with any life support, separate factories, or none, are enough.
- The kinds of product change often. Adding a cargo bay means a new method on `ModuleSupplier` and on every supplier.

## Often confused with

- **Factory Method** creates *one* product, and a subclass decides which by overriding a method (inheritance). Abstract Factory is an object handed to the client that creates a *family* of products (composition). Each method of an abstract factory is often a factory method.
- **Builder** constructs one complex object step by step and hands it over at the end. Abstract Factory returns each product at once, and its point is *which* family they come from, not *how* they are put together.

## Principles applied

- [Dependency inversion](../../principles.md#dependency-inversion): `ShipAssembly` depends only on `ModuleSupplier` and the module interfaces, never on a concrete module.
- [Open-closed](../../principles.md#open-closed): a new site is a new supplier and its modules. The assembly is not edited.

## Example

All three languages run the same demo. The same assembly code builds one hauler from Mars modules and one from Europa modules, and prints what each was fitted with:

```
Mars hauler
  Engine:       dust-filtered ion engine
  Life support: dry-air recycler
  Comms:        storm-proof relay
Europa hauler
  Engine:       radiation-shielded ion engine
  Life support: heated air recycler
  Comms:        radiation-hardened transceiver
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :abstract-factory-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :abstract-factory-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/abstract-factory/python && python -m abstract_factory.demo` |

## In Java

The abstract factory has one method per product, each returning an interface:

```java
public interface ModuleSupplier {

    Engine engine();

    LifeSupport lifeSupport();

    Comms comms();
}
```

A concrete factory creates a new module of its own family on every call:

```java
public final class MarsModules implements ModuleSupplier {

    @Override
    public Engine engine() {
        return new DustFilteredEngine();
    }

    @Override
    public LifeSupport lifeSupport() {
        return new DryAirRecycler();
    }

    @Override
    public Comms comms() {
        return new StormProofRelay();
    }
}
```

The client receives the supplier and never asks which one it is:

```java
public Hauler buildHauler() {
    return new Hauler(supplier.engine(), supplier.lifeSupport(), supplier.comms());
}
```

`Hauler` is a record of its three modules, so the tests can check exactly what the assembly fitted.

## In Kotlin

The suppliers hold no state, so each becomes an `object`: there is one `MarsModules`, and no one has to create it. A whole family fits in one file:

```kotlin
class DustFilteredEngine : Engine {
    override val site = Site.MARS
    override val description = "dust-filtered ion engine"
}

class DryAirRecycler : LifeSupport {
    override val site = Site.MARS
    override val description = "dry-air recycler"
}

class StormProofRelay : Comms {
    override val site = Site.MARS
    override val description = "storm-proof relay"
}

object MarsModules : ModuleSupplier {
    override fun engine(): Engine = DustFilteredEngine()
    override fun lifeSupport(): LifeSupport = DryAirRecycler()
    override fun comms(): Comms = StormProofRelay()
}
```

The products declare `site` and `description` as interface properties instead of getter methods, and building a hauler is a single expression:

```kotlin
data class Hauler(val engine: Engine, val lifeSupport: LifeSupport, val comms: Comms)

class ShipAssembly(private val supplier: ModuleSupplier) {

    fun buildHauler() = Hauler(supplier.engine(), supplier.lifeSupport(), supplier.comms())
}
```

The demo passes the object itself: `ShipAssembly(MarsModules)`.

## In Python

Python checks types by shape, so the abstract factory and the abstract products are `Protocol`s. The concrete classes never name them:

```python
class ModuleSupplier(Protocol):
    def engine(self) -> Engine: ...

    def life_support(self) -> LifeSupport: ...

    def comms(self) -> Comms: ...
```

A product only needs a `site` and a `description`, so class attributes are enough:

```python
class DustFilteredEngine:
    site = Site.MARS
    description = "dust-filtered ion engine"
```

```python
class MarsModules:
    def engine(self) -> Engine:
        return DustFilteredEngine()

    def life_support(self) -> LifeSupport:
        return DryAirRecycler()

    def comms(self) -> Comms:
        return StormProofRelay()
```

`MarsModules` does not inherit from `ModuleSupplier`. A type checker still confirms it matches when it is passed to `ShipAssembly`, and the tests pass a plain fake supplier the same way.

## In the wild

- **Java:** `java.sql.Connection` creates `Statement`, `PreparedStatement` and `Blob` objects that all belong to one database driver; Swing's `LookAndFeel` swaps the whole family of component renderers at once.
- **Python:** DB-API 2.0 drivers such as `sqlite3` each offer the same `connect`, type constructors like `Binary` and error classes, so code switches databases by switching the module.
