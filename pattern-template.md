# Pattern page template

Every `patterns/<pattern>/README.md` uses these sections, in this order. Keep the headings exactly as written so people and agents can find the same information in the same place.

```markdown
# <Pattern name>

> **Intent:** one sentence defining the pattern: what you build and what you gain.

## The problem
A short spaceport story that shows the pain before the pattern, then:
- a Mermaid class diagram of the design before the pattern,
- a short snippet of the code that hurts (page only, not in src/),
- a numbered list of what goes wrong,
- the principles this design breaks, one line each, pointing back to the numbered problems.

## The pattern
How the pattern solves it, in plain words.

## Structure
A Mermaid class diagram of the design after the pattern, a table mapping
each pattern role to its class, and a "What changed" table from before to after.

## When to use it
Signals that the pattern fits.

## When not to use it
Costs, and simpler alternatives.

## Often confused with
Similar patterns and how to tell them apart.

## Principles applied
The one or two principles the pattern fixes, one line each, linked to principles.md.

## Example
The shared demo scenario, its expected output, and a table linking each
language's folder and the command to run its demo.

## In Java
The key Java snippets, taken from java/.

## In Kotlin
What the language changes about the pattern, with snippets taken from kotlin/.

## In Python
What the language changes about the pattern, with snippets taken from python/.

## In the wild
Where the pattern appears in the JDK, popular frameworks or the standard libraries.
```
