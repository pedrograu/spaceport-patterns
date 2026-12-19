# Strategy

> **Intent:** Define a family of interchangeable algorithms, each in its own class, so the client can choose one, or switch to another, at runtime.

## The problem

Orbital Freight's first navigation software was built around an abstract `Ship` class with a `planRoute()` method. Each ship type overrode it:

- `Courier` picked the fastest route, because its shipments are urgent.
- `Hauler` picked the route that burned the least fuel, because fuel is most of its cost.
- `Probe` needed the fastest route too, so someone copied the code from `Courier`.

```mermaid
classDiagram
    class Ship {
        <<abstract>>
        +planRoute(routes)* Route
    }
    class Courier {
        +planRoute(routes) Route
    }
    class Hauler {
        +planRoute(routes) Route
    }
    class Probe {
        +planRoute(routes) Route
    }

    Ship <|-- Courier
    Ship <|-- Hauler
    Ship <|-- Probe
```

```java
abstract class Ship {
    abstract Route planRoute(List<Route> routes);
}

class Courier extends Ship {
    Route planRoute(List<Route> routes) {
        return routes.stream().min(comparingInt(Route::travelDays)).orElseThrow();
    }
}

class Hauler extends Ship {
    Route planRoute(List<Route> routes) {
        return routes.stream().min(comparingInt(Route::fuelTonnes)).orElseThrow();
    }
}

class Probe extends Ship {
    Route planRoute(List<Route> routes) {
        return routes.stream().min(comparingInt(Route::travelDays)).orElseThrow();
    }
}
```

Three problems showed up within a year:

1. **Duplication.** The "fastest route" logic lived in two classes. When it was fixed in `Courier`, the copy in `Probe` kept the bug.
2. **No change in flight.** During a solar storm a hauler halfway to Mars had to switch to the safest route. Its behaviour was fixed by its class, so the only option was a new class, which can't be swapped in mid-flight.
3. **Every new rule touched every ship.** When the company added a "lowest risk" rule, every subclass had to be opened and edited.

This design breaks two principles:

- [Single responsibility](../../principles.md#single-responsibility): `Ship` has two reasons to change, what a ship is and how it chooses routes. Because route choice is tied to the ship's class, it can't be shared between ships (problem 1) or swapped during a flight (problem 2).
- [Open-closed](../../principles.md#open-closed): adding a rule means editing classes that already work (problem 3).

## The pattern

Take the varying behaviour out of the class hierarchy and give it its own interface:

- **`RouteStrategy`** is the interface: given some candidate routes, choose one.
- **`FastestRoute`**, **`FuelEfficientRoute`** and **`SafestRoute`** are the strategies, one class per way of choosing.
- **`NavigationComputer`** is the *context*. It finds the candidate routes and delegates the choice to whatever strategy it holds. It never knows which one that is.

A courier's navigation computer is built with `FastestRoute`, and a hauler's with `FuelEfficientRoute`. When the storm hits, the hauler calls `switchTo(new SafestRoute())`, with no new class and no restart. A new rule is a new strategy class, and nothing else changes.

## Structure

```mermaid
classDiagram
    class NavigationComputer {
        -StarChart chart
        -RouteStrategy strategy
        +plot(from, to) Route
        +switchTo(strategy)
    }
    class RouteStrategy {
        <<interface>>
        +choose(candidates) Route
    }
    class FastestRoute
    class FuelEfficientRoute
    class SafestRoute
    class StarChart {
        +routesBetween(from, to) List~Route~
    }

    NavigationComputer o-- RouteStrategy : uses
    NavigationComputer --> StarChart : looks up routes
    RouteStrategy <|.. FastestRoute
    RouteStrategy <|.. FuelEfficientRoute
    RouteStrategy <|.. SafestRoute
```

| Role | In this example |
|---|---|
| Strategy | `RouteStrategy` |
| Concrete strategies | `FastestRoute`, `FuelEfficientRoute`, `SafestRoute` |
| Context | `NavigationComputer` |

### What changed

| Before | After |
|---|---|
| Each `Ship` subclass overrides `planRoute()` | Each way of choosing is its own `RouteStrategy` class |
| `Courier` and `Probe` hold copies of the same code | Both use the one `FastestRoute` |
| A ship's route rule is fixed by its class | `switchTo(...)` changes the rule at runtime |
| A new rule means editing every subclass | A new rule is one new class; nothing else changes |
| Ships *are* route choosers (inheritance) | A navigation computer *has* a route strategy (composition) |

## When to use it

- Several ways of doing the same job, and the choice depends on who is asking or on the situation.
- The choice has to change at runtime.
- Subclasses differ only in how they do one thing.
- A growing `if`/`switch` picks between algorithms, and new branches keep being added.

## When not to use it

- There is only one algorithm and no real sign of a second. An interface with one implementation is just indirection.
- Two fixed options decided in one place: a plain `if` is clearer.
- Callers must know the strategies exist to choose one. If that knowledge doesn't belong with them, hide the choice behind a factory, or let the context pick.

## Often confused with

- **State** has the same structure: a context delegating to an interchangeable object. With Strategy the *client* chooses the behaviour. With State the *object changes it itself* as its internal state changes, for example a ship moving from docked to launching.
- **Template Method** also varies part of an algorithm, but through inheritance: a subclass overrides steps. Strategy swaps the whole algorithm through composition, at runtime.
- **Command** wraps a *request* to run later, undo or queue. Strategy wraps *how* to do something the context is doing right now.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new route rule is a new class. Nothing that already works has to be edited.
- [Single responsibility](../../principles.md#single-responsibility): ships no longer decide how routes are chosen. Each rule lives in its own class.

## Example

All three languages run the same demo. The star chart holds three Luna → Mars routes, each one best by a different rule:

| Route | Days | Fuel (t) | Risk |
|---|---|---|---|
| Direct burn | 70 | 900 | MEDIUM |
| Venus flyby | 180 | 250 | HIGH |
| Hohmann transfer | 260 | 400 | LOW |

```
Courier  -> Direct burn (70 days, 900 t of fuel, MEDIUM risk)
Hauler   -> Venus flyby (180 days, 250 t of fuel, HIGH risk)
Solar storm warning: the hauler switches to the safest route.
Hauler   -> Hohmann transfer (260 days, 400 t of fuel, LOW risk)
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :strategy-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :strategy-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/strategy/python && python -m strategy.demo` |

## In Java

The strategy interface is a single method:

```java
@FunctionalInterface
public interface RouteStrategy {

    Route choose(List<Route> candidates);
}
```

Each strategy is one small class. The safest route breaks ties on travel time:

```java
public final class SafestRoute implements RouteStrategy {

    @Override
    public Route choose(List<Route> candidates) {
        return candidates.stream()
                .min(Comparator.comparing(Route::risk).thenComparingInt(Route::travelDays))
                .orElseThrow();
    }
}
```

The context finds the candidates, rejects impossible journeys, and hands the decision to the strategy:

```java
public Route plot(Place from, Place to) {
    var candidates = chart.routesBetween(from, to);
    if (candidates.isEmpty()) {
        throw new IllegalArgumentException("No route from " + from + " to " + to);
    }
    return strategy.choose(candidates);
}
```

Because `RouteStrategy` has a single method, a lambda also works. The tests use one to stand in for a strategy. Named classes are kept for the real rules because they have a name, a home and their own tests.

## In Kotlin

A `fun interface` keeps the named type but lets each strategy be a one-line lambda, so the three strategy classes become three values:

```kotlin
fun interface RouteStrategy {
    fun choose(candidates: List<Route>): Route
}

val fastest = RouteStrategy { routes -> routes.minBy { it.travelDays } }

val fuelEfficient = RouteStrategy { routes -> routes.minBy { it.fuelTonnes } }

val safest = RouteStrategy { routes -> routes.minWith(compareBy({ it.risk }, { it.travelDays })) }
```

A `var` property replaces the `switchTo` method, and `require` replaces the explicit check:

```kotlin
class NavigationComputer(private val chart: StarChart, var strategy: RouteStrategy) {

    fun plot(from: Place, to: Place): Route {
        val candidates = chart.routesBetween(from, to)
        require(candidates.isNotEmpty()) { "No route from $from to $to" }
        return strategy.choose(candidates)
    }
}
```

Switching is a plain assignment: `hauler.strategy = safest`.

## In Python

Functions are first-class objects, so a strategy is just a function, and the interface is a type alias:

```python
RouteStrategy = Callable[[list[Route]], Route]


def fastest(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: r.travel_days)


def fuel_efficient(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: r.fuel_tonnes)


def safest(routes: list[Route]) -> Route:
    return min(routes, key=lambda r: (r.risk, r.travel_days))
```

The navigation computer calls the strategy like any function:

```python
class NavigationComputer:
    def __init__(self, chart: StarChart, strategy: RouteStrategy) -> None:
        self.chart = chart
        self.strategy = strategy

    def plot(self, origin: Place, destination: Place) -> Route:
        candidates = self.chart.routes_between(origin, destination)
        if not candidates:
            raise ValueError(f"No route from {origin.name} to {destination.name}")
        return self.strategy(candidates)
```

`from` is a reserved word in Python, so routes use `origin` and `destination`. `Risk` is an `IntEnum` so that `min` can compare it. When a strategy needs configuration, such as a maximum acceptable risk, use a class with a `__call__` method instead of a bare function.

## In the wild

- **Java:** `Comparator`, passed to `List.sort` and `Collections.sort`; `RejectedExecutionHandler` in `ThreadPoolExecutor`.
- **Spring:** `PasswordEncoder` in Spring Security, which `DelegatingPasswordEncoder` can switch between.
- **Kotlin:** `sortedWith(comparator)` and `sortedBy { … }`.
- **Python:** the `key` argument of `sorted`, `min` and `max`.
