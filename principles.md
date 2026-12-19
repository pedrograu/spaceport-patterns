# Design principles

Patterns are not the goal. They are proven ways of following a few design principles in situations that keep coming up. If you can recognise a broken principle in your own code, you can usually work out which pattern helps, or that a simpler change is enough.

This page introduces the principles. Each pattern page has a **Principles applied** section with the principles it fixes, and every "Applied in" line below links straight to those sections.

## SOLID

Five principles for object-oriented design, collected by Robert C. Martin. The name comes from their initials.

### Single responsibility

> A class should have only one reason to change.

A "reason to change" is a person or rule that can ask for a change. When one class serves several of them, a change for one can break another.

**Broken:** a `Shipment` class calculates its price, prints the cargo manifest and saves itself to the database. Pricing rules, manifest format and storage all change for different reasons, and every change touches the same class.

**Followed:** `Shipment` holds the data; a `PriceCalculator`, a `ManifestPrinter` and a `ShipmentRepository` each own one concern.

**Applied in:** [Strategy](patterns/strategy/README.md#principles-applied), [Decorator](patterns/decorator/README.md#principles-applied), [Adapter](patterns/adapter/README.md#principles-applied), [Iterator](patterns/iterator/README.md#principles-applied), [State](patterns/state/README.md#principles-applied), [Proxy](patterns/proxy/README.md#principles-applied), [Model-View-Controller](patterns/mvc/README.md#principles-applied), [Builder](patterns/builder/README.md#principles-applied), [Chain of Responsibility](patterns/chain-of-responsibility/README.md#principles-applied), [Interpreter](patterns/interpreter/README.md#principles-applied), [Mediator](patterns/mediator/README.md#principles-applied), [Memento](patterns/memento/README.md#principles-applied), [Visitor](patterns/visitor/README.md#principles-applied).

### Open-closed

> Software should be open for extension but closed for modification.

You should be able to add new behaviour by adding code, not by editing code that already works.

**Broken:** shipment add-ons are priced in one method with an `if` per add-on. Adding cryo-storage means editing that method, and retesting every other add-on.

**Followed:** each add-on is its own class. Adding cryo-storage means adding one class; nothing existing changes.

**Applied in:** [Strategy](patterns/strategy/README.md#principles-applied), [Observer](patterns/observer/README.md#principles-applied), [Decorator](patterns/decorator/README.md#principles-applied), [Factory Method](patterns/factory-method/README.md#principles-applied), [Abstract Factory](patterns/abstract-factory/README.md#principles-applied), [Command](patterns/command/README.md#principles-applied), [Adapter](patterns/adapter/README.md#principles-applied), [Composite](patterns/composite/README.md#principles-applied), [State](patterns/state/README.md#principles-applied), [Proxy](patterns/proxy/README.md#principles-applied), [Chain of Responsibility](patterns/chain-of-responsibility/README.md#principles-applied), [Bridge](patterns/bridge/README.md#principles-applied), [Interpreter](patterns/interpreter/README.md#principles-applied), [Visitor](patterns/visitor/README.md#principles-applied).

### Liskov substitution

> Objects of a subtype must be usable wherever the base type is expected, without surprises.

A subtype must keep the promises of the type it replaces: accept the same inputs, give results the caller can rely on, and not throw where the base type wouldn't.

**Broken:** `Probe extends Ship`, but `Probe.boardCrew()` throws because probes have no crew. Any code that boards the crew of "a ship" now fails for probes.

**Followed:** crewed and uncrewed ships are separate types, and only crewed ships offer `boardCrew()`.

Every pattern that swaps one object for another behind a shared type relies on this principle: each implementation must honour the same contract.

**Applied in:** no pattern page yet.

### Interface segregation

> Clients should not be forced to depend on methods they do not use.

Prefer several small interfaces over one large one.

**Broken:** a `ShipControls` interface has `dock()`, `openAirlock()` and `adjustLifeSupport()`. Probes have no airlock or life support, so they implement two methods that throw or do nothing.

**Followed:** `Dockable`, `HasAirlock` and `HasLifeSupport` are separate interfaces. Each ship implements only what it has.

**Applied in:** no pattern page yet.

### Dependency inversion

> Depend on abstractions, not on concrete classes. High-level and low-level code should both depend on the abstraction.

The code that makes decisions should not be tied to the classes that carry out the details.

**Broken:** `MissionControl` creates `new MarsShipyard()` directly. It cannot work with the Europa shipyard without being edited, and it cannot be tested without a real shipyard.

**Followed:** `MissionControl` depends on a `Shipyard` interface; `MarsShipyard` and `EuropaShipyard` implement it, and the right one is passed in.

**Applied in:** [Observer](patterns/observer/README.md#principles-applied), [Factory Method](patterns/factory-method/README.md#principles-applied), [Abstract Factory](patterns/abstract-factory/README.md#principles-applied), [Command](patterns/command/README.md#principles-applied), [Prototype](patterns/prototype/README.md#principles-applied).

## Other principles the patterns rely on

### Encapsulate what varies

> Find the parts of the design that change, and separate them from the parts that stay the same.

This is the idea behind most patterns: give the changing part its own home, behind an interface, so changes stay in one place.

**Applied in:** no pattern page yet.

### Program to an interface, not an implementation

> Declare variables and parameters with the most general type that does the job.

Code written against an interface works with any implementation, including ones that don't exist yet. This is the everyday form of dependency inversion.

**Applied in:** [Iterator](patterns/iterator/README.md#principles-applied), [Composite](patterns/composite/README.md#principles-applied).

### Favour composition over inheritance

> Get behaviour by holding other objects, not by extending classes.

Inheritance fixes behaviour when the class is written. Composition lets you choose, combine and change behaviour while the program runs.

**Applied in:** [Bridge](patterns/bridge/README.md#principles-applied).

### Loose coupling

> Objects that interact should know as little as possible about each other.

The less two objects know about each other, the more freely each can change.

**Applied in:** [Facade](patterns/facade/README.md#principles-applied), [Model-View-Controller](patterns/mvc/README.md#principles-applied), [Mediator](patterns/mediator/README.md#principles-applied).

### Least knowledge

> Talk only to your immediate friends.

Also called the Law of Demeter. Avoid long chains through other objects' internals.

**Broken:** `ship.getEngine().getFuelTank().getLevel()` ties the caller to how a ship is built inside.

**Followed:** `ship.fuelLevel()`; the ship decides how to answer.

**Applied in:** [Facade](patterns/facade/README.md#principles-applied), [Memento](patterns/memento/README.md#principles-applied).

### The Hollywood principle

> Don't call us, we'll call you.

High-level components decide when low-level components run. Low-level components plug in, but never call up into the high-level ones.

**Applied in:** [Template Method](patterns/template-method/README.md#principles-applied).

### Don't repeat yourself (DRY)

> Every piece of knowledge should have a single, authoritative place in the system.

Duplicated logic drifts apart: one copy gets fixed and the other doesn't. Duplication is often the first visible symptom that a more important principle is broken.

**Applied in:** [Template Method](patterns/template-method/README.md#principles-applied), [Flyweight](patterns/flyweight/README.md#principles-applied), [Prototype](patterns/prototype/README.md#principles-applied).
