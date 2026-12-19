# Notes for agents

## Using this repository as a reference

- Each pattern lives in `patterns/<pattern>/`. Its `README.md` follows [`pattern-template.md`](pattern-template.md), so the same information is always under the same heading.
- Each pattern is implemented in `java/`, `kotlin/` and `python/` inside its folder. All three run the same demo scenario and their tests show the expected behaviour.
- Domain names come from [`world.md`](world.md).

## Adding or changing a pattern

In Claude Code, use the `add-pattern` skill (`.claude/skills/add-pattern/`): it walks through these rules step by step.

- Follow the template exactly; do not add, rename or reorder sections.
- Use only the vocabulary in `world.md`. Add new terms there first.
- Keep pages short and to the point. Prefer one clear sentence over extra tables or detail; a reader should never get lost.
- In "Principles applied", list only the one or two principles the pattern fixes, each as a bullet starting with its link. Then run `python3 scripts/sync-principles.py`: the "Applied in" lines in `principles.md` are generated from those bullets, never edited by hand.
- When a pattern swaps implementations behind a shared type, add a contract test that runs every implementation through the same checks.
- Write all text and examples from scratch. Never copy text, examples or diagrams from any book.
- No comments in code, in any language.
- Java 21, Kotlin, JUnit 5 and AssertJ; Python 3.12 with pytest.
- All three languages print exactly the same demo output. Java: a `*Demo` class; Kotlin: a `main` in `*Demo.kt`; Python: `<pattern>/demo.py`, run with `python -m <pattern>.demo` from the `python/` folder.
- The Python package is named after the pattern, so packages never clash.
- Tests: the object under test is `underTest` (`under_test` in Python); one behaviour per test; grouped by scenario (`@Nested` classes, or test classes in Python); fixtures named `anyX()` / `aX()` (`any_x` / `a_x` pytest fixtures in `conftest.py`).
- Every example must pass `./gradlew build` and `pytest`, and `scripts/check-demos.sh` must confirm the three demos print the same output.
- Register the pattern in the `patterns` list in `settings.gradle.kts` (its `java/` and `kotlin/` build files apply the `java-pattern` and `kotlin-pattern` plugins), add its `python/` folder to `pythonpath` in `pyproject.toml`, and update the status in the README table.
- Add the page to `nav` in `mkdocs.yml`, and check that `mkdocs build --strict` passes.
- Use [`patterns/strategy`](patterns/strategy) as the reference for layout and tone.
