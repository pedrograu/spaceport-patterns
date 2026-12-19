# Model-View-Controller

> **Intent:** Combine Observer, Strategy and Composite to split a user interface into a model that holds the data, views that show it, and a controller that turns user actions into changes.

## The problem

Mission control at Tycho has a fuel dashboard. It shows each ship's fuel level and refuelling priority, and the operator can refuel a ship or raise its priority. The first version was one class, `FuelDashboard`: it kept the fuel levels, printed the screen and handled the operator's buttons, all in the same methods.

```mermaid
classDiagram
    class FuelDashboard {
        -Map~String, Integer~ fuel
        -Map~String, Integer~ priority
        +onRefuelPressed(ship)
        +onRaisePriorityPressed(ship)
        -countLow() long
    }
```

```java
class FuelDashboard {
    private final Map<String, Integer> fuel = new LinkedHashMap<>();
    private final Map<String, Integer> priority = new LinkedHashMap<>();

    void onRefuelPressed(String ship) {
        fuel.put(ship, 100);
        System.out.println("Fuel dashboard | low on fuel: " + countLow() + " of " + fuel.size());
        fuel.forEach((name, percent) -> System.out.printf("%-9s| %3d%% fuel | priority %d%n",
                name, percent, priority.get(name)));
    }

    void onRaisePriorityPressed(String ship) {
        if (priority.get(ship) == 1) {
            throw new IllegalArgumentException(ship + " already has priority 1");
        }
        priority.merge(ship, -1, Integer::sum);
        System.out.println("Fuel dashboard | low on fuel: " + countLow() + " of " + fuel.size());
        fuel.forEach((name, percent) -> System.out.printf("%-9s| %3d%% fuel | priority %d%n",
                name, percent, priority.get(name)));
    }
}
```

Three requests showed what was wrong:

1. **A new look edits the data rules.** Moving the summary line below the ships meant changing the same methods that decide what a refuel does.
2. **A second screen copies everything.** The director wanted a summary display in her office. It needed the same fuel data and the same updates, so the only option was a second copy of the class.
3. **The operator rules are fixed.** New operators train on the live dashboard. A training mode that only shows what a button *would* do needed an `if (training)` in every handler.

This design breaks two principles:

- [Single responsibility](../../principles.md#single-responsibility): one class holds the data, draws the screen and handles input, so a change for any of them touches all three (problems 1 and 2).
- [Loose coupling](../../principles.md#loose-coupling): the data is welded to one screen and one set of operator rules, so neither can be added or swapped without editing it (problems 2 and 3).

## The pattern

Split the class into three roles, each built from a pattern you already know:

- **Model.** `FuelModel` holds the ships' fuel levels and priorities and enforces the rules, such as "priority 1 is the top". It knows nothing about screens. When its data changes, it notifies its listeners.
- **View.** `DashboardView` listens to the model and redraws when told. It is made of panels: a `SummaryPanel` and one `ShipPanel` per ship. The view is itself a panel, so a dashboard can contain another dashboard.
- **Controller.** `DashboardController` decides what an operator's button press means. The view holds one and passes every press to it. `LiveController` changes the model; `TrainingController` only logs what it would do. The view can switch between them at runtime.

| Part | Pattern | Why |
|---|---|---|
| `FuelModel` → `DashboardView` | [Observer](../observer/README.md) | The model announces changes without knowing which views exist |
| `DashboardView` with its panels | [Composite](../composite/README.md) | The view draws a single panel or a whole dashboard the same way |
| `DashboardView` → `DashboardController` | [Strategy](../strategy/README.md) | The view's response to input is swapped without touching the view |

A press travels in a loop: view → controller → model → (notify) → view. The controller never draws, and the model never knows who is watching.

## Structure

```mermaid
classDiagram
    class FuelModel {
        +subscribe(listener)
        +ships() List~ShipStatus~
        +ship(name) ShipStatus
        +refuel(name)
        +raisePriority(name)
    }
    class FuelListener {
        <<interface>>
        +modelChanged()
    }
    class Panel {
        <<interface>>
        +render(ships) List~String~
    }
    class ShipPanel
    class SummaryPanel
    class DashboardView {
        +refuelPressed(ship)
        +raisePriorityPressed(ship)
        +useController(controller)
        +draw()
    }
    class DashboardController {
        <<interface>>
        +refuel(ship)
        +raisePriority(ship)
    }
    class LiveController
    class TrainingController

    FuelModel o-- FuelListener : notifies
    FuelListener <|.. DashboardView
    Panel <|.. ShipPanel
    Panel <|.. SummaryPanel
    Panel <|.. DashboardView
    DashboardView o-- Panel : panels
    DashboardView --> FuelModel : reads
    DashboardView o-- DashboardController : passes input to
    DashboardController <|.. LiveController
    DashboardController <|.. TrainingController
    LiveController --> FuelModel : changes
    TrainingController --> FuelModel : reads
```

| Role | In this example | Pattern role |
|---|---|---|
| Model | `FuelModel` | Observer subject |
| View | `DashboardView`, with `ShipPanel` and `SummaryPanel` | Observer listener; Composite and its leaves; Strategy context |
| Controller | `DashboardController`, with `LiveController` and `TrainingController` | Strategy and its concrete strategies |

### What changed

| Before | After |
|---|---|
| One class holds data, draws and handles input | Model, view and controller each own one of these |
| A new look edits the data rules | A new look is a new panel; the model is untouched |
| A second screen copies the whole class | A second view subscribes to the same model |
| Training mode needs an `if` in every handler | Training mode is another controller, switched in at runtime |

## When to use it

- A user interface shows data that changes, and the rules for that data matter on their own.
- The same data appears on more than one screen, or in more than one form.
- What a user action means depends on a mode, a role or a configuration.

## When not to use it

- A small tool with one screen and almost no rules: three roles and their wiring cost more than they save.
- The framework you use already splits the roles for you. Follow its split instead of adding a second one on top.
- Every change redraws every view. With many views or a large model, notify with what changed, or redraw only the affected panels.

## Often confused with

- **Model-View-Presenter (MVP)** and **Model-View-ViewModel (MVVM)** are variations on the same split. In MVP the presenter updates a passive view directly; in MVVM the view binds to a view model that exposes the data ready to show, and the binding replaces most of the controller.

## Principles applied

- [Single responsibility](../../principles.md#single-responsibility): the model owns the data rules, the view owns the look, and the controller owns what a press means.
- [Loose coupling](../../principles.md#loose-coupling): the model knows its views only as listeners, and the view knows its controller only by its interface, so either side can be replaced.

## Example

All three languages run the same demo. The model tracks two ships: the courier Swift at 40% fuel and priority 1, and the hauler Ore Mule at 35% and priority 2. Below 50% counts as low on fuel. The view draws the dashboard, the operator refuels Swift through the live controller and the view redraws itself, then the dashboard switches to training mode and the operator refuels Ore Mule:

```
Fuel dashboard | low on fuel: 2 of 2
Swift    |  40% fuel | priority 1
Ore Mule |  35% fuel | priority 2
Operator refuels Swift.
Fuel dashboard | low on fuel: 1 of 2
Swift    | 100% fuel | priority 1
Ore Mule |  35% fuel | priority 2
Training mode: the operator refuels Ore Mule.
training: would refuel Ore Mule from 35%
```

The model doesn't change in training mode, so the dashboard isn't redrawn.

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :mvc-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :mvc-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/mvc/python && python -m mvc.demo` |

## In Java

The model enforces its rules, stores the change and then notifies every listener. A rejected change notifies no one:

```java
public void raisePriority(String name) {
    var ship = ship(name);
    if (ship.priority() == 1) {
        throw new IllegalArgumentException(name + " already has priority 1");
    }
    update(new ShipStatus(name, ship.fuelPercent(), ship.priority() - 1));
}

private void update(ShipStatus ship) {
    ships.put(ship.name(), ship);
    for (var listener : List.copyOf(listeners)) {
        listener.modelChanged();
    }
}
```

The view plays all three pattern roles. It is a listener, a panel made of panels, and the context of its controller:

```java
public final class DashboardView implements Panel, FuelListener {
```

```java
public void useController(DashboardController controller) {
    this.controller = controller;
}

public void refuelPressed(String ship) {
    controller.refuel(ship);
}
```

```java
public void draw() {
    render(model.ships()).forEach(screen);
}

@Override
public void modelChanged() {
    draw();
}

@Override
public List<String> render(List<ShipStatus> ships) {
    return panels.stream().flatMap(panel -> panel.render(ships).stream()).toList();
}
```

The training controller reads the model but never changes it:

```java
@Override
public void refuel(String ship) {
    var status = model.ship(ship);
    log.accept("training: would refuel %s from %d%%".formatted(ship, status.fuelPercent()));
}
```

## In Kotlin

The roles are the same; Kotlin makes the wiring shorter. `vararg` takes the panels, `flatMap` joins their lines, and a `var` property replaces `useController`, so switching to training mode is `view.controller = TrainingController(model, screen)`:

```kotlin
class DashboardView(
    private val model: FuelModel,
    var controller: DashboardController,
    private val screen: (String) -> Unit,
    private vararg val panels: Panel,
) : Panel, FuelListener {

    fun refuelPressed(ship: String) = controller.refuel(ship)

    fun raisePriorityPressed(ship: String) = controller.raisePriority(ship)

    fun draw() = render(model.ships).forEach(screen)

    override fun modelChanged() = draw()

    override fun render(ships: List<ShipStatus>) = panels.flatMap { it.render(ships) }
}
```

In the model, `copy` builds the changed ship and `require` states each rule:

```kotlin
fun refuel(name: String) = update(ship(name).copy(fuelPercent = 100))

fun raisePriority(name: String) {
    val ship = ship(name)
    require(ship.priority > 1) { "$name already has priority 1" }
    update(ship.copy(priority = ship.priority - 1))
}
```

## In Python

A listener is any callable with no arguments, so the view needs no listener interface: the demo subscribes its bound method.

```python
model.subscribe(view.draw)
```

Panels and controllers are `Protocol`s, matched by shape. A controller has two methods, so it is a protocol rather than a plain function:

```python
class DashboardController(Protocol):
    def refuel(self, ship: str) -> None: ...

    def raise_priority(self, ship: str) -> None: ...
```

The view's composite part is one comprehension, and switching controllers is an assignment to `view.controller`:

```python
def draw(self) -> None:
    for line in self.render(self.model.ships):
        self.screen(line)

def render(self, ships: list[ShipStatus]) -> list[str]:
    return [line for panel in self._panels for line in panel.render(ships)]
```

## In the wild

- **Java:** Swing, where components such as `JTable` draw a separate model (`TableModel`) and repaint when it fires change events.
- **Spring:** Spring MVC, where `@Controller` classes handle requests, fill a `Model` and name a view to render it.
- **Android:** Jetpack's `ViewModel` with observable state, an MVVM variant of the same split.
- **Python:** Django, which calls its split model-template-view: its "view" plays the controller and its template plays the view.
