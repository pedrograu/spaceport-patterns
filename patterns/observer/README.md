# Observer

> **Intent:** Let an object announce changes to any number of listeners without knowing who they are, so listeners can be added or removed at runtime.

## The problem

Telemetry from every ship arrives at mission control in Tycho through one `TelemetryFeed`. The first version passed each reading straight to the three displays in the control room: the fuel gauge, the hull temperature alarm and the mission log.

```mermaid
classDiagram
    class TelemetryFeed {
        -FuelGauge fuelGauge
        -HullTemperatureAlarm hullAlarm
        -MissionLog missionLog
        +receive(reading)
    }
    class FuelGauge {
        +show(reading)
    }
    class HullTemperatureAlarm {
        +check(reading)
    }
    class MissionLog {
        +record(reading)
    }

    TelemetryFeed --> FuelGauge
    TelemetryFeed --> HullTemperatureAlarm
    TelemetryFeed --> MissionLog
```

```java
class TelemetryFeed {
    private final FuelGauge fuelGauge = new FuelGauge();
    private final HullTemperatureAlarm hullAlarm = new HullTemperatureAlarm();
    private final MissionLog missionLog = new MissionLog();

    void receive(TelemetryReading reading) {
        fuelGauge.show(reading);
        hullAlarm.check(reading);
        missionLog.record(reading);
    }
}
```

It worked until the control room changed:

1. **Every new display edits the feed.** When the comms team asked for a signal strength panel, the feed had to be opened, changed and retested.
2. **No change while running.** The mission log is only wanted during launches, but the feed always calls it. Switching it off meant a code change and a restart.
3. **The feed drags every display along.** It creates the displays itself, so it can't be built or tested without all three of them.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): adding or removing a display means editing a feed that already works (problems 1 and 2).
- [Dependency inversion](../../principles.md#dependency-inversion): the feed, which decides when readings go out, depends on the concrete displays instead of an abstraction (problem 3).

## The pattern

Turn the fixed calls into a list the feed doesn't control:

- **`TelemetryListener`** is the interface: one method, called with each new reading.
- **`FuelGauge`**, **`HullTemperatureAlarm`** and **`MissionLog`** are the listeners. Each decides on its own what to do with a reading; the alarm ignores anything at or below its threshold.
- **`TelemetryFeed`** is the *subject*. It keeps a list of listeners, lets anyone `subscribe` or `unsubscribe`, and on `publish` hands the reading to each one. It never knows which displays exist.

A new display is a new listener that subscribes; the feed is untouched. When a launch ends, mission control unsubscribes the log, and the other displays carry on.

## Structure

```mermaid
classDiagram
    class TelemetryFeed {
        -List~TelemetryListener~ listeners
        +subscribe(listener)
        +unsubscribe(listener)
        +publish(reading)
    }
    class TelemetryListener {
        <<interface>>
        +onReading(reading)
    }
    class FuelGauge
    class HullTemperatureAlarm {
        -int thresholdKelvin
    }
    class MissionLog
    class TelemetryReading {
        +String ship
        +int fuelPercent
        +int hullKelvin
    }

    TelemetryFeed o-- TelemetryListener : notifies
    TelemetryListener <|.. FuelGauge
    TelemetryListener <|.. HullTemperatureAlarm
    TelemetryListener <|.. MissionLog
    TelemetryListener ..> TelemetryReading : receives
```

| Role | In this example |
|---|---|
| Subject | `TelemetryFeed` |
| Observer | `TelemetryListener` |
| Concrete observers | `FuelGauge`, `HullTemperatureAlarm`, `MissionLog` |

### What changed

| Before | After |
|---|---|
| The feed holds a field for each display | The feed holds a list of `TelemetryListener` |
| A new display means editing the feed | A new display subscribes; the feed is untouched |
| The set of displays is fixed in code | `subscribe` and `unsubscribe` change it at runtime |
| The feed creates every display | Displays are created elsewhere and passed in |
| Testing the feed needs every display | Tests subscribe a lambda that records readings |

## When to use it

- One object changes, and others need to react, but which ones depends on configuration or the moment.
- The thing that changes shouldn't know, or can't know, who cares about it.
- Listeners come and go while the program runs.
- You keep adding "and also tell X" lines to the same method.

## When not to use it

- There is one listener and no sign of a second. A direct call is easier to read and to debug.
- The order of reactions matters, or one reaction depends on another. Observer hides that order behind a list; make the sequence explicit instead.
- A listener that throws, or is slow, holds up every listener after it. If that matters, publish through a queue or an event bus.
- Forgotten subscriptions keep listeners alive and keep them being called. Every `subscribe` needs a matching `unsubscribe`.

## Often confused with

- **Mediator** also decouples objects, but it sits in the middle and decides who talks to whom. The Observer subject just broadcasts; each listener decides what to do.
- **Publish-subscribe** with a message broker is Observer across processes: the publisher doesn't even know the list of subscribers, because the broker holds it.
- **Chain of Responsibility** passes a request along until *one* handler takes it. Observer gives every listener the same notification.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new display is a new listener. The feed is never edited.
- [Dependency inversion](../../principles.md#dependency-inversion): the feed depends only on `TelemetryListener`, so displays are plugged in and tests use stand-ins.

## Example

All three languages run the same demo. The courier *Swift* sends three readings during a launch from Tycho. The hull alarm's threshold is 1000 K.

| Reading | Fuel | Hull |
|---|---|---|
| 1 | 82% | 640 K |
| 2 | 79% | 1180 K |
| 3 | 77% | 1210 K |

All three displays subscribe. After the second reading the launch is over, so the mission log unsubscribes:

```
Fuel gauge  | Swift: 82% fuel
Mission log | Swift: fuel 82%, hull 640 K
Fuel gauge  | Swift: 79% fuel
Hull alarm  | Swift: hull at 1180 K, above 1000 K!
Mission log | Swift: fuel 79%, hull 1180 K
Launch complete: the mission log unsubscribes.
Fuel gauge  | Swift: 77% fuel
Hull alarm  | Swift: hull at 1210 K, above 1000 K!
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :observer-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :observer-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/observer/python && python -m observer.demo` |

## In Java

The listener interface is a single method:

```java
@FunctionalInterface
public interface TelemetryListener {

    void onReading(TelemetryReading reading);
}
```

The feed keeps the list and loops over a copy, so a listener can unsubscribe while it handles a reading:

```java
public final class TelemetryFeed {

    private final List<TelemetryListener> listeners = new ArrayList<>();

    public void subscribe(TelemetryListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(TelemetryListener listener) {
        listeners.remove(listener);
    }

    public void publish(TelemetryReading reading) {
        for (var listener : List.copyOf(listeners)) {
            listener.onReading(reading);
        }
    }
}
```

Each display writes to a `Consumer<String>` screen. The demo passes `System.out::println`; the tests pass `screen::add` on a list and check what was shown:

```java
@Override
public void onReading(TelemetryReading reading) {
    if (reading.hullKelvin() > thresholdKelvin) {
        screen.accept("Hull alarm  | %s: hull at %d K, above %d K!"
                .formatted(reading.ship(), reading.hullKelvin(), thresholdKelvin));
    }
}
```

To unsubscribe, keep a reference to the listener you subscribed. Two lambdas with the same body are not equal, so `unsubscribe` with a new lambda removes nothing.

## In Kotlin

A `fun interface` lets a one-off listener be a lambda, and the screen is a plain function type, `(String) -> Unit`, instead of `Consumer<String>`:

```kotlin
fun interface TelemetryListener {
    fun onReading(reading: TelemetryReading)
}

class FuelGauge(private val screen: (String) -> Unit) : TelemetryListener {

    override fun onReading(reading: TelemetryReading) =
        screen("Fuel gauge  | ${reading.ship}: ${reading.fuelPercent}% fuel")
}
```

`+=` and `-=` manage the list, and `toList()` takes the copy before notifying:

```kotlin
class TelemetryFeed {

    private val listeners = mutableListOf<TelemetryListener>()

    fun subscribe(listener: TelemetryListener) {
        listeners += listener
    }

    fun unsubscribe(listener: TelemetryListener) {
        listeners -= listener
    }

    fun publish(reading: TelemetryReading) {
        listeners.toList().forEach { it.onReading(reading) }
    }
}
```

Because of SAM conversion, a test can subscribe with a trailing lambda: `underTest.subscribe { received += it }`.

## In Python

Any callable can be a listener, so the interface is a type alias, and the displays are classes with `__call__` because they hold a screen and, for the alarm, a threshold:

```python
TelemetryListener = Callable[[TelemetryReading], None]
Screen = Callable[[str], None]


class HullTemperatureAlarm:
    def __init__(self, threshold_kelvin: int, screen: Screen) -> None:
        self.threshold_kelvin = threshold_kelvin
        self.screen = screen

    def __call__(self, reading: TelemetryReading) -> None:
        if reading.hull_kelvin > self.threshold_kelvin:
            self.screen(f"Hull alarm  | {reading.ship}: hull at {reading.hull_kelvin} K, above {self.threshold_kelvin} K!")
```

The feed calls each listener like a function:

```python
class TelemetryFeed:
    def __init__(self) -> None:
        self._listeners: list[TelemetryListener] = []

    def subscribe(self, listener: TelemetryListener) -> None:
        self._listeners.append(listener)

    def unsubscribe(self, listener: TelemetryListener) -> None:
        if listener in self._listeners:
            self._listeners.remove(listener)

    def publish(self, reading: TelemetryReading) -> None:
        for listener in list(self._listeners):
            listener(reading)
```

The demo passes `print` as the screen, and the tests pass a list's `append`. A plain function or a bound method subscribes just as well; bound methods of the same object compare equal, so `unsubscribe(screen.append)` removes an earlier `subscribe(screen.append)`. Unsubscribing a listener that never subscribed does nothing, as in Java and Kotlin.

## In the wild

- **Java:** `PropertyChangeListener` with `PropertyChangeSupport` in `java.beans`; listeners on Swing components, such as `ActionListener`.
- **Spring:** `ApplicationListener` and `@EventListener`, notified through `ApplicationEventPublisher`.
- **Kotlin:** `Delegates.observable`, which calls a handler every time a property changes.
- **Python:** signals in Django (`post_save.connect(handler)`); `tkinter.Variable.trace_add`, which calls back on every change of a variable.
