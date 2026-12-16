#!/usr/bin/env python3
"""Generate GitHub Release notes for a version tag.

Combines:
  1. Curated notes from CHANGELOG.md (if a matching `## [X.Y.Z]` section exists), and
  2. All first-parent commits since the previous version tag — covering BOTH merged
     pull requests AND direct commits pushed to main without a PR.
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
from pathlib import Path

REPO_URL = "https://github.com/aia-uclouvain/maxicp"
CHANGELOG_PATH = Path("CHANGELOG.md")


def git(*args: str) -> str:
    return subprocess.check_output(["git", *args], text=True).strip()


def find_previous_tag(current_tag: str) -> str | None:
    tags = [t for t in git("tag", "--sort=-v:refname").splitlines() if t.startswith("v")]
    if current_tag not in tags:
        return tags[0] if tags else None
    idx = tags.index(current_tag)
    return tags[idx + 1] if idx + 1 < len(tags) else None


def extract_changelog_section(version: str) -> str | None:
    if not CHANGELOG_PATH.exists():
        return None
    text = CHANGELOG_PATH.read_text(encoding="utf-8")
    pattern = re.compile(
        rf"^## \[{re.escape(version)}\][^\n]*\n(.*?)(?=^## \[|\Z)",
        re.MULTILINE | re.DOTALL,
    )
    match = pattern.search(text)
    return match.group(1).strip() if match else None


def collect_changes(prev_tag: str | None, current_tag: str, version: str) -> tuple[list[str], list[str]]:
    rev_range = f"{prev_tag}..{current_tag}" if prev_tag else current_tag
    # Record separator \x1e, field separator \x1f so commit bodies stay intact
    raw = git("log", "--first-parent", "--pretty=format:%h%x1f%s%x1f%b%x1e", rev_range)

    prs: list[str] = []
    direct_commits: list[str] = []
    release_msg = f"Release {version}"

    for entry in raw.split("\x1e"):
        entry = entry.strip()
        if not entry:
            continue
        parts = entry.split("\x1f", 2)
        if len(parts) < 2:
            continue
        short_sha = parts[0].strip()
        subject = parts[1].strip()
        body = parts[2].strip() if len(parts) > 2 else ""

        if subject == release_msg or subject.startswith("Merge branch ") or subject.startswith("Merge remote-tracking branch "):
            continue

        merge_pr = re.match(r"^Merge pull request #(\d+) from .+", subject)
        squash_pr = re.search(r"\(#(\d+)\)$", subject)

        if merge_pr:
            pr_num = merge_pr.group(1)
            first_body_line = next((ln.strip() for ln in body.splitlines() if ln.strip()), subject)
            prs.append(f"- {first_body_line} (#{pr_num})")
        elif squash_pr:
            prs.append(f"- {subject}")
        else:
            direct_commits.append(f"- {subject} ({short_sha})")

    return prs, direct_commits


def build_notes(tag: str, prev_tag: str | None) -> str:
    version = tag.lstrip("v")
    curated = extract_changelog_section(version)
    prs, direct_commits = collect_changes(prev_tag, tag, version)

    sections: list[str] = []
    if curated:
        sections.append(curated)

    auto_parts: list[str] = []
    if prs:
        auto_parts.append("### Pull Requests\n" + "\n".join(prs))
    if direct_commits:
        auto_parts.append("### Direct Commits\n" + "\n".join(direct_commits))

    if auto_parts:
        auto_block = "\n\n".join(auto_parts)
        if curated:
            label = f"All pull requests and direct commits ({prev_tag}...{tag})" if prev_tag else f"All pull requests and direct commits ({tag})"
            sections.append(f"<details>\n<summary>{label}</summary>\n\n{auto_block}\n\n</details>")
        else:
            sections.append(auto_block)

    if prev_tag:
        sections.append(f"**Full Changelog**: {REPO_URL}/compare/{prev_tag}...{tag}")

    return "\n\n".join(sections).strip() + "\n"


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate release notes for a git tag.")
    parser.add_argument("--tag", required=True, help="Release tag (e.g. v1.0.1)")
    parser.add_argument("--prev-tag", default=None, help="Previous release tag (auto-detected if omitted)")
    parser.add_argument("--output", default=None, help="Output file path (prints to stdout if omitted)")
    args = parser.parse_args()

    prev_tag = args.prev_tag or find_previous_tag(args.tag)
    notes = build_notes(args.tag, prev_tag)

    if args.output:
        Path(args.output).write_text(notes, encoding="utf-8")
    else:
        sys.stdout.write(notes)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
