# Living with patterns

You have met the patterns one by one. This page is about using them well: spotting when one fits, when none does, and what goes wrong when patterns become the goal.

## A pattern is a solution to a problem in a context

All three parts matter. At Tycho, "planners need to switch route rules mid-flight" is the problem, and Strategy is the solution, but only in a context where there really are several route rules. Take away the solar storm and the second rule, and the same classes are just extra files. A pattern without its problem is decoration; a pattern outside its context is a cost.

## Start from the problem, not the pattern

Don't ask "where can I use Visitor?". Look at what hurts in the code, then check whether a pattern was made for that pain.

| If you see this… | Consider |
|---|---|
| A growing `switch` that picks an algorithm, and new branches keep arriving | [Strategy](patterns/strategy/README.md) |
| Every new control-room display means editing the telemetry feed | [Observer](patterns/observer/README.md) |
| A subclass for every combination of shipment add-ons | [Decorator](patterns/decorator/README.md) |
| Mars modules fitted to a Europa hauler by mistake | [Abstract Factory](patterns/abstract-factory/README.md) |
| Mission control needs undo, a queue or a log of what was sent | [Command](patterns/command/README.md) |
| An old probe speaks a protocol nothing else understands | [Adapter](patterns/adapter/README.md) |
| Every caller repeats the same ten calls to launch a ship | [Facade](patterns/facade/README.md) |
| Copies of one checklist drift apart in the steps they share | [Template Method](patterns/template-method/README.md) |
| `if (it is a squadron) … else …` wherever the fleet is walked | [Composite](patterns/composite/README.md) |
| The same `switch` on ship status in every method | [State](patterns/state/README.md) |
| Callers wait on a slow, distant probe for data they just asked for | [Proxy](patterns/proxy/README.md) |
| A constructor with twelve parameters, half of them `null` | [Builder](patterns/builder/README.md) |
| One method decides who handles every alert, and grows with each new handler | [Chain of Responsibility](patterns/chain-of-responsibility/README.md) |
| A subclass for every combination of two things, such as each beacon × each transmitter | [Bridge](patterns/bridge/README.md) |
| Memory runs out holding thousands of objects that repeat the same data | [Flyweight](patterns/flyweight/README.md) |
| Rules that operators want to write, such as telemetry alerts, hard-coded as `if`s that need a release to change | [Interpreter](patterns/interpreter/README.md) |
| Ships, docking pads and tugs all call each other to sort out who docks where | [Mediator](patterns/mediator/README.md) |
| "Restore the last good settings" means exposing every private field | [Memento](patterns/memento/README.md) |
| Each new department check on cargo (customs, insurance) adds a method to every cargo class | [Visitor](patterns/visitor/README.md) |

A row is a hint, not a verdict. Each pattern page lists the cases where its answer is wrong.

## The catalogue

| Kind | Pattern | Intent |
|---|---|---|
| Creational | [Factory Method](patterns/factory-method/README.md) | Let subclasses decide which concrete class to create, so the code that uses the product never names it. |
| Creational | [Abstract Factory](patterns/abstract-factory/README.md) | Provide one interface for creating a family of related objects, so a client can switch whole families without naming concrete classes. |
| Creational | [Builder](patterns/builder/README.md) | Build a complex object step by step through a separate builder, so the construction reads clearly and the object is only created once it is valid. |
| Creational | [Prototype](patterns/prototype/README.md) | Create new objects by copying a ready-made example, so clients get fully configured objects without knowing their classes or setup steps. |
| Creational | [Singleton](patterns/singleton/README.md) | Make sure a class has exactly one instance, and give every part of the system the same way to reach it. |
| Structural | [Adapter](patterns/adapter/README.md) | Convert the interface of an existing class into the one your code expects, so classes that could not work together can, without changing either. |
| Structural | [Bridge](patterns/bridge/README.md) | Split a class that varies in two independent ways into two hierarchies joined by composition, so each side can grow without multiplying classes. |
| Structural | [Composite](patterns/composite/README.md) | Compose objects into trees and let clients treat a single object and a group of objects the same way. |
| Structural | [Decorator](patterns/decorator/README.md) | Add responsibilities to an object by wrapping it in objects with the same interface, so features can be combined freely at runtime. |
| Structural | [Facade](patterns/facade/README.md) | Give a complex set of subsystems one simple entry point, so callers can do the common job without knowing how the parts fit together. |
| Structural | [Flyweight](patterns/flyweight/README.md) | Share the common part of many similar objects instead of storing it in each one, so huge numbers of them fit in memory. |
| Structural | [Proxy](patterns/proxy/README.md) | Put a stand-in in front of an object to control access to it, with the same interface, so callers can't tell the difference. |
| Behavioural | [Chain of Responsibility](patterns/chain-of-responsibility/README.md) | Pass a request along a chain of handlers until one of them deals with it, so the sender doesn't need to know which one will. |
| Behavioural | [Command](patterns/command/README.md) | Turn a request into an object, so it can be queued, logged or undone, and the code that triggers it never knows who carries it out. |
| Behavioural | [Interpreter](patterns/interpreter/README.md) | Represent the rules of a small language as classes, one per grammar rule, so sentences in that language can be built as trees and evaluated. |
| Behavioural | [Iterator](patterns/iterator/README.md) | Give a way to visit every element of a collection one by one, without exposing how the collection stores them. |
| Behavioural | [Mediator](patterns/mediator/README.md) | Make a group of objects talk through one coordinator instead of to each other, so their interactions live in one place. |
| Behavioural | [Memento](patterns/memento/README.md) | Capture an object's state in a snapshot that only that object can read, so it can be restored later without exposing its internals. |
| Behavioural | [Observer](patterns/observer/README.md) | Let an object announce changes to any number of listeners without knowing who they are, so listeners can be added or removed at runtime. |
| Behavioural | [State](patterns/state/README.md) | Let an object change its behaviour when its internal state changes, by moving each state's behaviour into its own class. |
| Behavioural | [Strategy](patterns/strategy/README.md) | Define a family of interchangeable algorithms, each in its own class, so the client can choose one, or switch to another, at runtime. |
| Behavioural | [Template Method](patterns/template-method/README.md) | Fix the steps of an algorithm in one method, and let subclasses fill in or adjust some steps without changing the order. |
| Behavioural | [Visitor](patterns/visitor/README.md) | Move operations out of a set of classes into separate visitor objects, so new operations can be added without changing those classes. |

Patterns also combine. [Model-View-Controller](patterns/mvc/README.md) is a compound pattern: the model notifies its views (Observer), each view hands user input to a swappable controller (Strategy), and the view itself is a tree of panels and widgets (Composite).

## When patterns hurt

Every pattern adds classes and a hop between them. That price is worth paying only when it buys something.

- **Pattern fever.** A `RouteStrategy` interface with one implementation, `FastestRoute`, and no second rule in sight. Readers jump through an interface to find the only code there is. See [Strategy: when not to use it](patterns/strategy/README.md#when-not-to-use-it).
- **Indirection with no second case.** A proxy in front of a cheap local object, an observer list with one listener, a facade with one caller. Each is a direct call wearing a costume. See [Proxy](patterns/proxy/README.md#when-not-to-use-it), [Observer](patterns/observer/README.md#when-not-to-use-it) and [Facade](patterns/facade/README.md#when-not-to-use-it).
- **A Singleton as a global variable.** The mission clock must be one of a kind; the shipment list does not. Once everything reaches for `getInstance()`, every class hides a dependency and every test shares state. See [Singleton: when not to use it](patterns/singleton/README.md#when-not-to-use-it).
- **A Mediator grown into a god object.** Docking control starts by pairing ships with free pads and tugs, then slowly absorbs customs, billing and maintenance rules until it is the only class anyone edits. A mediator should route, not decide. See [Mediator: when not to use it](patterns/mediator/README.md#when-not-to-use-it).
- **Abstracting before the second real need.** Building a `ShipyardFactory` hierarchy while only Mars builds ships. Wait until Europa opens: the second case shows which parts really vary, and guessing earlier usually guesses wrong. See [Abstract Factory: when not to use it](patterns/abstract-factory/README.md#when-not-to-use-it).

Removing a pattern that no longer earns its keep is as valid a change as adding one.

## Anti-patterns

An anti-pattern is a common answer that looks reasonable and makes things worse. Naming them helps you spot them early.

| Anti-pattern | What it looks like at Tycho | The fix |
|---|---|---|
| God object | `SpaceportManager` books shipments, plans routes, prints manifests and runs launches; every change touches it | Split it by reason to change: [single responsibility](principles.md#single-responsibility), often with a [Facade](patterns/facade/README.md) left at the front for old callers |
| Golden hammer | Every problem gets the team's favourite pattern, so even a two-value setting has its own Strategy hierarchy | [Start from the problem](#start-from-the-problem-not-the-pattern); a plain `if` is allowed |
| Lava flow | An old Lantern decoder nobody dares delete, still compiled and still "maintained" | Prove it is unused, then delete it; if it is still needed, put it behind an [Adapter](patterns/adapter/README.md) so it stays in one place |
| Copy-paste programming | The fastest-route code copied from `Courier` into `Probe`, and fixed in only one of them | [Don't repeat yourself](principles.md#dont-repeat-yourself-dry); a shared [Strategy](patterns/strategy/README.md) or [Template Method](patterns/template-method/README.md) gives the logic one home |
| Premature optimisation | A caching layer and object pooling for a report that runs once a day | Measure first; when a real cost appears, a [Proxy](patterns/proxy/README.md) or [Flyweight](patterns/flyweight/README.md) can add the optimisation without changing callers |
| Magic numbers | `if (temp < -63)` and `fuel * 1.17` scattered across the code with no names | Name each value once, in the place that owns it: [encapsulate what varies](principles.md#encapsulate-what-varies) |

## Principles first

Patterns are ways of following the [design principles](principles.md), not goals of their own. When you feel a pattern coming, name the principle the code breaks first. If a smaller change, such as a function, a parameter or a renamed class, fixes that principle, prefer it; the pattern will still be there when the second real case arrives.
