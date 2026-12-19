# Proxy

> **Intent:** Put a stand-in in front of an object to control access to it, with the same interface, so callers can't tell the difference.

## The problem

The probe **Lantern** is far out beyond Europa. Every status request is a signal sent from Tycho and an answer sent back: slow, and paid for in antenna time. The control-room dashboard refreshes every few seconds, and at first it called `RemoteProbe.status()` on every refresh.

When the antenna bill arrived, someone added a cache inside `RemoteProbe`: keep the last answer, and only signal again once a minute has passed.

```mermaid
classDiagram
    class Dashboard {
        +refresh() String
    }
    class RemoteProbe {
        -ProbeStatus cached
        -long fetchedAt
        +status() ProbeStatus
        -sendSignalAndWait() ProbeStatus
    }

    Dashboard --> RemoteProbe : asks on every refresh
```

```java
class RemoteProbe {
    private final MissionClock clock;
    private ProbeStatus cached;
    private long fetchedAt;

    ProbeStatus status() {
        var now = clock.elapsedSeconds();
        if (cached == null || now - fetchedAt >= 60) {
            cached = sendSignalAndWait();
            fetchedAt = now;
        }
        return cached;
    }

    private ProbeStatus sendSignalAndWait() {
        ...
    }
}
```

Three problems:

1. **Every refresh was a round trip.** Before the cache, most refreshes paid for a slow signal only to learn what the dashboard already knew.
2. **The probe link does two jobs.** `RemoteProbe` now talks to the probe *and* decides how long an answer stays fresh. A change to the signalling and a change to the cache window edit the same class, and neither can be tested without the other.
3. **Every new rule edits the probe class.** When mission control asked that only it may send commands to Lantern, that check went into `RemoteProbe` too.

Problem 1 is why the cache exists. Problems 2 and 3 come from where it was put. This design breaks two principles:

- [Single responsibility](../../principles.md#single-responsibility): `RemoteProbe` changes for the signalling and for the caching (problem 2).
- [Open-closed](../../principles.md#open-closed): each new access rule means editing a class that already works (problem 3).

## The pattern

Keep the real object simple, and put a stand-in with the same interface in front of it:

- **`ProbeLink`** is the interface: anything that can answer `status()`.
- **`RemoteProbe`** is the real subject. It only signals the probe; in the example it counts round trips instead of waiting for them.
- **`CachingProbeLink`** is the proxy. It holds a `ProbeLink`, answers from its cache while the answer is fresh, and asks the real probe once the window has passed. It reads the time from the mission clock it is given.
- **`Dashboard`** is the client. It holds a `ProbeLink` and can't tell which one it has.

Caching is only one reason to stand in front of an object. The same shape gives other kinds of proxy:

- **Remote proxy:** looks like a local object and forwards each call over a network or a signal link.
- **Virtual proxy:** delays creating an expensive object until someone first uses it.
- **Protection proxy:** checks who is calling before it forwards the call, such as "only mission control may send commands".

Mission control's rule becomes a new proxy class. `RemoteProbe` and `Dashboard` stay as they are.

## Structure

```mermaid
classDiagram
    class Dashboard {
        +refresh() String
    }
    class ProbeLink {
        <<interface>>
        +status() ProbeStatus
    }
    class RemoteProbe {
        +status() ProbeStatus
    }
    class CachingProbeLink {
        -ProbeLink probe
        -MissionClock clock
        -long windowSeconds
        +status() ProbeStatus
    }

    Dashboard --> ProbeLink : asks
    ProbeLink <|.. RemoteProbe
    ProbeLink <|.. CachingProbeLink
    CachingProbeLink --> ProbeLink : stands in front of
```

| Role | In this example |
|---|---|
| Subject | `ProbeLink` |
| Real subject | `RemoteProbe` |
| Proxy | `CachingProbeLink` |
| Client | `Dashboard` |

### What changed

| Before | After |
|---|---|
| `RemoteProbe` signals the probe and caches the answer | `RemoteProbe` only signals; `CachingProbeLink` only caches |
| The dashboard depends on `RemoteProbe` | The dashboard depends on `ProbeLink` and can't tell which one it has |
| A new access rule edits `RemoteProbe` | A new access rule is a new proxy |
| Turning the cache off means editing code | Wire the dashboard with or without the proxy |

## When to use it

- An object is slow or expensive to reach or to create, and callers shouldn't have to care.
- Some callers must be refused, counted or logged, and the object itself shouldn't know.
- You want to add that control without changing the object or its callers, and you control how the object is handed out.

## When not to use it

- The object is cheap and always allowed: a proxy is just indirection.
- Callers need fresh data on every call. A caching proxy answers with what it saw last; in the example a reading that changes inside the window isn't seen until the window ends.
- Hiding the cost can surprise. A call that looks local but crosses a slow link should often look slow, so callers handle delays and failures on purpose.

## Often confused with

- **Decorator** has the same shape: a wrapper with the same interface as the object it holds. A decorator *adds* behaviour the client asked for, and decorators are stacked freely. A proxy *controls access* to its subject, often decides whether to call it at all, and is usually one fixed wrapper put in place by whoever hands out the object, so the client doesn't know it's there.
- **Adapter** also stands between a client and an object, but it *changes* the interface so the two fit. A proxy keeps the interface exactly the same.

## Principles applied

- [Single responsibility](../../principles.md#single-responsibility): `RemoteProbe` only signals the probe; the caching rule lives in `CachingProbeLink`.
- [Open-closed](../../principles.md#open-closed): a new access rule is a new proxy; `RemoteProbe` and `Dashboard` stay untouched.

## Example

All three languages run the same demo. The dashboard asks Lantern through a caching proxy with a 60 s window. It refreshes at T+0, T+20 and T+40 s, inside the window, and again at T+90 s. Lantern's readings change before the last refresh. Only the first and the last refresh reach the probe.

```
T+0 s   Lantern: fuel 82%, hull -40 C
T+20 s  Lantern: fuel 82%, hull -40 C
T+40 s  Lantern: fuel 82%, hull -40 C
T+90 s  Lantern: fuel 81%, hull -38 C
Signal round trips: 2
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :proxy-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :proxy-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/proxy/python && python -m proxy.demo` |

## In Java

The subject is a single method, and the real probe and the proxy both implement it:

```java
@FunctionalInterface
public interface ProbeLink {

    ProbeStatus status();
}
```

The proxy holds the real link and decides when to use it. The clock is passed in, so tests and the demo can move time on without waiting:

```java
public final class CachingProbeLink implements ProbeLink {

    private final ProbeLink probe;
    private final MissionClock clock;
    private final long windowSeconds;
    private ProbeStatus cached;
    private long fetchedAt;

    public CachingProbeLink(ProbeLink probe, MissionClock clock, long windowSeconds) {
        this.probe = probe;
        this.clock = clock;
        this.windowSeconds = windowSeconds;
    }

    @Override
    public ProbeStatus status() {
        var now = clock.elapsedSeconds();
        if (cached == null || now - fetchedAt >= windowSeconds) {
            cached = probe.status();
            fetchedAt = now;
        }
        return cached;
    }
}
```

Whoever builds the dashboard decides whether it gets the proxy; the dashboard only sees a `ProbeLink`:

```java
var dashboard = new Dashboard(new CachingProbeLink(lantern, now::get, 60));
```

For interfaces with many methods, Java can build a proxy at runtime: `java.lang.reflect.Proxy.newProxyInstance` creates an object for any interface and sends every call to one `InvocationHandler`.

## In Kotlin

The mission clock is a plain function type, `() -> Long`, instead of a named interface, and the cache check reads as one expression with `takeIf` and `?:`:

```kotlin
class CachingProbeLink(
    private val probe: ProbeLink,
    private val missionClock: () -> Long,
    private val windowSeconds: Long,
) : ProbeLink {

    private var cached: ProbeStatus? = null
    private var fetchedAt = 0L

    override fun status(): ProbeStatus {
        val now = missionClock()
        val fresh = cached?.takeIf { now - fetchedAt < windowSeconds }
        return fresh ?: probe.status().also {
            cached = it
            fetchedAt = now
        }
    }
}
```

The real probe exposes its round-trip count as a property that only it can change:

```kotlin
class RemoteProbe(var readings: ProbeStatus) : ProbeLink {

    var roundTrips = 0
        private set

    override fun status(): ProbeStatus {
        roundTrips++
        return readings
    }
}
```

With a wider subject, `: ProbeLink by probe` would forward every member the proxy doesn't override, so it only writes the calls it controls.

## In Python

The subject is a `Protocol`, so the real probe and the proxy qualify by shape, and the mission clock is any callable that returns seconds:

```python
class ProbeLink(Protocol):
    def status(self) -> ProbeStatus: ...
```

```python
class CachingProbeLink:
    def __init__(self, probe: ProbeLink, mission_clock: Callable[[], int], window_seconds: int) -> None:
        self._probe = probe
        self._mission_clock = mission_clock
        self._window_seconds = window_seconds
        self._cached: ProbeStatus | None = None
        self._fetched_at = 0

    def status(self) -> ProbeStatus:
        now = self._mission_clock()
        if self._cached is None or now - self._fetched_at >= self._window_seconds:
            self._cached = self._probe.status()
            self._fetched_at = now
        return self._cached
```

For a subject with many methods, a proxy can define `__getattr__`. Python calls it only for attributes the proxy doesn't have itself, so one method can forward everything the proxy doesn't intercept.

## In the wild

- **Java:** `java.lang.reflect.Proxy` with an `InvocationHandler`, the basis of many framework proxies; `EntityManager.getReference` in Jakarta Persistence, which can return a lazy proxy that loads the entity on first use.
- **Spring:** beans with `@Transactional` or `@Cacheable` are called through a proxy that starts the transaction or checks the cache before the real method runs.
- **Python:** `weakref.proxy`; `multiprocessing` managers hand out proxy objects that forward method calls to an object in another process.
