import posixpath
import re
from pathlib import Path

LINK = re.compile(r"(\]\()([^)\s]+)(\))")


def on_page_markdown(markdown, page, config, files):
    repo_url = (config.get("repo_url") or "").rstrip("/")
    if not repo_url:
        return markdown
    root = Path(config["config_file_path"]).parent
    page_dir = posixpath.dirname(page.file.src_uri)

    def rewrite(match):
        target = match.group(2)
        if re.match(r"^[a-z]+:|^#|^/", target) or target.split("#")[0].endswith(".md"):
            return match.group(0)
        path = posixpath.normpath(posixpath.join(page_dir, target))
        local = root / path
        if not local.exists():
            return match.group(0)
        kind = "tree" if local.is_dir() else "blob"
        return f"{match.group(1)}{repo_url}/{kind}/main/{path}{match.group(3)}"

    return LINK.sub(rewrite, markdown)
