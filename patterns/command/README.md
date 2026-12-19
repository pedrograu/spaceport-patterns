# Command

> **Intent:** Turn a request into an object, so it can be queued, logged or undone, and the code that triggers it never knows who carries it out.

## The problem

Mission control at Tycho drives the systems of a hauler waiting in orbit for a docking slot. The first `MissionConsole` had one button per action and a `switch` that called the right ship system. Undo was a second `switch` that did the opposite.

```mermaid
classDiagram
    class MissionConsole {
        -SolarPanels solarPanels
        -CargoBay cargoBay
        -Thrusters thrusters
        -String lastButton
        +press(button)
        +undo()
    }
    class SolarPanels {
        +deploy()
        +retract()
    }
    class CargoBay {
        +open()
        +close()
    }
    class Thrusters {
        +fire(seconds)
        +fireReverse(seconds)
    }

    MissionConsole --> SolarPanels
    MissionConsole --> CargoBay
    MissionConsole --> Thrusters
```

```java
class MissionConsole {
    private final SolarPanels solarPanels = new SolarPanels();
    private final CargoBay cargoBay = new CargoBay();
    private final Thrusters thrusters = new Thrusters();
    private String lastButton = "";

    void press(String button) {
        switch (button) {
            case "deploy panels" -> solarPanels.deploy();
            case "open bay" -> cargoBay.open();
            case "fire thrusters" -> thrusters.fire(10);
            default -> throw new IllegalArgumentException("Unknown button: " + button);
        }
        lastButton = button;
    }

    void undo() {
        switch (lastButton) {
            case "deploy panels" -> solarPanels.retract();
            case "open bay" -> cargoBay.close();
            case "fire thrusters" -> thrusters.fireReverse(10);
            default -> throw new IllegalStateException("Nothing to undo");
        }
    }
}
```

The console grew with every request from the flight crews:

1. **Every new action edits the console.** A "prepare for docking" button meant a new case in `press`, and every other button had to be retested.
2. **The console depends on every ship system.** It creates the panels, the bay and the thrusters itself, so it can't be tested without them, and it can't drive a tug that has no cargo bay.
3. **Undo is special-case code for every action.** Each button needs a matching case in `undo`, written apart from the action and easy to get out of step with it. Only the last button is remembered, so a second undo repeats the first.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): adding an action, or its undo, means editing a console that already works (problems 1 and 3).
- [Dependency inversion](../../principles.md#dependency-inversion): the console, which decides when actions run, depends on the concrete ship systems instead of an abstraction (problem 2).

## The pattern

Make each action an object that knows how to do itself and how to take itself back:

- **`Command`** is the interface: `execute`, `undo` and a short `description`.
- **`DeploySolarPanels`**, **`OpenCargoBay`** and **`FireThrusters`** are the commands. Each holds the ship system it acts on and remembers whatever it needs to undo itself: `DeploySolarPanels` notes whether the panels were already out, so its undo never retracts panels it didn't deploy.
- **`SolarPanels`**, **`CargoBay`** and **`Thrusters`** are the *receivers*. They do the real work and know nothing about commands.
- **`MacroCommand`** is a command made of commands. "Prepare for docking" runs its steps in order and undoes them in reverse.
- **`MissionConsole`** is the *invoker*. It runs any command, keeps a history, and `undoLast` takes back the newest one. It never knows which ship systems exist.

A new action is a new command class; the console is untouched. Undo lives next to the action it reverses, and the history lets mission control undo as far back as it needs.

## Structure

```mermaid
classDiagram
    class MissionConsole {
        -Deque~Command~ history
        +run(command)
        +undoLast()
    }
    class Command {
        <<interface>>
        +execute()
        +undo()
        +description() String
    }
    class DeploySolarPanels
    class OpenCargoBay
    class FireThrusters {
        -int seconds
    }
    class MacroCommand {
        -List~Command~ commands
    }
    class SolarPanels {
        +deploy()
        +retract()
    }
    class CargoBay {
        +open()
        +close()
    }
    class Thrusters {
        +fire(seconds)
        +fireReverse(seconds)
    }

    MissionConsole o-- Command : history
    Command <|.. DeploySolarPanels
    Command <|.. OpenCargoBay
    Command <|.. FireThrusters
    Command <|.. MacroCommand
    MacroCommand o-- Command : runs
    DeploySolarPanels --> SolarPanels
    OpenCargoBay --> CargoBay
    FireThrusters --> Thrusters
```

| Role | In this example |
|---|---|
| Command | `Command` |
| Concrete commands | `DeploySolarPanels`, `OpenCargoBay`, `FireThrusters` |
| Macro command | `MacroCommand` |
| Receivers | `SolarPanels`, `CargoBay`, `Thrusters` |
| Invoker | `MissionConsole` |
| Client | `CommandDemo`, which builds the commands and hands them to the console |

### What changed

| Before | After |
|---|---|
| A `switch` on button names picks the action | Each action is its own `Command` object |
| A new action means editing the console | A new action is one new class; the console is untouched |
| The console holds and creates every ship system | The console holds only a history of `Command` |
| Undo is a second `switch`, apart from the actions | Each command undoes itself |
| Only the last button can be undone | `undoLast` walks back through the whole history |
| A sequence of actions needs its own button code | `MacroCommand` groups commands and undoes them in reverse |

## When to use it

- Requests must be undone, retried, queued or logged, not just carried out.
- The code that triggers an action (a button, a schedule, a network message) shouldn't know what the action does.
- Several triggers should start the same action, or one trigger should start a sequence of them.
- A `switch` on action names keeps growing, and so does its undo.

## When not to use it

- The action is a single call with no undo, queue or log. Call the method, or pass a function.
- Undo is hard to get right: firing thrusters can be reversed, but jettisoning cargo can't. A command that pretends to undo something irreversible is worse than no undo.
- Every action is a new class, so many tiny actions mean many tiny classes. If undo isn't needed, lambdas or function values are lighter.

## Often confused with

- **Strategy** also wraps behaviour in an object, but it is *how* the context does its own job right now. A command is a *request* to be run, perhaps later, and perhaps undone.
- **Memento** saves an object's state so it can be restored. A command undoes by doing the reverse action; when there is no reverse action, a command can keep a memento instead.
- **Composite** is what `MacroCommand` is: a command made of commands, treated like any single one.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new action, with its undo, is a new command class. The console is never edited.
- [Dependency inversion](../../principles.md#dependency-inversion): the console depends only on `Command`, so ship systems are plugged in through commands and tests use stand-ins.

## Example

All three languages run the same demo. Mission control deploys the hauler's solar panels, fires its thrusters for 10 s, then runs "Prepare for docking": open the cargo bay and fire the thrusters for another 5 s. Each second of burn adds 1 m/s. Then it undoes twice:

```
Run:  Deploy solar panels
Run:  Fire thrusters for 10 s
Run:  Prepare for docking
Ship: panels deployed, cargo bay open, speed 15 m/s
Undo: Prepare for docking
Ship: panels deployed, cargo bay closed, speed 10 m/s
Undo: Fire thrusters for 10 s
Ship: panels deployed, cargo bay closed, speed 0 m/s
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :command-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :command-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/command/python && python -m command.demo` |

## In Java

The command interface has the action, its reverse and a name for the console to show:

```java
public interface Command {

    void execute();

    void undo();

    String description();
}
```

A command remembers what it needs to undo itself:

```java
@Override
public void execute() {
    wereDeployed = panels.isDeployed();
    panels.deploy();
}

@Override
public void undo() {
    if (!wereDeployed) {
        panels.retract();
    }
}
```

The macro is a record: its `description` component satisfies the interface, and `reversed()` gives the undo order:

```java
public record MacroCommand(String description, List<Command> commands) implements Command {

    public MacroCommand {
        commands = List.copyOf(commands);
    }

    @Override
    public void execute() {
        commands.forEach(Command::execute);
    }

    @Override
    public void undo() {
        commands.reversed().forEach(Command::undo);
    }
}
```

The console keeps the history as a stack:

```java
public void run(Command command) {
    command.execute();
    history.push(command);
    screen.accept("Run:  " + command.description());
}

public void undoLast() {
    if (history.isEmpty()) {
        throw new IllegalStateException("Nothing to undo");
    }
    var command = history.pop();
    command.undo();
    screen.accept("Undo: " + command.description());
}
```

## In Kotlin

A command has two operations and often some state for undo, so it stays a plain interface rather than a `fun interface` or a lambda; a command with no undo could be one. Kotlin trims the rest: `description` is a property, `require` checks the burn, and the macro takes a `vararg` and walks it backwards with `asReversed()`, which doesn't copy the list:

```kotlin
class FireThrusters(private val thrusters: Thrusters, private val seconds: Int) : Command {
    init {
        require(seconds >= 1) { "A burn must last at least 1 s" }
    }

    override val description = "Fire thrusters for $seconds s"

    override fun execute() = thrusters.fire(seconds)

    override fun undo() = thrusters.fireReverse(seconds)
}

class MacroCommand(override val description: String, vararg commands: Command) : Command {
    private val commands = commands.toList()

    override fun execute() = commands.forEach { it.execute() }

    override fun undo() = commands.asReversed().forEach { it.undo() }
}
```

The console uses Kotlin's `ArrayDeque`, and `error` throws when the history is empty:

```kotlin
fun undoLast() {
    val command = history.removeLastOrNull() ?: error("Nothing to undo")
    command.undo()
    screen("Undo: ${command.description}")
}
```

## In Python

A plain function could stand in for `execute` alone, but undo needs a second method and often remembered state, so commands are small classes. `Command` is a `Protocol`: any class with a `description`, `execute` and `undo` fits, without inheriting from it:

```python
class Command(Protocol):
    description: str

    def execute(self) -> None: ...

    def undo(self) -> None: ...


class DeploySolarPanels:
    description = "Deploy solar panels"

    def __init__(self, panels: SolarPanels) -> None:
        self.panels = panels
        self.were_deployed = False

    def execute(self) -> None:
        self.were_deployed = self.panels.is_deployed
        self.panels.deploy()

    def undo(self) -> None:
        if not self.were_deployed:
            self.panels.retract()
```

The macro takes its steps as `*commands` and undoes them with `reversed`:

```python
class MacroCommand:
    def __init__(self, description: str, *commands: Command) -> None:
        self.description = description
        self.commands = commands

    def execute(self) -> None:
        for command in self.commands:
            command.execute()

    def undo(self) -> None:
        for command in reversed(self.commands):
            command.undo()
```

The console's history is a list used as a stack. Undoing with an empty history raises `RuntimeError`, Python's nearest match for Java's `IllegalStateException`.

## In the wild

- **Java:** `Runnable` and `Callable` handed to an `ExecutorService` to run later; `UndoableEdit` with `UndoManager` in `javax.swing.undo`; `Action` in Swing, shared by a menu item and a toolbar button.
- **Python:** the `command=` callback of a `tkinter` button; `Executor.submit(fn, *args)` in `concurrent.futures`.
