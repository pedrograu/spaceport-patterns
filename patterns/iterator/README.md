# Iterator

> **Intent:** Give a way to visit every element of a collection one by one, without exposing how the collection stores them.

## The problem

Before a ship leaves Tycho, mission control prints the cargo manifest of every docked ship. The cargo bays don't store shipments the same way:

- A hauler's bay is a fixed row of numbered slots. Shipments go into any free slot, so some slots are empty.
- A courier's bay groups shipments by priority, most urgent first, because that is the order they are unloaded.

The first `ManifestPrinter` had a method for each bay, and each one reached into the bay's storage:

```mermaid
classDiagram
    class ManifestPrinter {
        +printHauler(bay)
        +printCourier(bay)
    }
    class SlottedCargoBay {
        +slots() Shipment[]
    }
    class PriorityCargoBay {
        +shipmentsByPriority() SortedMap
    }

    ManifestPrinter --> SlottedCargoBay : reads slots
    ManifestPrinter --> PriorityCargoBay : reads the map
```

```java
class ManifestPrinter {
    void printHauler(SlottedCargoBay bay) {
        Shipment[] slots = bay.slots();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) {
                printLine(slots[i]);
            }
        }
    }

    void printCourier(PriorityCargoBay bay) {
        for (List<Shipment> shipments : bay.shipmentsByPriority().values()) {
            for (Shipment shipment : shipments) {
                printLine(shipment);
            }
        }
    }
}
```

Three problems followed:

1. **The printer knows every bay's insides.** It has to know that empty slots are `null` and that the courier's shipments sit in lists inside a map.
2. **A new kind of bay edits the printer.** When the tugs got a small bay of their own, the printer needed a third method and a third loop.
3. **Bays can't change their storage.** The courier team wanted to keep each priority in a queue instead of a list. Every loop that reads the map would break, so they didn't.

This design breaks two principles:

- [Single responsibility](../../principles.md#single-responsibility): walking through a bay is the bay's job, but the printer does it, so it changes whenever a bay's storage changes (problems 1 and 3).
- [Program to an interface](../../principles.md#program-to-an-interface-not-an-implementation): the printer asks for each concrete bay, so every new bay needs new printer code (problem 2).

## The pattern

Let each bay hand out its shipments one at a time, and let the printer ask only for that:

- **`Iterator<Shipment>`** is the cursor: `hasNext()` says whether a shipment is left, `next()` returns it.
- **`Iterable<Shipment>`** is the collection's side: one method, `iterator()`, that returns a fresh cursor.
- **`SlottedCargoBay`** and **`PriorityCargoBay`** implement `Iterable`. The slotted bay writes its own iterator that skips empty slots; the priority bay flattens its map and reuses the iterator the library already gives.
- **`ManifestPrinter`** is the *client*. It takes any `Iterable<Shipment>` and loops with a plain `for`. It never sees a slot or a priority.

A new bay only has to be iterable; the printer is untouched. A bay can change its storage as long as it still hands out the same shipments.

Modern languages build this pattern in. Java's for-each, Kotlin's `for` and Python's `for` all run on it, and most collections already come with an iterator. You write one by hand only for storage of your own, like the slotted bay.

## Structure

```mermaid
classDiagram
    class ManifestPrinter {
        +print(ship, cargo)
    }
    class Iterable {
        <<interface>>
        +iterator() Iterator
    }
    class Iterator {
        <<interface>>
        +hasNext() boolean
        +next() Shipment
    }
    class SlottedCargoBay {
        -Shipment[] slots
        +load(slot, shipment)
    }
    class SlotIterator {
        -int position
    }
    class PriorityCargoBay {
        -SortedMap byPriority
        +load(priority, shipment)
    }

    ManifestPrinter --> Iterable : loops over
    Iterable <|.. SlottedCargoBay
    Iterable <|.. PriorityCargoBay
    Iterator <|.. SlotIterator
    SlottedCargoBay ..> SlotIterator : creates
    Iterable ..> Iterator : creates
```

| Role | In this example |
|---|---|
| Iterator | `Iterator<Shipment>`, implemented by `SlotIterator` inside `SlottedCargoBay` |
| Aggregate | `Iterable<Shipment>` |
| Concrete aggregates | `SlottedCargoBay`, `PriorityCargoBay` |
| Client | `ManifestPrinter` |

### What changed

| Before | After |
|---|---|
| The printer loops over slots and over the priority map | Each bay hands out its own iterator |
| The printer has one method per kind of bay | One `print` takes any `Iterable<Shipment>` |
| Bays expose `slots()` and `shipmentsByPriority()` | Bays expose only `load` and `iterator()` |
| Changing a bay's storage breaks the printer | Storage is private; only the bay changes |
| A new bay means a new printer method | A new bay implements `Iterable`; nothing else changes |

## When to use it

- Callers need every element but shouldn't know how the collection stores them.
- The storage is your own: slots with gaps, a tree, pages fetched one at a time.
- Several collections should work with the same loop, or with library code that takes an `Iterable`.
- You want to walk a collection in more than one order, each with its own iterator.

## When not to use it

- The data already lives in a standard list, set or map. Return it (read-only) or let the class implement `Iterable` by delegating; don't write an iterator by hand.
- Callers need random access or the size up front. An iterator only goes forward, one element at a time.
- The collection changes while someone iterates. Decide what should happen, such as failing fast or iterating over a copy; a plain iterator gives no answer.

## Often confused with

- **Composite** builds a tree where a group and a single item share one interface. The tree is often walked with an iterator, but Composite is about the shape of the structure; Iterator is about visiting it.
- **Visitor** runs an operation on every element of a structure, picking the code by the element's type. Iterator just hands elements out; what to do with each one stays with the caller.

## Principles applied

- [Single responsibility](../../principles.md#single-responsibility): each bay walks its own storage, and the printer only prints.
- [Program to an interface](../../principles.md#program-to-an-interface-not-an-implementation): the printer takes any `Iterable<Shipment>`, so new bays work without touching it.

## Example

All three languages run the same demo. A hauler and the courier *Swift* are docked at Tycho:

| Bay | Stored as | Shipments |
|---|---|---|
| Hauler | 5 slots | slot 0: Mining drills, slot 2: Water ice, slot 4: Habitat panels |
| Courier | by priority | priority 2: Survey drones; priority 1: Medical supplies, then Lab samples |

The printer prints both through the same loop. Empty slots are skipped, and the courier's shipments come out most urgent first:

```
Hauler manifest:
  Mining drills     30 t -> MARS
  Water ice         55 t -> EARTH
  Habitat panels    20 t -> EUROPA
Courier Swift manifest:
  Medical supplies   2 t -> EUROPA
  Lab samples        1 t -> EARTH
  Survey drones      3 t -> MARS
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :iterator-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :iterator-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/iterator/python && python -m iterator.demo` |

## In Java

The slotted bay writes its own iterator. `hasNext()` moves past empty slots, so calling it twice is safe, and `next()` throws once the bay is used up:

```java
@Override
public Iterator<Shipment> iterator() {
    return new SlotIterator();
}

private final class SlotIterator implements Iterator<Shipment> {

    private int position = 0;

    @Override
    public boolean hasNext() {
        while (position < slots.length && slots[position] == null) {
            position++;
        }
        return position < slots.length;
    }

    @Override
    public Shipment next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more shipments in the bay");
        }
        return slots[position++];
    }
}
```

The priority bay's storage is already made of collections, so it builds its iterator from a stream instead of writing one:

```java
@Override
public Iterator<Shipment> iterator() {
    return byPriority.values().stream().flatMap(List::stream).iterator();
}
```

The printer takes any `Iterable<Shipment>`, so a bay, a `List` in a test, or a future bay all work:

```java
public void print(String ship, Iterable<Shipment> cargo) {
    screen.accept(ship + " manifest:");
    var empty = true;
    for (var shipment : cargo) {
        screen.accept("  %-16s %3d t -> %s"
                .formatted(shipment.name(), shipment.weightTonnes(), shipment.destination()));
        empty = false;
    }
    if (empty) {
        screen.accept("  (empty)");
    }
}
```

## In Kotlin

The `iterator { }` builder replaces the hand-written iterator class: the bay `yield`s each shipment, and Kotlin turns the block into an `Iterator` that keeps its place between calls:

```kotlin
override fun iterator(): Iterator<Shipment> = iterator {
    for (shipment in slots) {
        if (shipment != null) yield(shipment)
    }
}
```

The priority bay flattens its lists:

```kotlin
override fun iterator(): Iterator<Shipment> = byPriority.values.flatten().iterator()
```

Implementing `Iterable` also gives each bay `map`, `filter` and the rest of the collection functions. A class that only needs to work in a `for` loop can skip `Iterable` and declare `operator fun iterator()` instead.

## In Python

The protocol is `__iter__`, and a generator writes the iterator for you: each `yield` hands out one shipment, and the function pauses there until the next one is asked for. No interface is declared; any object with `__iter__` works in a `for`:

```python
class SlottedCargoBay:
    def __init__(self, slot_count: int) -> None:
        self._slots: list[Shipment | None] = [None] * slot_count

    def load(self, slot: int, shipment: Shipment) -> None:
        if not 0 <= slot < len(self._slots):
            raise ValueError(f"No slot {slot} in a bay of {len(self._slots)} slots")
        self._slots[slot] = shipment

    def __iter__(self) -> Iterator[Shipment]:
        for shipment in self._slots:
            if shipment is not None:
                yield shipment
```

`yield from` hands out a whole list at a time:

```python
def __iter__(self) -> Iterator[Shipment]:
    for priority in sorted(self._by_priority):
        yield from self._by_priority[priority]
```

The printer's parameter is typed `Iterable[Shipment]`. A used-up iterator raises `StopIteration`, which `for` catches for you; each new `for` over a bay calls `__iter__` again and starts from the beginning.

## In the wild

- **Java:** `Iterable` and `Iterator` behind every for-each loop; `Scanner`, which is an `Iterator<String>`; `DirectoryStream`, an `Iterable<Path>` over a folder.
- **Spring:** `CrudRepository.findAll()` in Spring Data returns an `Iterable`, so callers don't depend on the collection behind it.
- **Kotlin:** `Sequence` and the `sequence { }` and `iterator { }` builders; any class with `operator fun iterator()` works in `for`.
- **Python:** generators; file objects, which iterate line by line; `os.scandir()`; the `itertools` module.
