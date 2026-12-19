# Interpreter

> **Intent:** Represent the rules of a small language as classes, one per grammar rule, so sentences in that language can be built as trees and evaluated.

## The problem

Mission control at Tycho raises an alert when a ship's telemetry looks wrong. The operators know which readings matter, but the alert rules were written by developers, as one `if` per rule in an `AlertRules` class:

```mermaid
classDiagram
    class AlertRules {
        +check(reading) List~String~
    }
    class TelemetryReading {
        +String ship
        +int fuelPercent
        +int hullKelvin
    }

    AlertRules --> TelemetryReading : reads
```

```java
class AlertRules {

    List<String> check(TelemetryReading reading) {
        var alerts = new ArrayList<String>();
        if (reading.fuelPercent() < 20 || reading.hullKelvin() > 1000) {
            alerts.add("Low fuel or hot hull");
        }
        if (reading.fuelPercent() < 50 && reading.hullKelvin() > 800) {
            alerts.add("Burning fuel while hot");
        }
        return alerts;
    }
}
```

Three problems followed:

1. **Every change is a release.** When the operators wanted the hull limit raised from 1000 K to 1100 K, they had to wait for a developer and a deploy.
2. **The rules are code, not data.** They can't be listed on a console, stored with a mission or reused for another ship.
3. **Every new kind of condition edits the same class.** A new reading or a new comparison means opening `AlertRules` again, next to every rule that already works.

This design breaks two principles:

- [Open-closed](../../principles.md#open-closed): adding or changing a rule, or a kind of condition, means editing a class that already works (problems 1 and 3).
- [Single responsibility](../../principles.md#single-responsibility): `AlertRules` both knows how conditions are evaluated and holds the operators' actual rules, which change for different reasons and at a different pace; the rules are trapped inside it (problem 2).

## The pattern

Define a tiny language for alert rules, such as `fuel < 20 or hull > 1000`, and give each rule of its grammar a class:

```
rule       := comparison (("and" | "or") comparison)*
comparison := variable ("<" | ">") number
variable   := "fuel" | "hull"
```

- **`Expression`** is the interface for conditions: `interpret(reading)` returns true or false. **`Value`** is the interface for numbers: `interpret(reading)` returns an integer.
- **`Fuel`**, **`Hull`** and **`Constant`** are the *terminal* expressions: they answer from the reading, or from the number they hold.
- **`LessThan`**, **`GreaterThan`**, **`And`** and **`Or`** are the *non-terminal* expressions: each holds two smaller expressions and combines their answers.
- **`RuleParser`** turns the text of a rule into a tree of these objects. **`TelemetryReading`** is the context every node reads from.

A rule is now text that operators write and store. Mission control parses it once and calls `interpret` on the root for each reading; each node asks its children and combines their answers. An invalid rule is rejected with a message that says what is wrong.

To stay small, the parser expects tokens separated by spaces and whole numbers, has no parentheses, and joins `and` and `or` strictly from left to right: `fuel < 20 or fuel > 90 and hull > 1000` means `(fuel < 20 or fuel > 90) and hull > 1000`.

## Structure

```mermaid
classDiagram
    class Expression {
        <<interface>>
        +interpret(reading) boolean
    }
    class Value {
        <<interface>>
        +interpret(reading) int
    }
    class Fuel
    class Hull
    class Constant {
        -int number
    }
    class LessThan
    class GreaterThan
    class And
    class Or
    class RuleParser {
        +parse(rule) Expression
    }
    class TelemetryReading {
        +String ship
        +int fuelPercent
        +int hullKelvin
    }

    Value <|.. Fuel
    Value <|.. Hull
    Value <|.. Constant
    Expression <|.. LessThan
    Expression <|.. GreaterThan
    Expression <|.. And
    Expression <|.. Or
    LessThan o-- Value : left, right
    GreaterThan o-- Value : left, right
    And o-- Expression : left, right
    Or o-- Expression : left, right
    RuleParser ..> Expression : builds
    Expression ..> TelemetryReading : reads
```

| Role | In this example |
|---|---|
| Abstract expression | `Expression` for conditions, `Value` for numbers |
| Terminal expressions | `Fuel`, `Hull`, `Constant` |
| Non-terminal expressions | `LessThan`, `GreaterThan`, `And`, `Or` |
| Context | `TelemetryReading` |
| Client | `RuleParser`, which builds the tree, and mission control (the demo), which interprets it |

### What changed

| Before | After |
|---|---|
| Each rule is an `if` in `AlertRules` | Each rule is text, parsed into a tree of expressions |
| Changing a rule needs a release | Operators edit the text |
| Rules can't be listed or stored | Rules are data: kept, listed and reused like any string |
| A new kind of condition edits `AlertRules` | A new kind of condition is one new class and one parser case |

## When to use it

- Users need to write simple rules, filters or queries themselves, without a release.
- The language is small and stable: a handful of grammar rules that fit in a few classes.
- The same sentence is evaluated many times against different inputs, such as each new reading.

## When not to use it

- The grammar is large or keeps growing. One class per rule soon becomes dozens, and a hand-written parser gets hard to keep right. Use a parser generator such as ANTLR, or an existing expression language such as Spring Expression Language or CEL, instead.
- Speed matters. Walking a tree of objects for each evaluation is slower than compiled code.
- The rules only ever change with a release anyway: a plain `if` is simpler.

## Often confused with

- **Composite** is the structure an interpreter uses: `And` and `Or` hold children behind the same interface as the leaves. Composite is only about treating parts and wholes alike; Interpreter adds a grammar the tree stands for and gives each node a meaning.
- **Visitor** moves operations out of the tree. When the same tree needs many operations, such as evaluating, printing and checking, putting all of them on every node class gets heavy, and a visitor collects each operation in one place. Interpreter keeps its one operation, `interpret`, in the nodes.

## Principles applied

- [Open-closed](../../principles.md#open-closed): a new rule is text, not a change to code; a new kind of condition is a new expression class, and the existing ones stay untouched.
- [Single responsibility](../../principles.md#single-responsibility): each grammar rule has its own class, and the operators' rules live as data, apart from the code that evaluates them.

## Example

All three languages run the same demo. Mission control stores two alert rules as text and parses them. The courier Swift sends three readings, and each is checked against both rules. Finally an operator saves a rule with a dangling `and`, and the parser rejects it.

```
Rule 1: fuel < 20 or hull > 1000
Rule 2: fuel < 50 and hull > 800
Swift, fuel 82%, hull 640 K -> no alert
Swift, fuel 45%, hull 900 K -> rule 2
Swift, fuel 15%, hull 700 K -> rule 1
Rejected "fuel < 20 and": Expected a variable after 'and'
```

| Language | Code | Run the demo |
|---|---|---|
| Java | [`java/`](java) | `./gradlew :interpreter-java:run` |
| Kotlin | [`kotlin/`](kotlin) | `./gradlew :interpreter-kotlin:run` |
| Python | [`python/`](python) | `cd patterns/interpreter/python && python -m interpreter.demo` |

## In Java

The abstract expression is a single method:

```java
@FunctionalInterface
public interface Expression {

    boolean interpret(TelemetryReading reading);
}
```

A terminal expression answers from the reading:

```java
public record Fuel() implements Value {

    @Override
    public int interpret(TelemetryReading reading) {
        return reading.fuelPercent();
    }
}
```

A non-terminal expression asks its children and combines their answers:

```java
public record Or(Expression left, Expression right) implements Expression {

    @Override
    public boolean interpret(TelemetryReading reading) {
        return left.interpret(reading) || right.interpret(reading);
    }
}
```

The parser follows the grammar: a comparison, then any number of `and` or `or` followed by another comparison, each one wrapping the tree built so far:

```java
public Expression parse(String rule) {
    var tokens = new Tokens(rule);
    var expression = comparison(tokens);
    while (tokens.hasNext()) {
        var connective = tokens.next("'and' or 'or'");
        expression = switch (connective) {
            case "and" -> new And(expression, comparison(tokens));
            case "or" -> new Or(expression, comparison(tokens));
            default -> throw new IllegalArgumentException("Expected 'and' or 'or' but found '" + connective + "'");
        };
    }
    return expression;
}
```

Every expression is a record, so two trees with the same shape are equal. The parser tests compare the parsed tree with one built by hand.

## In Kotlin

The pattern is the same. Each expression is a short `data class`, the two variables become `data object`s because they hold no state, and infix functions let code build a tree the way a rule reads:

```kotlin
data class And(val left: Expression, val right: Expression) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) && right.interpret(reading)
}

data class Or(val left: Expression, val right: Expression) : Expression {
    override fun interpret(reading: TelemetryReading) = left.interpret(reading) || right.interpret(reading)
}

infix fun Expression.and(other: Expression) = And(this, other)

infix fun Expression.or(other: Expression) = Or(this, other)
```

The parser uses them, and `when` binds the token it checks:

```kotlin
fun parse(rule: String): Expression {
    val tokens = Tokens(rule)
    var expression = comparison(tokens)
    while (tokens.hasNext()) {
        expression = when (val connective = tokens.next("'and' or 'or'")) {
            "and" -> expression and comparison(tokens)
            "or" -> expression or comparison(tokens)
            else -> throw IllegalArgumentException("Expected 'and' or 'or' but found '$connective'")
        }
    }
    return expression
}
```

## In Python

`Expression` and `Value` are `Protocol`s, so each node matches them by shape. Frozen dataclasses give every node equality and immutability without extra code:

```python
class Expression(Protocol):
    def interpret(self, reading: TelemetryReading) -> bool: ...
```

```python
@dataclass(frozen=True)
class LessThan:
    left: Value
    right: Value

    def interpret(self, reading: TelemetryReading) -> bool:
        return self.left.interpret(reading) < self.right.interpret(reading)
```

The parser uses `match`, and a capture pattern names the unexpected token:

```python
def parse(self, rule: str) -> Expression:
    tokens = _Tokens(rule)
    expression = self._comparison(tokens)
    while tokens.has_next():
        match tokens.next("'and' or 'or'"):
            case "and":
                expression = And(expression, self._comparison(tokens))
            case "or":
                expression = Or(expression, self._comparison(tokens))
            case connective:
                raise ValueError(f"Expected 'and' or 'or' but found '{connective}'")
    return expression
```

## In the wild

- **Java:** `java.util.regex.Pattern`, which compiles a regular expression into a chain of internal node objects that each match their own part of the input.
- **Spring:** Spring Expression Language, whose parser builds a tree of nodes such as `OpAnd` and `OpLT` that each evaluate themselves.
- **Jakarta EE:** Tomcat's Expression Language engine, with node classes such as `AstAnd` and `AstLessThan`.
