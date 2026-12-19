# Decorator

> **Intent:** Add responsibilities to an object by wrapping it in objects with the same interface, so features can be combined freely at runtime.

## The problem

The booking desk at Tycho Spaceport prices every shipment by weight. Customers soon asked for extras: insurance, cryo-storage for samples that must stay frozen, priority handling for urgent loads. Each extra became a flag on `Shipment`, and `price()` grew an `if` for each one.

```mermaid
classDiagram
    class Shipment {
        -int weightTonnes
        -boolean insured
        -boolean cryo
        -boolean priority
        +price() int
        +description() String
    }
```

```java
class Shipment {
    private final int weightTonnes;
    private boolean insured;
    private boolean cryo;
    private boolean priority;

    int price() {
        int price = weightTonnes * 100;
        if (cryo) {
            price += 300;
        }
        if (insured) {
            price += price / 10;
        }
        if (priority) {
            price += price / 2;
        }
        return price;
    }
}
```

Three problems kept coming back:

1. **Every add-on edits `price()`.** Adding a new extra means reopening a method that already works, and retesting every other extra.
2. **`Shipment` knows every pricing rule.** The weight rate, the cryo fee, the insurance rate and the priority surcharge all live in one class.
3. **Add-ons can't come from outside.** Code that receives a booked shipment can't add an extra to it; it has to ask for another flag inside `Shipment`.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): a new add-on means editing `Shipment` (problems 1 and 3).
- [Single responsibility](../../principles.md#single-responsibility): `Shipment` changes whenever any add-on's pricing changes (problem 2).

## The pattern

Give the shipment and every add-on the same small interface, and let each add-on hold the thing it adds to:

- **`Cargo`** is the interface: anything with a `price()` and a `description()`.
- **`BasicShipment`** is the plain cargo, priced by weight.
- **`CryoStorage`**, **`Insurance`** and **`PriorityHandling`** are add-ons. Each one wraps a `Cargo`, asks it for its price and description, and adds its own part.

Because an add-on is itself a `Cargo`, it can wrap another add-on. A shipment with cryo-storage, insurance and priority is three wrappers around one basic shipment. A new extra is a new class, and any code holding a `Cargo` can wrap it without touching `BasicShipment`.

## Structure

```mermaid
classDiagram
    class Cargo {
        <<interface>>
        +price() int
        +description() String
    }
    class BasicShipment {
        -int weightTonnes
    }
    class AddOn {
        <<abstract>>
        #Cargo cargo
        +description() String
    }
    class CryoStorage
    class Insurance
    class PriorityHandling

    Cargo <|.. BasicShipment
    Cargo <|.. AddOn
    AddOn o-- Cargo : wraps
    AddOn <|-- CryoStorage
    AddOn <|-- Insurance
    AddOn <|-- PriorityHandling
```

| Role | In this example |
|---|---|
| Component | `Cargo` |
| Concrete component | `BasicShipment` |
| Decorator | `AddOn` |
| Concrete decorators | `CryoStorage`, `Insurance`, `PriorityHandling` |

### What changed

| Before | After |
|---|---|
| One `Shipment` with a flag per add-on | A `BasicShipment` wrapped by one object per add-on |
| `price()` holds an `if` for every add-on | Each add-on prices only its own part |
| A new add-on means editing `Shipment` | A new add-on is one new class |
| Add-ons are fixed when the class is written | Add-ons are combined at runtime, in any order |

## When to use it

- Optional features that can be combined in many ways, where a subclass per combination would explode.
- You want to add behaviour to an object you didn't create, or can't change.
- A class is collecting flags and `if`s for extras that each work the same way: do something, then call the core.

## When not to use it

- The extras never combine, or there are only one or two: a flag or a subclass is simpler.
- Callers need to know which wrappers are present, or to remove one from the middle. A list of add-ons on the shipment is easier to inspect than a chain of wrappers.
- Long chains are hard to debug: a stack trace passes through every wrapper, and identity checks see the outermost one only.

## Often confused with

- **Proxy** also wraps an object behind the same interface, but to control access to it (load it lazily, check permissions, call it remotely), not to add features. A proxy is usually one fixed wrapper; decorators are stacked by the client.
- **Adapter** wraps an object to give it a *different* interface. A decorator keeps the interface the same.
- **Composite** also builds a tree of objects with one interface, but a composite holds many children and combines them. A decorator holds exactly one.
- **Strategy** swaps *how* an object does its job from the inside. Decorator leaves the object alone and adds work around it from the outside.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new add-on is a new class; `BasicShipment` and the other add-ons stay untouched.
- [Single responsibility](../../principles.md#single-responsibility): each add-on owns exactly one pricing rule.

## Example

All three languages run the same demo. A 12 t shipment is priced at 100 cr per tonne, then add-ons are stacked on it. Each add-on prices what it wraps, so order matters: insurance added before cryo-storage doesn't cover the cryo fee.

```
Basic shipment (12 t): 1200 cr
Basic shipment (12 t), insurance: 1320 cr
Basic shipment (12 t), cryo-storage, insurance, priority: 2475 cr
Basic shipment (12 t), insurance, cryo-storage: 1620 cr
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :decorator-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :decorator-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/decorator/python && python -m decorator.demo` |

## In Java

The interface is the contract that the shipment and every add-on share:

```java
public interface Cargo {

    int price();

    String description();
}
```

An abstract base class holds the wrapped cargo and builds the description, so each add-on only has to price itself:

```java
public abstract class AddOn implements Cargo {

    protected final Cargo cargo;
    private final String name;

    protected AddOn(Cargo cargo, String name) {
        this.cargo = cargo;
        this.name = name;
    }

    @Override
    public String description() {
        return cargo.description() + ", " + name;
    }
}
```

```java
public final class Insurance extends AddOn {

    public Insurance(Cargo cargo) {
        super(cargo, "insurance");
    }

    @Override
    public int price() {
        return cargo.price() + cargo.price() / 10;
    }
}
```

Add-ons are stacked by nesting constructors, innermost first:

```java
Cargo fullService = new PriorityHandling(new Insurance(new CryoStorage(basic)));
```

## In Kotlin

Kotlin has delegation built in. `Cargo by cargo` makes the compiler forward every `Cargo` member to the wrapped object, so an add-on overrides only what it changes. With two members that saves little; with a wide interface it removes all the forwarding code a Java decorator has to write by hand.

```kotlin
abstract class AddOn(protected val cargo: Cargo, private val name: String) : Cargo by cargo {
    override fun description() = "${cargo.description()}, $name"
}

class CryoStorage(cargo: Cargo) : AddOn(cargo, "cryo-storage") {
    override fun price() = cargo.price() + 300
}

class Insurance(cargo: Cargo) : AddOn(cargo, "insurance") {
    override fun price() = cargo.price() + cargo.price() / 10
}

class PriorityHandling(cargo: Cargo) : AddOn(cargo, "priority") {
    override fun price() = cargo.price() + cargo.price() / 2
}
```

## In Python

Python checks types by shape, so `Cargo` is a `Protocol`: anything with `price()` and `description()` qualifies, without inheriting from it. The add-ons still share an abstract base class for the description:

```python
class Cargo(Protocol):
    def price(self) -> int: ...

    def description(self) -> str: ...
```

```python
class AddOn(ABC):
    name: str

    def __init__(self, cargo: Cargo) -> None:
        self.cargo = cargo

    def description(self) -> str:
        return f"{self.cargo.description()}, {self.name}"

    @abstractmethod
    def price(self) -> int: ...


class CryoStorage(AddOn):
    name = "cryo-storage"

    def price(self) -> int:
        return self.cargo.price() + 300
```

Python's `@decorator` syntax is a related but different idea: it wraps a *function* once, when it is defined. This pattern wraps *objects*, at runtime, and lets the caller choose and order the wrappers.

## In the wild

- **Java:** `java.io` streams, such as `new BufferedInputStream(new FileInputStream(file))`; `HttpServletRequestWrapper` in Jakarta Servlet, which filters extend to change one part of a request.
- **Kotlin:** class delegation with `by`, which generates the forwarding a decorator needs.
- **Python:** `io.BufferedReader` wrapping a raw file; function decorators such as `functools.lru_cache` apply the same idea to functions.
