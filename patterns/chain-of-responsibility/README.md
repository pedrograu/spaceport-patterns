# Chain of Responsibility

> **Intent:** Pass a request along a chain of handlers until one of them deals with it, so the sender doesn't need to know which one will.

## The problem

Every ship raises alerts, from a flickering cabin light to a hull breach. Who deals with an alert depends on how bad it is: the onboard computer fixes minor ones, the crew handles moderate ones, mission control at Tycho takes serious ones, and the director decides emergencies. The first version sent every alert through one `AlertRouter`, which knew all four and picked one:

```mermaid
classDiagram
    class AlertRouter {
        -OnboardComputer computer
        -Crew crew
        -MissionControl missionControl
        -Director director
        +route(alert) String
    }
    class OnboardComputer {
        +fix(alert) String
    }
    class Crew {
        +deal(alert) String
    }
    class MissionControl {
        +respond(alert) String
    }
    class Director {
        +decide(alert) String
    }

    AlertRouter --> OnboardComputer
    AlertRouter --> Crew
    AlertRouter --> MissionControl
    AlertRouter --> Director
```

```java
class AlertRouter {
    private final OnboardComputer computer = new OnboardComputer();
    private final Crew crew = new Crew();
    private final MissionControl missionControl = new MissionControl();
    private final Director director = new Director();

    String route(Alert alert) {
        if (alert.severity() == MINOR) {
            return computer.fix(alert);
        } else if (alert.severity() == MODERATE && !alert.ship().startsWith("Probe")) {
            return crew.deal(alert);
        } else if (alert.severity() == MODERATE || alert.severity() == SERIOUS) {
            return missionControl.respond(alert);
        } else {
            return director.decide(alert);
        }
    }
}
```

The router grew harder to change:

1. **Every change in authority edits the router.** When a safety officer was added between the crew and mission control, every branch had to be reread and the router retested.
2. **The router knows everything.** It holds every handler and the whole escalation order, so it changes whenever any of them does.
3. **One order for every ship.** Probes have no crew, so a special case was squeezed into the `if`. Each new kind of ship adds another.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): a new handler, or a different order for one kind of ship, means editing a router that already works (problems 1 and 3).
- [Single responsibility](../../principles.md#single-responsibility): the router owns who exists, what each may handle and in which order they are asked, three reasons to change in one class (problem 2).

## The pattern

Give each handler its own decision, and link the handlers into a line:

- **`AlertHandler`** is the handler: it can `handle` an alert and holds a link to the next handler.
- **`OnboardComputer`**, **`Crew`**, **`MissionControl`** and **`Director`** are the concrete handlers. Each one handles an alert within its authority and otherwise passes it on.
- The **client** builds the chain and hands every alert to its first handler. It never knows who will take it.

Each handler returns a `Resolution` that says who took the alert. If the alert falls off the end of the chain, the resolution says it was unhandled, so nothing is dropped silently. A probe's chain is built without the crew, and its moderate alerts go straight to mission control. No handler changes.

## Structure

```mermaid
classDiagram
    class AlertHandler {
        <<abstract>>
        -AlertHandler next
        +then(next) AlertHandler
        +handle(alert)* Resolution
        #passOn(alert) Resolution
    }
    class OnboardComputer
    class Crew
    class MissionControl
    class Director
    class Alert {
        +String ship
        +String description
        +Severity severity
    }
    class Resolution {
        +Alert alert
        +Optional~String~ handledBy
        +handled() boolean
    }

    AlertHandler --> AlertHandler : next
    AlertHandler <|-- OnboardComputer
    AlertHandler <|-- Crew
    AlertHandler <|-- MissionControl
    AlertHandler <|-- Director
    AlertHandler ..> Alert : handles
    AlertHandler ..> Resolution : returns
```

| Role | In this example |
|---|---|
| Handler | `AlertHandler` |
| Concrete handlers | `OnboardComputer`, `Crew`, `MissionControl`, `Director` |
| Client | The code that builds the chain, here `ChainOfResponsibilityDemo` |

### What changed

| Before | After |
|---|---|
| One router decides who handles every alert | Each handler decides only whether the alert is within its authority |
| The router holds every handler | Each handler knows only the next one |
| The escalation order is fixed in an `if`/`else` | The client sets the order by linking handlers |
| Probes need a special case in the router | A probe's chain simply leaves out the crew |
| A new handler means editing the router | A new handler is one class, linked in where it belongs |

## When to use it

- Several objects could handle a request, and which one should is decided at runtime.
- The sender shouldn't know, or care, who handles the request.
- The set of handlers, or their order, differs by configuration.
- A request should go through a series of checks, each of which may stop it.

## When not to use it

- There is one handler, or the choice never changes: call it directly.
- Every request must be handled. A chain can end without a taker, so the result has to say so, and the caller has to check.
- A long chain is hard to debug: following a request means stepping through every link. If the rule is a plain lookup, such as severity to handler, a map is simpler.

## Often confused with

- **Decorator** also links objects that wrap the next one, but *every* decorator adds its behaviour and passes the call on. In a chain, *one* handler takes the request and the rest never see it.
- **Command** wraps a request as an object to queue, log or undo. A chain decides *who* handles a request; the two combine when commands travel along a chain.
- **Observer** gives the same notification to *every* listener. A chain stops at the *first* handler that can deal with it.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new handler or a different order is a new class or a new chain. No handler is edited.
- [Single responsibility](../../principles.md#single-responsibility): each handler knows only its own authority. The client owns the order.

## Example

All three languages run the same demo. The courier *Swift* raises four alerts, one of each severity, through a chain of all four handlers. Then a probe, whose chain has no crew, raises a moderate alert:

```
MINOR     Swift: cabin lights flickering -> Onboard computer
MODERATE  Swift: cargo bay door stuck -> Crew
SERIOUS   Swift: main engine overheating -> Mission control
EMERGENCY Swift: hull breach in the cargo bay -> Director
Probes carry no crew, so their chain skips it.
MODERATE  Probe: comms dish misaligned -> Mission control
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :chain-of-responsibility-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :chain-of-responsibility-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/chain-of-responsibility/python && python -m chain_of_responsibility.demo` |

## In Java

The abstract handler holds the link. `passOn` reports an unhandled alert when there is no next handler:

```java
public abstract class AlertHandler {

    private AlertHandler next;

    public AlertHandler then(AlertHandler next) {
        this.next = next;
        return next;
    }

    public abstract Resolution handle(Alert alert);

    protected Resolution passOn(Alert alert) {
        if (next == null) {
            return Resolution.unhandled(alert);
        }
        return next.handle(alert);
    }
}
```

Each concrete handler handles what is within its authority and passes on the rest:

```java
public final class Crew extends AlertHandler {

    @Override
    public Resolution handle(Alert alert) {
        if (alert.severity().isAtMost(Severity.MODERATE)) {
            return Resolution.by("Crew", alert);
        }
        return passOn(alert);
    }
}
```

The client links the handlers. `then` returns the handler it was given, so the links read in order:

```java
AlertHandler courier = new OnboardComputer();
courier.then(new Crew()).then(new MissionControl()).then(new Director());
```

## In Kotlin

The links move out of the handlers. A handler is a `fun interface` that returns a `Resolution`, or `null` to pass, and the four handlers are values built by one function:

```kotlin
fun interface AlertHandler {
    fun handle(alert: Alert): Resolution?
}

private fun handlesUpTo(limit: Severity, name: String) = AlertHandler { alert ->
    if (alert.severity <= limit) Resolution(alert, handledBy = name) else null
}

val onboardComputer = handlesUpTo(MINOR, "Onboard computer")

val crew = handlesUpTo(MODERATE, "Crew")

val missionControl = handlesUpTo(SERIOUS, "Mission control")

val director = handlesUpTo(EMERGENCY, "Director")
```

An `AlertChain` asks each handler in turn, and `?:` turns "nobody took it" into an unhandled resolution:

```kotlin
class AlertChain(private vararg val handlers: AlertHandler) {

    fun handle(alert: Alert): Resolution =
        handlers.firstNotNullOfOrNull { it.handle(alert) } ?: Resolution(alert, handledBy = null)
}
```

The client builds a chain by listing handlers: `AlertChain(onboardComputer, missionControl, director)` for a probe.

## In Python

As in Kotlin, a handler is any callable that returns a `Resolution` or `None`, and the chain is a sequence:

```python
AlertHandler = Callable[[Alert], Resolution | None]


def handles_up_to(limit: Severity, name: str) -> AlertHandler:
    def handle(alert: Alert) -> Resolution | None:
        return Resolution(alert, handled_by=name) if alert.severity <= limit else None

    return handle
```

```python
class AlertChain:
    def __init__(self, *handlers: AlertHandler) -> None:
        self._handlers = handlers

    def handle(self, alert: Alert) -> Resolution:
        for handler in self._handlers:
            resolution = handler(alert)
            if resolution is not None:
                return resolution
        return Resolution(alert, handled_by=None)
```

`Severity` is an `IntEnum`, so `<=` compares authority directly. A handler that needs more state, such as a list of alerts it ignores, can be a class with `__call__`.

## In the wild

- **Java:** `jakarta.servlet.Filter`, where each filter calls `chain.doFilter` to pass the request on or stops it.
- **Spring:** the `SecurityFilterChain` in Spring Security; `HandlerInterceptor` in Spring MVC, whose `preHandle` can stop a request.
- **Python:** `sys.meta_path`, whose finders are asked in turn until one returns a module spec; `urllib.request.OpenerDirector`, which tries each handler's `<protocol>_open()` until one returns a response.
