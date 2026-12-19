# Visitor

> **Intent:** Move operations out of a set of classes into separate visitor objects, so new operations can be added without changing those classes.

## The problem

When the hauler Ore Mule docks at Tycho, several departments go through its manifest. Customs checks each shipment, and insurance prices the cover. The shipments are not all alike: bulk cargo is just weight, hazardous cargo has a hazard class and may carry a permit, and perishable cargo needs a temperature log. The first design gave every kind of cargo one method per department:

```mermaid
classDiagram
    class Cargo {
        <<abstract>>
        +name() String
        +weightTonnes() int
        +customsCheck()* String
        +insuranceQuote()* int
    }
    class BulkCargo
    class HazardousCargo {
        +hazardClass() int
        +permitOnBoard() boolean
    }
    class PerishableCargo {
        +temperatureLogged() boolean
    }

    Cargo <|-- BulkCargo
    Cargo <|-- HazardousCargo
    Cargo <|-- PerishableCargo
```

```java
class HazardousCargo extends Cargo {

    String customsCheck() {
        return permitOnBoard ? "cleared" : "held (no hazard permit)";
    }

    int insuranceQuote() {
        return weightTonnes * 10 * hazardClass;
    }
}

class PerishableCargo extends Cargo {

    String customsCheck() {
        return temperatureLogged ? "cleared" : "held (no temperature log)";
    }

    int insuranceQuote() {
        return weightTonnes * 5 + 500;
    }
}
```

Three problems followed:

1. **Every new operation edits every cargo class.** When the safety office asked for a loading-order check, `BulkCargo`, `HazardousCargo` and `PerishableCargo` all had to be opened, changed and retested.
2. **Cargo classes mix their data with other departments' rules.** A shipment's class holds customs rules, insurance rates and soon safety rules, so it changes whenever any department does.
3. **An operation is spread across classes.** To read or audit the whole customs policy, you have to open three files and find one method in each.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): adding an operation means editing cargo classes that already work (problem 1).
- [Single responsibility](../../principles.md#single-responsibility): each cargo class answers to every department (problem 2), and no single place owns a department's rules (problem 3).

## The pattern

Take each operation out of the cargo classes and put it in its own object, with one method per kind of cargo:

- **`CargoVisitor`** is the visitor interface: one `visit` method per kind of cargo, each returning a result.
- **`CustomsInspection`** and **`InsuranceQuote`** are the concrete visitors. Each holds one department's rules for every kind of cargo, in one class.
- **`Cargo`** has a single extra method, `accept(visitor)`. **`BulkCargo`**, **`HazardousCargo`** and **`PerishableCargo`** each implement it the same way: `return visitor.visit(this)`.

Inside `HazardousCargo`, `this` has the type `HazardousCargo`, so the compiler picks the hazardous `visit` method. The call is dispatched twice, once on the cargo and once on the visitor, which is why the trick is called *double dispatch*. The caller holds only a `Cargo` and still reaches the right rule.

A new operation, such as the safety check, is one new visitor class, and the cargo classes stay as they are. The cost is the other direction: a new kind of cargo, say livestock, adds a `visit` method to `CargoVisitor`, and every visitor must be edited to handle it. Visitor fits when operations change more often than the kinds of element.

## Structure

```mermaid
classDiagram
    class Cargo {
        <<interface>>
        +name() String
        +weightTonnes() int
        +accept(visitor) R
    }
    class BulkCargo
    class HazardousCargo {
        +hazardClass() int
        +permitOnBoard() boolean
    }
    class PerishableCargo {
        +temperatureLogged() boolean
    }
    class CargoVisitor~R~ {
        <<interface>>
        +visit(BulkCargo) R
        +visit(HazardousCargo) R
        +visit(PerishableCargo) R
    }
    class CustomsInspection
    class InsuranceQuote {
        +total(manifest) int
    }

    Cargo <|.. BulkCargo
    Cargo <|.. HazardousCargo
    Cargo <|.. PerishableCargo
    CargoVisitor <|.. CustomsInspection
    CargoVisitor <|.. InsuranceQuote
    Cargo ..> CargoVisitor : accepts
```

| Role | In this example |
|---|---|
| Visitor | `CargoVisitor` |
| Concrete visitors | `CustomsInspection`, `InsuranceQuote` |
| Element | `Cargo` |
| Concrete elements | `BulkCargo`, `HazardousCargo`, `PerishableCargo` |
| Object structure | The manifest, a `List<Cargo>` |

### What changed

| Before | After |
|---|---|
| Each cargo class has `customsCheck()` and `insuranceQuote()` | Each cargo class has only its data and `accept(visitor)` |
| A new operation edits every cargo class | A new operation is one new visitor class |
| Customs rules are spread over three classes | All customs rules live in `CustomsInspection` |
| A new cargo kind is one new class | A new cargo kind edits `CargoVisitor` and every visitor |

## When to use it

- A stable set of element types, and a growing list of operations over them.
- The operations belong to other concerns (reports, checks, pricing, export) and would clutter the element classes.
- Each operation needs different code per element type, and you want each operation's code in one place.
- You want the compiler to tell you when an operation forgets a type.

## When not to use it

- New element types appear often. Each one edits every visitor, which is the exact pain Visitor removes for operations.
- The operation is the same for every type, or needs only what the shared interface offers. A plain method or a loop is enough.
- Your language has sealed types and exhaustive pattern matching, such as Java 21 or Kotlin. A `switch` or `when` over a sealed hierarchy gives the same separation and the same compiler check, without `accept` methods.
- Visitors need private state of the elements. Opening it up to every visitor weakens encapsulation.

## Often confused with

- **Iterator** walks the elements of a collection one by one. Visitor acts on each element according to its type. They are often used together: an iterator or a loop walks the manifest, and a visitor decides what to do with each shipment.
- **Strategy** swaps one algorithm for another behind a single method, and the strategy doesn't care what kind of object it works on. A visitor is one operation with a separate method for each kind of element.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new operation over the cargo is a new visitor; the cargo classes are not edited.
- [Single responsibility](../../principles.md#single-responsibility): cargo classes hold only their data, and each department's rules live in one visitor.

## Example

All three languages run the same demo. The Ore Mule's manifest holds three shipments:

| Shipment | Kind | Weight | Details |
|---|---|---|---|
| Iron ore | Bulk | 400 t | |
| Rocket fuel | Hazardous | 50 t | Hazard class 3, permit on board |
| Fresh produce | Perishable | 20 t | No temperature log |

Customs holds the shipment without a temperature log. Insurance charges 2 cr per tonne of bulk cargo, 10 cr per tonne per hazard class, and 5 cr per tonne plus 500 cr of spoilage cover for perishables:

```
Customs inspection of the Ore Mule:
  Iron ore: cleared
  Rocket fuel: cleared
  Fresh produce: held (no temperature log)
Insurance quote: 2900 cr
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :visitor-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :visitor-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/visitor/python && python -m visitor.demo` |

## In Java

The visitor is generic in its result, so customs can return a verdict and insurance a number. Java overloading gives every method the same name:

```java
public interface CargoVisitor<R> {

    R visit(BulkCargo cargo);

    R visit(HazardousCargo cargo);

    R visit(PerishableCargo cargo);
}
```

Every cargo record implements `accept` with the same line. It can't be inherited: it works only because `this` has the record's own type, which picks the matching overload:

```java
@Override
public <R> R accept(CargoVisitor<R> visitor) {
    return visitor.visit(this);
}
```

All of customs' rules are in one class:

```java
public final class CustomsInspection implements CargoVisitor<String> {

    @Override
    public String visit(BulkCargo cargo) {
        return "cleared";
    }

    @Override
    public String visit(HazardousCargo cargo) {
        return cargo.permitOnBoard() ? "cleared" : "held (no hazard permit)";
    }

    @Override
    public String visit(PerishableCargo cargo) {
        return cargo.temperatureLogged() ? "cleared" : "held (no temperature log)";
    }
}
```

A visitor can also hold the walk over the manifest. The insurance quote sends itself to every shipment and adds up the answers:

```java
public int total(List<Cargo> manifest) {
    return manifest.stream().mapToInt(cargo -> cargo.accept(this)).sum();
}
```

Since Java 21 there is a lighter option: make `Cargo` a `sealed interface ... permits BulkCargo, HazardousCargo, PerishableCargo` and write each operation as a `switch (cargo) { case HazardousCargo h -> ... }`. The compiler checks that every kind is covered, and no `accept` method is needed. This page keeps the classic form because it works for any hierarchy, sealed or not.

## In Kotlin

Kotlin usually replaces the pattern. `Cargo` is a `sealed interface`, so the compiler knows every kind of cargo, and each operation is a plain function with an exhaustive `when`:

```kotlin
sealed interface Cargo {
    val name: String
    val weightTonnes: Int
}
```

```kotlin
fun customsInspection(cargo: Cargo): String = when (cargo) {
    is BulkCargo -> "cleared"
    is HazardousCargo -> if (cargo.permitOnBoard) "cleared" else "held (no hazard permit)"
    is PerishableCargo -> if (cargo.temperatureLogged) "cleared" else "held (no temperature log)"
}
```

```kotlin
fun insuranceQuote(cargo: Cargo): Int = when (cargo) {
    is BulkCargo -> cargo.weightTonnes * 2
    is HazardousCargo -> cargo.weightTonnes * 10 * cargo.hazardClass
    is PerishableCargo -> cargo.weightTonnes * 5 + 500
}

fun totalInsurance(manifest: List<Cargo>): Int = manifest.sumOf(::insuranceQuote)
```

Smart casts let each branch use the fields of its own kind, such as `cargo.hazardClass`. The goals of Visitor are kept: a new operation is a new function, the cargo classes stay untouched, and each department's rules are in one place. The trade-off is kept too: a new cargo kind makes every `when` without an `else` fail to compile until it is handled, which is the same list of edits a new `visit` method would force. Write the classic `accept` and visitor interface only when the hierarchy can't be sealed, for example when other modules add their own kinds.

## In Python

The standard library does the type dispatch: `functools.singledispatch` turns a function into one that picks an implementation by the class of its first argument. Each operation is one generic function, with one registered implementation per kind of cargo, so the cargo dataclasses need no `accept` method:

```python
@singledispatch
def customs_inspection(cargo: object) -> str:
    raise TypeError(f"Customs inspection has no rule for {type(cargo).__name__}")


@customs_inspection.register
def _(cargo: BulkCargo) -> str:
    return "cleared"


@customs_inspection.register
def _(cargo: HazardousCargo) -> str:
    return "cleared" if cargo.permit_on_board else "held (no hazard permit)"


@customs_inspection.register
def _(cargo: PerishableCargo) -> str:
    return "cleared" if cargo.temperature_logged else "held (no temperature log)"
```

`register` reads the type from each function's annotation. The base function is the fallback for any unregistered class, so it raises a clear `TypeError` instead of returning a wrong answer. Python has no compiler to list a missing case; that error and the contract test take its place.

A `match` statement on the dataclasses would also work, but it puts every case in one function body and silently does nothing for a kind it doesn't name unless you add a `case _`. With `singledispatch` each case is a separate function, and another module can register a rule for a new cargo kind without editing this file.

## In the wild

- **Java:** the annotation-processing model in `javax.lang.model`: `Element.accept(ElementVisitor, P)` and `TypeMirror.accept(TypeVisitor, P)`, with base classes such as `SimpleElementVisitor14`.
- **JavaParser:** every syntax node has `accept(GenericVisitor, A)` and `accept(VoidVisitor, A)`.
- **Python:** `ast.NodeVisitor` and `ast.NodeTransformer`, which call `visit_<ClassName>` for each node of a syntax tree.
