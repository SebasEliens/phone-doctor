# .agents

Vendor-neutral agent assets for this repo. Instructions live in the root `AGENTS.md`.

- `skills/<name>/SKILL.md`: reusable skills (Claude Code reads them via the `.claude/skills` symlink, Codex and Cursor read `.agents/skills` directly).
- `agents/<name>.md`: subagent definitions (markdown + frontmatter: name, description, tools).

Windows clones need `git config core.symlinks true` for the `.claude/*` links.
