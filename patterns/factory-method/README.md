# Factory Method

> **Intent:** Let subclasses decide which concrete class to create, so the code that uses the product never names it.

## The problem

Orbital Freight builds its own ships at two shipyards. Every ship goes through the same delivery: it is assembled, tested and fuelled. But each shipyard builds for its own world: Mars needs a `DustRunner` that survives dust storms, and Europa needs an `IceBreaker` that can work on the ice.

The first delivery software had one `Shipyard` class that checked where it was running before it built anything:

```mermaid
classDiagram
    class Shipyard {
        +deliver(site) Ship
    }
    class Ship {
        <<interface>>
    }
    class DustRunner
    class IceBreaker

    Shipyard --> DustRunner : creates
    Shipyard --> IceBreaker : creates
    Ship <|.. DustRunner
    Ship <|.. IceBreaker
```

```java
class Shipyard {
    Ship deliver(Site site) {
        Ship ship;
        if (site == Site.MARS) {
            ship = new DustRunner();
        } else if (site == Site.EUROPA) {
            ship = new IceBreaker();
        } else {
            throw new IllegalArgumentException("Unknown site " + site);
        }
        assemble(ship);
        test(ship);
        fuel(ship);
        return ship;
    }
}
```

Two problems followed:

1. **Every new shipyard edits `deliver()`.** When the company planned a third shipyard, the delivery steps that already worked had to be opened again for one more `else if`.
2. **Delivery depends on every ship class.** The steps only need *a* ship, but the class that runs them imports and constructs each concrete ship, so a change to any ship touches it.

This design breaks two principles:

- [Dependency inversion](../../principles.md#dependency-inversion): the high-level delivery steps depend on concrete ship classes instead of on `Ship` (problem 2).
- [Open-closed](../../principles.md#open-closed): adding a shipyard means modifying code that already works (problem 1).

## The pattern

Keep the steps in one place and move the single line that varies, "which ship do I build?", into a method that subclasses override:

- **`Shipyard`** is abstract. Its `deliver()` runs the fixed steps and asks `buildShip()` for the ship. It only ever sees a `Ship`.
- **`buildShip()`** is the *factory method*. `Shipyard` declares it but does not implement it.
- **`MarsShipyard`** returns a `DustRunner`; **`EuropaShipyard`** returns an `IceBreaker`.

The choice of ship is now made by choosing the shipyard. A new shipyard is a new subclass, and `deliver()` never changes.

## Structure

```mermaid
classDiagram
    class Shipyard {
        <<abstract>>
        +deliver() Ship
        #buildShip()* Ship
    }
    class MarsShipyard {
        #buildShip() Ship
    }
    class EuropaShipyard {
        #buildShip() Ship
    }
    class Ship {
        <<interface>>
        +name
        +feature
    }
    class DustRunner
    class IceBreaker

    Shipyard <|-- MarsShipyard
    Shipyard <|-- EuropaShipyard
    Shipyard --> Ship : delivers
    Ship <|.. DustRunner
    Ship <|.. IceBreaker
    MarsShipyard ..> DustRunner : creates
    EuropaShipyard ..> IceBreaker : creates
```

| Role | In this example |
|---|---|
| Creator | `Shipyard` |
| Concrete creators | `MarsShipyard`, `EuropaShipyard` |
| Product | `Ship` |
| Concrete products | `DustRunner`, `IceBreaker` |

### What changed

| Before | After |
|---|---|
| `deliver(site)` picks the ship with an `if` per site | Each shipyard subclass overrides `buildShip()` |
| `Shipyard` constructs every concrete ship | `Shipyard` only knows `Ship`; each subclass knows one ship |
| A new shipyard means editing `deliver()` | A new shipyard is one new subclass |

## When to use it

- A class runs the same steps for several kinds of object, and only the creation differs.
- The code that uses an object should not know its concrete class.
- Subclasses already exist for other reasons, and each one naturally knows what it should create.

## When not to use it

- There is only one product. A plain `new` is clearer than a subclass per product.
- The creation choice is data, not behaviour. Passing the product, or a function that makes it, into the constructor avoids a subclass per variant.
- The class has no shared steps around the creation. Then a factory method adds a hierarchy for nothing.

## Often confused with

- **Abstract Factory** creates a *family* of related products through an object you pass in. Factory Method creates *one* product through a method a subclass overrides.
- **Template Method** has the same shape: a fixed algorithm with steps for subclasses to fill in. Factory Method is the case where the step being filled in creates an object.
- **A static factory** such as `Ship.of(site)` is just a method that hides `new`. It is not overridden, so it still holds the `if` per site; it moves the problem rather than solving it.

## Principles applied

- [Dependency inversion](../../principles.md#dependency-inversion): `deliver()` depends only on `Ship`; the concrete ships are known only by the subclass that builds them.
- [Open-closed](../../principles.md#open-closed): a new shipyard is a new subclass. `deliver()` and the existing shipyards stay untouched.

## Example

All three languages run the same demo. Each shipyard delivers one ship through the same three steps:

```
Mars shipyard: assembling Dust Runner
Mars shipyard: testing Dust Runner, sealed against dust storms
Mars shipyard: Dust Runner fuelled and delivered
Europa shipyard: assembling Ice Breaker
Europa shipyard: testing Ice Breaker, hull heated against the ice
Europa shipyard: Ice Breaker fuelled and delivered
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :factory-method-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :factory-method-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/factory-method/python && python -m factory_method.demo` |

## In Java

The creator owns the steps and declares the factory method. `deliver()` is `final`, so subclasses can change what is built but not how it is delivered:

```java
public abstract class Shipyard {

    private final String name;
    private final Consumer<String> log;

    protected Shipyard(String name, Consumer<String> log) {
        this.name = name;
        this.log = log;
    }

    public final Ship deliver() {
        var ship = buildShip();
        log.accept(name + ": assembling " + ship.name());
        log.accept(name + ": testing " + ship.name() + ", " + ship.feature());
        log.accept(name + ": " + ship.name() + " fuelled and delivered");
        return ship;
    }

    protected abstract Ship buildShip();
}
```

Each concrete creator is one override:

```java
public final class MarsShipyard extends Shipyard {

    public MarsShipyard(Consumer<String> log) {
        super("Mars shipyard", log);
    }

    @Override
    protected Ship buildShip() {
        return new DustRunner();
    }
}
```

The steps are written to a `Consumer<String>`. The demo passes `System.out::println`; the tests pass a list's `add` and check the steps in order.

## In Kotlin

Kotlin changes little: an `abstract class` with a `protected abstract fun` is the same pattern as in Java. Members are final unless marked `open`, so `deliver()` is already closed to overrides without a `final` keyword. Default arguments let the demo create a shipyard without passing a log:

```kotlin
abstract class Shipyard(private val name: String, private val log: (String) -> Unit) {

    fun deliver(): Ship {
        val ship = buildShip()
        log("$name: assembling ${ship.name}")
        log("$name: testing ${ship.name}, ${ship.feature}")
        log("$name: ${ship.name} fuelled and delivered")
        return ship
    }

    protected abstract fun buildShip(): Ship
}

class MarsShipyard(log: (String) -> Unit = ::println) : Shipyard("Mars shipyard", log) {
    override fun buildShip() = DustRunner()
}
```

The products are properties on an interface:

```kotlin
interface Ship {
    val name: String
    val feature: String
}

class DustRunner : Ship {
    override val name = "Dust Runner"
    override val feature = "sealed against dust storms"
}
```

## In Python

The pattern carries over with `ABC` and `@abstractmethod`, and each shipyard's name is a class attribute:

```python
class Shipyard(ABC):
    name: str

    def __init__(self, log: Callable[[str], None] = print) -> None:
        self.log = log

    def deliver(self) -> Ship:
        ship = self.build_ship()
        self.log(f"{self.name}: assembling {ship.name}")
        self.log(f"{self.name}: testing {ship.name}, {ship.feature}")
        self.log(f"{self.name}: {ship.name} fuelled and delivered")
        return ship

    @abstractmethod
    def build_ship(self) -> Ship: ...


class MarsShipyard(Shipyard):
    name = "Mars shipyard"

    def build_ship(self) -> Ship:
        return DustRunner()
```

`Ship` is a `Protocol`, so `DustRunner` and `IceBreaker` match it by shape without inheriting from it. Python has nothing like `final` on `deliver()`; it relies on convention.

In Python a class is itself a callable that makes instances, so a shipyard could take `ship_type=DustRunner` in its constructor instead of being subclassed. That is often the simpler choice; the subclasses are kept here to show the pattern as it is.

## In the wild

- **Java:** `Collection.iterator()`: each collection returns its own `Iterator` and callers never name the class. `URLStreamHandler.openConnection()` works the same way for each protocol.
- **Spring:** `AbstractFactoryBean.createInstance()`, which subclasses override to create the bean.
- **Python:** `logging.Logger.makeRecord()`, documented as a factory method that subclasses override to create their own `LogRecord`.
