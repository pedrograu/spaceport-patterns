# Memento

> **Intent:** Capture an object's state in a snapshot that only that object can read, so it can be restored later without exposing its internals.

## The problem

Before a risky course correction, the crew of the courier Swift want a way back. The flight recorder saves the navigation computer's position, heading and fuel, and if the correction goes wrong it puts them back. The first `FlightRecorder` did this by reading every field through a getter and writing it back through a setter.

```mermaid
classDiagram
    class NavigationComputer {
        -String position
        -int heading
        -int fuel
        +getPosition() String
        +setPosition(position)
        +getHeading() int
        +setHeading(heading)
        +getFuel() int
        +setFuel(fuel)
    }
    class FlightRecorder {
        -Deque~Map~ saved
        +save(computer)
        +restore(computer)
    }

    FlightRecorder --> NavigationComputer : reads and writes every field
```

```java
class FlightRecorder {
    private final Deque<Map<String, Object>> saved = new ArrayDeque<>();

    void save(NavigationComputer computer) {
        saved.push(Map.of(
                "position", computer.getPosition(),
                "heading", computer.getHeading(),
                "fuel", computer.getFuel()));
    }

    void restore(NavigationComputer computer) {
        var course = saved.pop();
        computer.setPosition((String) course.get("position"));
        computer.setHeading((Integer) course.get("heading"));
        computer.setFuel((Integer) course.get("fuel"));
    }
}
```

It worked, at a price:

1. **Anyone can corrupt the course.** The setters exist only for the recorder, but every class can call them. `setHeading(400)` or `setFuel(-5)` skips the checks that `correctCourse` makes.
2. **Every new field edits the recorder.** When the navigation computer started tracking speed, the recorder had to learn a new getter, a new setter and a new key.
3. **The recorder owns a format that isn't its own.** What a saved course looks like, its keys and their types, is decided by the recorder, far from the class it describes.

This design breaks two principles:

- [Least knowledge](../../principles.md#least-knowledge): the recorder reaches into the computer's internals, so the computer must open them to everyone (problem 1) and the recorder changes with them (problem 2).
- [Single responsibility](../../principles.md#single-responsibility): the recorder keeps a history and also decides how a navigation computer's state is stored (problem 3).

## The pattern

Let the object that owns the state take the snapshot, and give everyone else a sealed box:

- **`NavigationComputer`** is the *originator*. `save()` packs its own state into a snapshot, and `restore(snapshot)` unpacks it. It has no setters.
- **`CourseSnapshot`** is the *memento*. Others can hold it and pass it back, but only the navigation computer can read it.
- **`FlightRecorder`** is the *caretaker*. It keeps a stack of snapshots and decides when to save and restore, without ever looking inside one.

A new field is added in one place: the navigation computer and its snapshot. The recorder never changes.

## Structure

```mermaid
classDiagram
    class NavigationComputer {
        -String position
        -int heading
        -int fuel
        +correctCourse(newHeading, burnTonnes)
        +status() String
        +save() CourseSnapshot
        +restore(snapshot)
    }
    class CourseSnapshot {
        -String position
        -int heading
        -int fuel
    }
    class FlightRecorder {
        -Deque~CourseSnapshot~ snapshots
        +save()
        +restoreLast()
    }

    NavigationComputer ..> CourseSnapshot : creates and reads
    FlightRecorder o-- CourseSnapshot : keeps, never reads
    FlightRecorder --> NavigationComputer : asks to save and restore
```

| Role | In this example |
|---|---|
| Originator | `NavigationComputer` |
| Memento | `CourseSnapshot` |
| Caretaker | `FlightRecorder` |

### What changed

| Before | After |
|---|---|
| Public setters for every field | No setters; only `correctCourse` and `restore` change the state |
| The recorder reads every field | The recorder holds snapshots it can't read |
| The recorder decides the saved format | The navigation computer defines its own snapshot |
| A new field edits the recorder | A new field edits only the navigation computer |

## When to use it

- An object must be rolled back to an earlier state: undo, a failed operation, a "try it and see".
- Its state is private, and opening it up just for saving would let others break it.
- Something else decides *when* to save and restore, and shouldn't know *what* is saved.

## When not to use it

- The state is large or changes often. Every snapshot is a full copy; a long history costs memory. Storing the changes, or reversible commands, may be cheaper.
- The state is already public and immutable, such as a value object. Just keep the old value.
- The real world has moved on. Restoring the computer's figures doesn't put burned fuel back in the tank: a snapshot restores an object, not the effects it had outside itself.

## Often confused with

- **Command** undoes by running the reverse action: fire the thrusters backwards. Memento undoes by putting back a saved state. Use a command when a clean reverse exists, a memento when it doesn't; a command can also keep a memento for its own undo.
- **Prototype** also copies an object's state, but to *create* a new object that lives on. A memento copies state to *restore* the same object later, and nobody else can use the copy.

## Principles applied

- [Least knowledge](../../principles.md#least-knowledge): the recorder only asks the navigation computer to save and restore; it never touches its fields.
- [Single responsibility](../../principles.md#single-responsibility): the navigation computer owns its snapshot format, and the recorder only keeps the history.

## Example

All three languages run the same demo. The Swift is on its Luna-Mars transfer with 120 t of fuel. The recorder saves the course, a correction turns the ship to heading 135 and burns 50 t, and when the correction goes wrong the crew restores the saved course:

```
Swift:    Luna-Mars transfer, heading 090, fuel 120 t
Recorder: course saved
Crew:     correction to heading 135, burning 50 t
Swift:    Luna-Mars transfer, heading 135, fuel 70 t
Recorder: course restored
Swift:    Luna-Mars transfer, heading 090, fuel 120 t
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :memento-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :memento-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/memento/python && python -m memento.demo` |

## In Java

The snapshot is a public nested class with a private constructor and private fields. Others can hold one but can neither build nor read it. Java lets the enclosing class reach a nested class's private members, so the navigation computer alone can:

```java
public static final class CourseSnapshot {

    private final String position;
    private final int heading;
    private final int fuel;

    private CourseSnapshot(String position, int heading, int fuel) {
        this.position = position;
        this.heading = heading;
        this.fuel = fuel;
    }
}
```

```java
public CourseSnapshot save() {
    return new CourseSnapshot(position, heading, fuel);
}

public void restore(CourseSnapshot snapshot) {
    position = snapshot.position;
    heading = snapshot.heading;
    fuel = snapshot.fuel;
}
```

The recorder keeps them on a stack and never looks inside:

```java
public void save() {
    snapshots.push(computer.save());
    log.accept("Recorder: course saved");
}

public void restoreLast() {
    if (snapshots.isEmpty()) {
        throw new IllegalStateException("No saved course to restore");
    }
    computer.restore(snapshots.pop());
    log.accept("Recorder: course restored");
}
```

The compiler enforces the privacy; only reflection gets past it. A record would not work here, because every record component has a public accessor.

## In Kotlin

Kotlin works the other way round: an outer class can't see its nested class's private members. So the public type is an empty `sealed interface`, and the real snapshot is a `private data class` that only the navigation computer can name:

```kotlin
sealed interface CourseSnapshot
```

```kotlin
fun save(): CourseSnapshot = Course(position, heading, fuel)

fun restore(snapshot: CourseSnapshot) {
    val course = snapshot as Course
    position = course.position
    heading = course.heading
    fuel = course.fuel
}

private data class Course(val position: String, val heading: Int, val fuel: Int) : CourseSnapshot
```

Because the interface is sealed, no code outside this package can implement it, so `Course` is its only implementation and the cast in `restore` can't fail. Like Java, the privacy is checked by the compiler. The recorder uses Kotlin's `ArrayDeque`, and `error` throws when it is empty:

```kotlin
fun restoreLast() {
    val snapshot = snapshots.removeLastOrNull() ?: error("No saved course to restore")
    computer.restore(snapshot)
    log("Recorder: course restored")
}
```

## In Python

Python can't hide anything; privacy is a convention. The snapshot is a frozen dataclass whose fields start with an underscore, which says "don't read this" to people and linters:

```python
@dataclass(frozen=True)
class CourseSnapshot:
    _position: str
    _heading: int
    _fuel: int
```

```python
def save(self) -> CourseSnapshot:
    return CourseSnapshot(self._position, self._heading, self._fuel)

def restore(self, snapshot: CourseSnapshot) -> None:
    self._position = snapshot._position
    self._heading = snapshot._heading
    self._fuel = snapshot._fuel
```

`frozen=True` is enforced: assigning `snapshot._fuel = 999` raises an error, so a caretaker can't change a snapshot by accident. Reading `snapshot._fuel` is not prevented. The snapshot lives in the same module as the navigation computer, so the navigation computer reading its underscored fields stays within the convention. The recorder raises `RuntimeError` when there is nothing to restore.

## In the wild

- **Java:** `StateEditable` and `StateEdit` in `javax.swing.undo`: the object stores its own state into the edit, which hands it back on undo.
- **Android:** `View.onSaveInstanceState()` returns a `Parcelable` that the framework keeps and passes back to `onRestoreInstanceState`.
- **Python:** `random.getstate()` and `random.setstate(state)` save and restore the generator's state.
