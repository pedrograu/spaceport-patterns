# Spaceport Patterns

Companion notes on the classic object-oriented design patterns, told through one invented world: **Orbital Freight Co.** and its **Tycho Spaceport** on the Moon.

Each pattern gets a short, structured summary and a small runnable example. It is written for two kinds of readers:

- **People** who want to learn a pattern or refresh one quickly.
- **Agents** that need a reliable, consistent reference before applying a pattern in code.

> These notes follow the order and ideas of *Head First Design Patterns, 2nd Edition* (Eric Freeman & Elisabeth Robson, O'Reilly, 2020), which is well worth reading. All text, examples and diagrams here are original; nothing is copied from the book. This project is not affiliated with the authors or the publisher.

## How to read it

1. Start with [`world.md`](world.md) to meet the spaceport, its ships and its vocabulary.
2. Read the patterns in order: each one builds on the principles introduced before it.
3. Keep [`principles.md`](principles.md) at hand: it collects the design principles the patterns rely on.

Every pattern page follows the same sections, defined in [`pattern-template.md`](pattern-template.md).

## Patterns

| # | Chapter | Pattern | Spaceport example | Status |
|---|---|---|---|---|
| 1 | Intro to patterns | [Strategy](patterns/strategy/README.md) | Route planning: fastest, most fuel-efficient, safest | done |
| 2 | Keeping objects in the know | [Observer](patterns/observer/README.md) | Ship telemetry pushed to control-room displays | done |
| 3 | Decorating objects | [Decorator](patterns/decorator/README.md) | Shipment add-ons: insurance, cryo-storage, priority | done |
| 4 | Baking with OO goodness | [Factory Method](patterns/factory-method/README.md), [Abstract Factory](patterns/abstract-factory/README.md) | Mars and Europa shipyards building their own ships and module families | done |
| 5 | One of a kind objects | [Singleton](patterns/singleton/README.md) | The mission clock | done |
| 6 | Encapsulating invocation | [Command](patterns/command/README.md) | Mission-control commands with undo | done |
| 7 | Being adaptive | [Adapter](patterns/adapter/README.md), [Facade](patterns/facade/README.md) | A legacy probe protocol; a one-call launch sequence | done |
| 8 | Encapsulating algorithms | [Template Method](patterns/template-method/README.md) | The pre-flight checklist | done |
| 9 | Well-managed collections | [Iterator](patterns/iterator/README.md), [Composite](patterns/composite/README.md) | Cargo manifests; fleet → squadron → ship → modules | done |
| 10 | The state of things | [State](patterns/state/README.md) | Ship lifecycle: docked, launching, in orbit, landing | done |
| 11 | Controlling object access | [Proxy](patterns/proxy/README.md) | A distant probe behind a caching proxy | done |
| 12 | Patterns of patterns | [Model-View-Controller](patterns/mvc/README.md) | The mission-control fuel dashboard | done |
| 13 | Patterns in the real world | [Living with patterns](living-with-patterns.md) | Choosing a pattern, over-use, and anti-patterns | done |
| A | Leftover patterns | [Builder](patterns/builder/README.md), [Chain of Responsibility](patterns/chain-of-responsibility/README.md), [Bridge](patterns/bridge/README.md), [Flyweight](patterns/flyweight/README.md), [Interpreter](patterns/interpreter/README.md), [Mediator](patterns/mediator/README.md), [Memento](patterns/memento/README.md), [Prototype](patterns/prototype/README.md), [Visitor](patterns/visitor/README.md) | Ship specs, alert escalation, beacons, star-chart markers, alert rules, docking control, course snapshots, ship templates, cargo inspections | done |

## Layout

```
spaceport-patterns/
├── README.md              this index
├── world.md               the shared world: company, places, ships, vocabulary
├── principles.md          the design principles, and which patterns apply them
├── living-with-patterns.md choosing a pattern, over-use, anti-patterns and the full catalogue
├── pattern-template.md    the sections every pattern page follows
├── AGENTS.md              how agents should use and extend this repository
├── settings.gradle.kts    Gradle build: a Java and a Kotlin subproject per pattern
├── buildSrc/              shared build setup (Java 21, Kotlin, JUnit 5, AssertJ)
├── pyproject.toml         pytest setup for the Python examples
├── requirements.txt       Python tools: pytest and the website
├── mkdocs.yml             website configuration and navigation
├── docs-hooks/            website build hook that points code links at GitHub
├── scripts/check-demos.sh checks that each pattern's three demos print the same output
├── scripts/sync-principles.py builds the "Applied in" lines of principles.md from the pattern pages
├── .claude/skills/        the add-pattern skill for Claude Code
└── patterns/
    └── <pattern>/
        ├── README.md      the pattern page
        ├── java/          runnable Java example and its tests
        ├── kotlin/        runnable Kotlin example and its tests
        └── python/        runnable Python example and its tests
```

## Languages

Every pattern is implemented in **Java**, **Kotlin** and **Python**. All three are runnable, tested, and print the same demo output. The pattern page explains what each language changes about the pattern.

## Building

Java and Kotlin need a JDK (17 or newer) to start Gradle; the build fetches Java 21 if it isn't installed. Gradle itself comes with the wrapper. Python needs 3.12 or newer.

```
./gradlew build                          # compile and test Java and Kotlin
./gradlew :strategy-java:run             # run one pattern's Java demo
./gradlew :strategy-kotlin:run           # run one pattern's Kotlin demo

python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
.venv/bin/pytest                         # test every Python example

scripts/check-demos.sh                   # check the three demos of every pattern match
```

To run a Python demo, go to the pattern's `python/` folder and run `python -m <pattern>.demo`.

## Website

The pages are also published as a website with [MkDocs Material](https://squidfunk.github.io/mkdocs-material/). On every push to `main`, the GitHub Actions workflow in `.github/workflows/pages.yml` builds the site and publishes it to GitHub Pages.

To preview it locally, with the Python environment from the steps above:

```
.venv/bin/mkdocs serve
```

Then open http://127.0.0.1:8000. The site reloads as you edit the Markdown.

## Licence

- Code: [MIT](LICENSE)
- Text and diagrams: [CC BY 4.0](LICENSE-docs)
