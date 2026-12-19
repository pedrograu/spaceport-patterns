import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PRINCIPLES = ROOT / "principles.md"
MKDOCS = ROOT / "mkdocs.yml"
CLAIM = re.compile(r"^- \[[^\]]+\]\(\.\./\.\./principles\.md#([a-z0-9-]+)\)")
NAV_ENTRY = re.compile(r"^\s+- (.+): (patterns/[^/]+/README\.md)\s*$")


def slug(heading: str) -> str:
    text = re.sub(r"[^\w\s-]", "", heading.strip().lower())
    return re.sub(r"\s+", "-", text)


def patterns_in_book_order() -> list[tuple[str, str]]:
    return [
        (m.group(1), m.group(2))
        for line in MKDOCS.read_text().splitlines()
        if (m := NAV_ENTRY.match(line))
    ]


def claimed_principles(page: Path) -> list[str]:
    section = re.search(r"(?ms)^## Principles applied\n(.*?)(?=^## |\Z)", page.read_text())
    if not section:
        return []
    return [m.group(1) for line in section.group(1).splitlines() if (m := CLAIM.match(line))]


def applied_in() -> dict[str, list[str]]:
    result: dict[str, list[str]] = {}
    for name, path in patterns_in_book_order():
        for anchor in claimed_principles(ROOT / path):
            result.setdefault(anchor, []).append(f"[{name}]({path}#principles-applied)")
    return result


def render(text: str, claims: dict[str, list[str]]) -> str:
    sections = re.split(r"(?m)^(?=##+ )", text)
    rendered = [sections[0]]
    for section in sections[1:]:
        if not section.startswith("### "):
            rendered.append(section)
            continue
        anchor = slug(section.splitlines()[0][4:])
        links = claims.get(anchor)
        line = "**Applied in:** " + (", ".join(links) + "." if links else "no pattern page yet.")
        body = re.sub(r"(?m)^\*\*Applied in:\*\*.*\n?", "", section).rstrip("\n")
        rendered.append(f"{body}\n\n{line}\n\n")
    return "".join(rendered).rstrip("\n") + "\n"


def main() -> int:
    current = PRINCIPLES.read_text()
    claims = applied_in()
    unknown = set(claims) - {slug(h) for h in re.findall(r"(?m)^### (.+)$", current)}
    if unknown:
        print(f"Pages link to unknown principles: {', '.join(sorted(unknown))}")
        return 1
    expected = render(current, claims)
    if "--check" in sys.argv:
        if expected != current:
            print("principles.md is out of date: run scripts/sync-principles.py")
            return 1
        print("principles.md matches the pattern pages")
        return 0
    PRINCIPLES.write_text(expected)
    print("principles.md updated from the pattern pages")
    return 0


if __name__ == "__main__":
    sys.exit(main())
