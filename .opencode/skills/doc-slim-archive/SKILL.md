---
name: doc-slim-archive
description: Use when slimming incremental documents, cleaning up project ledgers (Docs/project/*.md), or archiving completed/superseded plans, designs, issues, and API docs into Docs/archived/ to reduce AI context bloat.
---

# Incremental Document Slimming & Archiving Skill (`doc-slim-archive`)

This skill governs how to slim down frequently read incremental documents (`Docs/project/*.md`, `Docs/plans/*.md`) and archive closed, completed, or superseded documents / entries into `Docs/archived/**` so normal coding sessions do not waste context tokens on historical noise.

> `Docs/` is a local-only doc library (`.gitignore`). Archiving is a local operation; do not add `Docs/` to git or CI.

---

## 1. Core Principles & Context Isolation Contract

1. **Archive Isolation Rule**:
   - Everything under `Docs/archived/**` and `Docs/history/**` is **cold storage**.
   - Normal coding sessions **must never proactively read** files in these directories. They are only read or written when executing this skill or when the user explicitly asks for historical auditing.
2. **State Over Diary**:
   - Active documents must only describe **current truth, active scope, and remaining blockers**.
   - Never leave multi-paragraph chronological diaries (`2026-09-11 progress...`, `2026-09-14 update...`, `previously blocked by X, now resolved`) inside active ledgers or plans.
3. **Mirrored Archive Structure**:
   - Always archive into the mirrored path under `Docs/archived/`:
     - `Docs/plans/<File>.md` → `Docs/archived/plans/<File>.md`
     - `Docs/architecture/<File>.md` → `Docs/archived/architecture/<File>.md`
     - `Docs/API/<Type>.md` → `Docs/archived/API/<Type>.md`
     - `Docs/project/<Ledger>.md` (extracted entries) → `Docs/archived/project/<ArchiveFile>.md`

---

## 2. Workflow A — Slimming Incremental Ledgers (`Docs/project/*.md`)

Target files: `incoming-todo.md`, `known-issues.md`, `decisions.md`, `resolved.md`.

### Step 1: Extract Closed / Completed / Superseded Entries

1. **`incoming-todo.md`**:
   - Find any `INC-###` entry whose status is `已完成` / `已取代` / `DISCARDED`, or whose work is already logged in `resolved.md`.
   - Remove the full `### INC-###` section from `incoming-todo.md`.
   - Ensure a 1-line summary exists in `resolved.md` (or `Docs/archived/project/`).
2. **`known-issues.md`**:
   - Keep **only unresolved** issues in the active file.
   - Move resolved issue details or incremental fix summaries to `Docs/archived/project/KnownIssuesResolvedSummaries.md` and log the closure in `resolved.md`.
3. **`resolved.md`**:
   - When `resolved.md` grows beyond ~150 lines, move older `RES-####` batches into `Docs/archived/project/ResolvedHistory.md`, keeping only the most recent ~30–50 entries and a pointer to the archive file.

### Step 2: Compress Remaining Active Entries

For every active `INC-###`, `ISSUE-####`, or `DEC-###` that remains open:

- **Delete**: dated step-by-step progress logs, struck-through resolved blockers, and lengthy implementation retrospectives.
- **Keep only 4 concise bullets**:
  - `状态`：进行中 / 队列中（一句话说明当前所处切入点）
  - `目标 / 剩余范围`：只写**还没做完**的子项
  - `相关文件`：核心路径（最多 3–5 个入口或目录通配）
  - `阻塞 / 前置`：仅列**当前仍未解除**的阻塞（无阻塞写 `无`）

### Step 3: Line Budget Targets for Active Ledgers

- `incoming-todo.md`: target **≤ 250 lines**
- `known-issues.md`: target **≤ 150 lines** (open issues only)
- `decisions.md`: target **≤ 150 lines** (open / current decisions only)

---

## 3. Workflow B — Archiving Completed or Superseded Documents (`Docs/plans/`, `Docs/design/`, `Docs/API/`)

### Step 1: Identify Candidates

A document in `Docs/plans/`, `Docs/design/`, `Docs/performance/`, or `Docs/architecture/` must be archived when:

- Its front matter `status` is `completed`, `superseded`, `archived`, or `deprecated`; OR
- All milestones / phases in the plan have been implemented and verified in `src/newhorizon/` (and the current architecture contract is already captured in `AGENTS.md`, `Docs/architecture/`, or `Docs/API/`).

### Step 2: Update YAML Front Matter Before Moving

Ensure the document has valid YAML front matter per `Docs/standards/documentation.md`:

```yaml
status: archived          # or superseded (if replaced by a newer plan/architecture doc)
authority: historical
updated: YYYY-MM-DD       # today's ISO date
supersedes: null
superseded_by: <path or null>
```

### Step 3: Move & Update References

1. Move the file to `Docs/archived/<subdir>/<File>.md` (and delete the original in `Docs/<subdir>/`).
2. Add a 1-row entry in `Docs/archived/README.md` under the matching section.
3. Remove or mark the entry as archived in the source index (e.g., `Docs/plans/README.md`).
4. Search active docs (`grep` in `Docs/` excluding `Docs/archived/` and `Docs/history/`) for the old path `Docs/<subdir>/<File>.md` and update links to `Docs/archived/<subdir>/<File>.md`.

---

## 4. Verification Checklist

Before completing a `doc-slim-archive` run:

1. Run `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-format.ps1 <modified-docs>` to ensure front matter remains valid.
2. Run `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -Scope all` to confirm no active doc references a missing source.
3. Run `powershell -ExecutionPolicy Bypass -File Tools/verify-arch-rules.ps1`.
4. Report the before / after line counts of slimmed files and the list of newly archived files under `Docs/archived/`.
