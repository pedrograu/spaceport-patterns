---
name: add-pattern
description: Add a design pattern to Spaceport Patterns end to end - design it in the spaceport world, implement it in Java, Kotlin and Python with tests and identical demos, write its page from the template, register it everywhere and verify. Use when asked to add, write or do a pattern or a chapter ("add Observer", "do chapter 3", "next pattern").
---

# Add a pattern

The rules (tone, conventions, test style) live in `AGENTS.md`. This skill is the procedure. Follow the steps in order and do not skip the design checkpoint.

## 1. Pick the pattern

- If the user names a pattern or chapter, use it. If they say "next", take the first `planned` row in the README table.
- A chapter with two patterns (Adapter + Facade, Iterator + Composite, Factory Method + Abstract Factory) gets one folder and one page per pattern. Ask whether to do both now or one at a time.
- Folder name: kebab-case pattern name (`template-method`). Derived names:
  - Gradle projects: `:template-method-java`, `:template-method-kotlin`
  - Java and Kotlin package: `spaceport.patterns.templatemethod`
  - Python package: `template_method`

## 2. Read before designing

- `pattern-template.md`: the sections and their order.
- `world.md`: the vocabulary; reuse it.
- `principles.md`: to name the principles the "before" design breaks.
- `AGENTS.md`: the rules.
- `patterns/strategy/`: the reference for depth, tone and code size.
- The README table row for this pattern: its planned spaceport example.

## 3. Design, then stop for approval

Present a short design to the user and **wait for their approval before writing any files**:

- **Intent:** the one sentence for the top of the page.
- **Scenario:** the spaceport story, in two or three lines.
- **Before:** the classes of the naive design, and its two to four numbered problems.
- **Broken principles:** one or two, each tied to the numbered problems.
- **After:** the classes and their pattern roles.
- **Demo:** the steps the demo runs, and its exact expected output.
- **New world terms**, if any.

Keep the example small enough to read in about two minutes. If the user changes the design, update it and confirm again.

## 4. Implement

Build Java first, then Kotlin, then Python. Each language is idiomatic but implements the same design, passes the same scenarios and prints exactly the same demo output.

- `patterns/<name>/java/`: `build.gradle.kts` applying `java-pattern`, with `mainClass` set to the `*Demo` class; code under `src/main/java`, tests under `src/test/java`.
- `patterns/<name>/kotlin/`: `build.gradle.kts` applying `kotlin-pattern`, with `mainClass` set to `<Name>DemoKt`; code under `src/main/kotlin`, tests under `src/test/kotlin`.
- `patterns/<name>/python/`: package `<package>/` with an empty `__init__.py` and `demo.py`; tests in `tests/`, with fixtures in `tests/conftest.py`.
- If the pattern swaps implementations behind a shared type, add a contract test in every language.

## 5. Write the page

Create `patterns/<name>/README.md` from `pattern-template.md`, using the approved design.

- Copy code snippets from the real files; never write a snippet that differs from the code.
- "In Kotlin" and "In Python" open by saying what the language changes about the pattern.
- The "before" snippet lives only on the page, not in the code folders.

## 6. Register

- `settings.gradle.kts`: add the name to the `patterns` list.
- `pyproject.toml`: add `patterns/<name>/python` to `pythonpath`.
- `mkdocs.yml`: add the page under `Patterns` in `nav`, in the book's order.
- `README.md`: link the pattern in the table and set its status to `done`.
- `principles.md`: run `python3 scripts/sync-principles.py`. It rebuilds every "Applied in" line from the pages' "Principles applied" sections; never edit those lines by hand.
- `world.md`: add any new terms.

## 7. Verify

Run all of these and fix anything that fails:

```
./gradlew build
.venv/bin/pytest
scripts/check-demos.sh <name>
python3 scripts/sync-principles.py --check
.venv/bin/mkdocs build --strict
```

## 8. Self-review

Check the finished work against this list before reporting:

- [ ] Sections in template order, with the labelled **Intent:** line first.
- [ ] The problem has a before diagram, a before snippet, numbered problems and the broken principles.
- [ ] Structure has the after diagram, the roles table and "What changed".
- [ ] "Principles applied" lists only one or two principles, one line each.
- [ ] The page is short and to the point; no extra tables or detail.
- [ ] No text, examples or diagrams copied from any book.
- [ ] No comments in code, in any language.
- [ ] Tests follow the conventions in `AGENTS.md`.
- [ ] All checks in step 7 pass.

Then report to the user: what was added, the check results, and anything you were unsure about.
