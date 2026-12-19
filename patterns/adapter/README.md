# Adapter

> **Intent:** Convert the interface of an existing class into the one your code expects, so classes that could not work together can, without changing either.

## The problem

Mission control at Tycho shows readings from every ship on one dashboard. Modern ships have a `ShipComputer` that hands over a `TelemetryReading`. The old probe *Lantern* doesn't: its decades-old firmware only transmits a raw text frame such as `FUEL=40;TEMP=-63`, with the temperature in degrees Celsius. Its `LegacyProbe` class is shared with the probe's ground tools and can't be changed.

So every display at mission control learned to handle both kinds:

```mermaid
classDiagram
    class Dashboard {
        +refresh(sources)
    }
    class MissionLog {
        +record(sources)
    }
    class ShipComputer {
        +reading() TelemetryReading
    }
    class LegacyProbe {
        +name() String
        +transmit() String
    }

    Dashboard --> ShipComputer
    Dashboard --> LegacyProbe : parses the frame
    MissionLog --> ShipComputer
    MissionLog --> LegacyProbe : parses the frame
```

```java
class Dashboard {
    void refresh(List<Object> sources) {
        for (var source : sources) {
            if (source instanceof ShipComputer computer) {
                show(computer.reading());
            } else if (source instanceof LegacyProbe probe) {
                var fields = new HashMap<String, String>();
                for (var field : probe.transmit().split(";")) {
                    var parts = field.split("=");
                    fields.put(parts[0], parts[1]);
                }
                show(new TelemetryReading(probe.name(),
                        Integer.parseInt(fields.get("FUEL")),
                        Integer.parseInt(fields.get("TEMP")) + 273));
            }
        }
    }
}
```

`MissionLog` has the same loop, with its own copy of the parsing. Three problems followed:

1. **Parsing in every client.** The log's copy once forgot the `+ 273`, and recorded Lantern's hull in Celsius as if it were Kelvin. Nobody noticed, because the dashboard's copy was right.
2. **Every client knows two interfaces.** When a second old device came back into service, every display grew another `instanceof` branch.
3. **The probe can't be made to fit.** Adding `reading()` to `LegacyProbe` would be the easy fix, but its class isn't ours to edit.

This design breaks two principles:

- [Single responsibility](../../principles.md#single-responsibility): each display changes both for what it shows and for how an old frame is read, so the parsing is copied and drifts apart (problem 1).
- [Open-closed](../../principles.md#open-closed): a new kind of device means editing every display that already works (problem 2).

## The pattern

Put a small class between the probe and the displays that speaks both languages:

- **`TelemetrySource`** is the *target*: the one interface the displays use, with `reading()`.
- **`LegacyProbe`** is the *adaptee*: the existing class, left exactly as it is.
- **`LegacyProbeAdapter`** is the *adapter*. It implements `TelemetrySource`, holds a `LegacyProbe`, and turns each frame into a `TelemetryReading`: it parses the fields, converts Celsius to Kelvin, and rejects a malformed frame with a clear error.
- **`Dashboard`** is the *client*. It loops over its sources and never learns that one of them is an old probe.

`ShipComputer` implements `TelemetrySource` directly, so it needs no adapter. The parsing now lives in one place, and another old device needs one more adapter, not changes to every display.

This is an *object adapter*: it holds the adaptee (composition). A *class adapter* would extend the adaptee instead, which ties it to one class and needs a language that allows it.

## Structure

```mermaid
classDiagram
    class Dashboard {
        -List~TelemetrySource~ sources
        +refresh()
    }
    class TelemetrySource {
        <<interface>>
        +reading() TelemetryReading
    }
    class ShipComputer
    class LegacyProbeAdapter {
        -LegacyProbe probe
        +reading() TelemetryReading
    }
    class LegacyProbe {
        +name() String
        +transmit() String
    }

    Dashboard o-- TelemetrySource : reads
    TelemetrySource <|.. ShipComputer
    TelemetrySource <|.. LegacyProbeAdapter
    LegacyProbeAdapter --> LegacyProbe : translates
```

| Role | In this example |
|---|---|
| Target | `TelemetrySource` |
| Adaptee | `LegacyProbe` |
| Adapter | `LegacyProbeAdapter` |
| Client | `Dashboard` |

### What changed

| Before | After |
|---|---|
| Each display parses Lantern's frame itself | `LegacyProbeAdapter` parses it once |
| Displays check `instanceof LegacyProbe` | Displays see only `TelemetrySource` |
| A new old device edits every display | A new old device gets one new adapter |
| A malformed frame fails differently in each display | A malformed frame fails in one place, with one clear message |
| `LegacyProbe` would have to change to fit | `LegacyProbe` is untouched |

## When to use it

- You want to use an existing class, but its interface doesn't match what your code expects, and you can't or shouldn't change it.
- The class comes from a library, another team, or old code that other things still depend on.
- Several clients would otherwise each translate the same data.
- You are replacing one supplier or library with another and want the rest of the code to stay as it is.

## When not to use it

- You own both sides. Change one of them so they match; an adapter would only hide the mismatch.
- The interfaces differ in meaning, not just in shape. If the old device can't provide what the target promises, an adapter can only fake it.
- Only one client uses the old class, in one place. A small conversion function there may be enough.

## Often confused with

- **Facade** also wraps existing code, but to give a *simpler* interface to a whole subsystem. Adapter makes one class fit an interface that *already exists*.
- **Decorator** keeps the *same* interface and adds behaviour. Adapter *changes* the interface and adds nothing.
- **Proxy** keeps the *same* interface and controls access, for example by loading lazily or checking permissions. Adapter changes the interface.

## Principles applied

- [Single responsibility](../../principles.md#single-responsibility): the displays only show readings. Reading Lantern's frame belongs to one class.
- [Open-closed](../../principles.md#open-closed): another old device is one more adapter. No display has to be edited.

## Example

All three languages run the same demo. The courier *Swift* reports through its ship computer. The probe *Lantern* transmits a raw frame, and the dashboard reads it through a `LegacyProbeAdapter`:

```
Lantern transmits: FUEL=40;TEMP=-63
Mission control dashboard:
Swift   | fuel 82%, hull 640 K
Lantern | fuel 40%, hull 210 K
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :adapter-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :adapter-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/adapter/python && python -m adapter.demo` |

## In Java

The target is a single method:

```java
@FunctionalInterface
public interface TelemetrySource {

    TelemetryReading reading();
}
```

The adapter holds the probe and translates every call. Unknown fields are ignored; a missing field, a non-numeric value or a field without `=` throws an `IllegalArgumentException` that names the probe and quotes the frame:

```java
@Override
public TelemetryReading reading() {
    var frame = probe.transmit();
    var fields = fieldsOf(frame);
    return new TelemetryReading(
            probe.name(),
            number(fields, "FUEL", frame),
            number(fields, "TEMP", frame) + CELSIUS_TO_KELVIN);
}
```

A missing or non-numeric field fails the same way, never with a default:

```java
private int number(Map<String, String> fields, String key, String frame) {
    var value = fields.get(key);
    if (value == null) {
        throw malformed("has no " + key, frame);
    }
    try {
        return Integer.parseInt(value);
    } catch (NumberFormatException e) {
        throw malformed("has a non-numeric " + key, frame);
    }
}
```

The dashboard doesn't know that adapters exist:

```java
public void refresh() {
    for (var source : sources) {
        var reading = source.reading();
        screen.accept("%-7s | fuel %d%%, hull %d K"
                .formatted(reading.ship(), reading.fuelPercent(), reading.hullKelvin()));
    }
}
```

`split(";", -1)` keeps empty fields, so a frame with a trailing `;` is rejected instead of quietly accepted.

## In Kotlin

Kotlin adds extension functions, so the adapter can be offered as a method on the class you can't change, without changing it:

```kotlin
fun LegacyProbe.asTelemetrySource(): TelemetrySource = LegacyProbeAdapter(this)
```

The demo then reads like plain Kotlin: `Dashboard(listOf(swift, lantern.asTelemetrySource()), ::println)`. The adapter is the same class as in Java; `associate` builds the field map, and `?: throw` turns a missing or non-numeric field into an error:

```kotlin
override fun reading(): TelemetryReading {
    val frame = probe.transmit()
    val fields = frame.split(";").associate { field ->
        val parts = field.split("=", limit = 2)
        if (parts.size != 2) throw malformed("has a malformed field '$field'", frame)
        parts[0] to parts[1]
    }

    fun number(key: String): Int {
        val value = fields[key] ?: throw malformed("has no $key", frame)
        return value.toIntOrNull() ?: throw malformed("has a non-numeric $key", frame)
    }

    return TelemetryReading(probe.name, number("FUEL"), number("TEMP") + CELSIUS_TO_KELVIN)
}
```

## In Python

Python checks interfaces by shape, so the target is a `Protocol`. The adapter never declares that it implements it; having a `reading()` method is enough:

```python
class TelemetrySource(Protocol):
    def reading(self) -> TelemetryReading: ...
```

```python
class LegacyProbeAdapter:
    def __init__(self, probe: LegacyProbe) -> None:
        self._probe = probe

    def reading(self) -> TelemetryReading:
        frame = self._probe.transmit()
        fields = self._fields_of(frame)
        return TelemetryReading(
            self._probe.name,
            self._number(fields, "FUEL", frame),
            self._number(fields, "TEMP", frame) + CELSIUS_TO_KELVIN,
        )
```

Errors are `ValueError`s with the same messages as in Java and Kotlin. Python would also let you attach a `reading` method to `LegacyProbe` at runtime. Don't: that changes the class for every other user of it, which is exactly what the adapter avoids.

## In the wild

- **Java:** `InputStreamReader` turns an `InputStream` of bytes into a `Reader` of characters; `Arrays.asList` shows an array as a `List`.
- **Spring:** `HandlerAdapter` in Spring MVC lets the `DispatcherServlet` call any kind of handler the same way.
- **Kotlin:** `Array.asList()` and `Iterator.asSequence()` show existing objects through another interface.
- **Python:** `io.TextIOWrapper` gives a binary stream a text interface; `functools.cmp_to_key` turns an old-style comparison function into a `key` function.
