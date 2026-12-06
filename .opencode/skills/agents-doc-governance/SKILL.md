---
name: agents-doc-governance
description: Use when auditing, verifying, slimming, or updating AGENTS.md, agent.md, or any Docs/*_AGENTS.md (CONTENT/BLOCK/UNIT/EVENT_CUTSCENE/NET/UI/GRAPHICS/ASSET/DEBUG/DOC) against the actual Java codebase.
---

# Agent Standard Documents Governance Skill (`agents-doc-governance`)

This skill audits, verifies, slims, and updates the project's normative agent instruction documents (`AGENTS.md`, `agent.md`, and `Docs/*_AGENTS.md`) against the **actual compiled Java codebase** (`src/newhorizon/` and `Tools/`).

Its three goals are:

1. **Truthfulness**: Eliminate drift between documentation and Java source code.
2. **Conciseness**: Strip incremental history tags, dated changelogs, obsolete transition banners, and duplicated architecture tables that waste context tokens.
3. **Completeness**: Fill in newly implemented systems, packages, behaviors, registrations, or tool commands missing from the specs.

---

## 1. Target Documents & Authority Hierarchy

```text
AGENTS.md (and alias agent.md)          — Project-wide SOP + architecture (Highest Authority)
├── Docs/DSV4_AGENTS.md                 — Model-routed behavioral guard for DeepSeek/dsv4.1f
├── Docs/DOC_AGENTS.md                  — API doc freshness, source_hash, verify-* tools
├── Docs/CONTENT_AGENTS.md              — NH* registration, load order, tech tree, recipes
├── Docs/BLOCK_AGENTS.md                — Block / turret / factory / logistics rules
├── Docs/UNIT_AGENTS.md                 — UnitType, EntityRegister, probe, abilities
├── Docs/EVENT_CUTSCENE_AGENTS.md       — Raid / Intervention / SpecialEvent / cutscene
├── Docs/NET_AGENTS.md                  — NHCall, Packet, handleServer validation
├── Docs/UI_AGENTS.md                   — NHUI, NHSetting, dialogs, HUD
├── Docs/GRAPHICS_AGENTS.md             — Shaders, post-process, drawers, weather, FX
├── Docs/ASSET_AGENTS.md                — Sprites, bundles, sounds, maps, schematics
└── Docs/DEBUG_AGENTS.md                — Debug flags, logs, headless diagnostics
```

When executing this skill on any target document, **Java source code in `src/newhorizon/` and scripts in `Tools/` are the single source of truth**. If a document contradicts source, fix the document to match the code (unless the user explicitly states the code is a bug).

---

## 2. Standard 4-Step Governance Audit Workflow

### Step 1: Codebase Truth Verification (源码对账)

Cross-check every concrete identifier in the target `*AGENTS.md` against the workspace using `glob`, `grep`, and `read`:

| Target Doc | Mandatory Codebase Verification Points |
| :--- | :--- |
| **`AGENTS.md`** | 1. Top-level packages under `src/newhorizon/` (`content`, `expand`, `util`) and their subpackages.<br>2. `NewHorizon.loadContent()` exact call order.<br>3. `content/NH*` registration classes actually present on disk.<br>4. `content/blocks/*` and `content/units/*` aggregator names.<br>5. `EntityRegister.registerEntities()` registrations.<br>6. `NHCall` public methods and `expand/net/packet/*` classes.<br>7. Build commands in `build.gradle` (`compileJava`, `jar`, `deploy`, `debugDesktop`...). |
| **`Docs/CONTENT_AGENTS.md`** | 1. `NHContent` / `NHItems` / `NHLiquids` / `NHStatusEffects` / `NHParticleStreams` / `NHBullets` / `NHUnitTypes` / `NHBlocks` / `NHWeathers` / `NHPlanets` / `NHSectorPresents` / `NHTechTree` / `NHLogic` / `RecipeRegister` / `UnitRecipeRegister` all exist.<br>2. `NewHorizon.name()` and sprite naming convention.<br>3. `ThreatLevel` / `UnitProductionRecipe` actual methods. |
| **`Docs/BLOCK_AGENTS.md`** | 1. Subdirectories of `expand/block/` (ancient / commandable / consumer / defence / distribution / drawer / editor / environment / flood / inner / liquid / power / production / special / stream / turrets).<br>2. `content/blocks/*` class names.<br>3. `NHSetting` override keys in `overrideStatus()`. |
| **`Docs/UNIT_AGENTS.md`** | 1. `EntityRegister.put` registrations and class names.<br>2. `expand/units/{ability,ai,parts,probe,status,unitEntity,unitType}` contents.<br>3. `ProbeColonyManager` / `ProbeEntity` / probe packets.<br>4. `ActiveAbility` trigger path through `NHCall`. |
| **`Docs/EVENT_CUTSCENE_AGENTS.md`** | 1. `expand/game/*State` / `*Sync` / `Default*` classes.<br>2. `expand/logic/components`, `cutscene/*`, `wproc/*`, `wip/*` contents.<br>3. `NHDifficulty`, `NHUnitSorts`, `WorldTileData`, `MapMarker`, `MapObjectives` presence. |
| **`Docs/NET_AGENTS.md`** | 1. `NHCall` methods and their client/server branches.<br>2. Packet `write/read/handled/handleServer` patterns in `expand/net/packet/*`.<br>3. `NHRegister` packet registrations. |
| **`Docs/UI_AGENTS.md`** | 1. `NHUI` static fields / `init()` / `Core.app.post` usage.<br>2. `NHSetting` key constants and `allSettings` categories.<br>3. `util/ui/{dialog,display,frag}` contents and `TableFunc`. |
| **`Docs/GRAPHICS_AGENTS.md`** | 1. `NHShaders` / `NHPostProcess` / `FxPresets` / `FxBuilder` / `NHParticleStreams` existence and headless guards.<br>2. `expand/draw`, `expand/graphics`, `expand/weather`, `util/graphic` contents.<br>3. `assets/shaders/` file naming. |
| **`Docs/ASSET_AGENTS.md`** | 1. `assets/bundles/` language files actually present.<br>2. `assets/sprites/` category folders.<br>3. `assets/sounds/` / `assets/maps/` / `assets/schematics/` contents. |
| **`Docs/DOC_AGENTS.md`** | 1. Script names and parameters in `Tools/check-doc.ps1`, `Tools/update-source-hash.ps1`, `Tools/verify-*.ps1`, `Tools/docgen-run.ps1`, `Tools/docgen/doc-policy.json`. |

---

### Step 2: Strip Incremental Bloat (清理无用增量文本)

Apply these pruning rules to keep `*AGENTS.md` lean and high-signal:

1. **Remove Inline Decision/Issue Breadcrumbs**:
   - Strip `(DEC-0xxx)`, `(INC-0xx)`, `(RES-0xxx)`, `(2026-xx-xx 更新)` from normative rules and architecture tables. Those belong in `Docs/project/`.
2. **Replace Transitional Negatives with Present-Tense Facts**:
   - Bad: *"old `FooBlock` was removed in S4, do not use."*
   - Good: *"`FooBlock` is replaced by `BarBlock`."*
3. **Collapse Contradictory "Old vs New" Banners**:
   - Rewrite so current source truth is the primary body; archive obsolete rules to `Docs/archived/`.
4. **Deduplicate Across Files**:
   - `AGENTS.md` holds the project-wide summary and quick-reference tables; domain details live in `Docs/*_AGENTS.md`. Do not paste 200-line domain tables into root `AGENTS.md`.
5. **Archive Stripped Historical Notes**:
   - When removing substantial migration history from `*AGENTS.md`, append a concise summary to `Docs/archived/project/AgentsIncrementalHistory.md` so audit history is never lost.

---

### Step 3: Fill Missing Contracts (补齐缺失内容)

For any class, package, registration, behavior, setting, or tool command found in `src/newhorizon/` during Step 1 that is missing from the target `*AGENTS.md`:

- Add it to the appropriate directory map, architecture table, or checklist using the same concise style as neighboring entries.
- Explicitly update the "未完成 / 占位边界" section if a previously unfinished item has now landed in code.
- Keep the boot receipt lines intact (see Step 4).

---

### Step 4: Preserve Boot Receipts & Validate Format

1. **Boot Receipt Integrity (Never Remove)**:
   Every `*_AGENTS.md` must preserve its exact boot receipt line requirement:
   - `AGENTS.md`: `[Project Document Loaded]`
   - `Docs/DSV4_AGENTS.md`: `[DSV4 Model Guard Loaded]`
   - `Docs/DOC_AGENTS.md`: `[Doc Standard Document Loaded]`
   - `Docs/CONTENT_AGENTS.md`: `[Content Standard Document Loaded]`
   - `Docs/BLOCK_AGENTS.md`: `[Block Standard Document Loaded]`
   - `Docs/UNIT_AGENTS.md`: `[Unit Standard Document Loaded]`
   - `Docs/EVENT_CUTSCENE_AGENTS.md`: `[Event/Cutscene Standard Document Loaded]`
   - `Docs/NET_AGENTS.md`: `[Network Standard Document Loaded]`
   - `Docs/UI_AGENTS.md`: `[UI Standard Document Loaded]`
   - `Docs/GRAPHICS_AGENTS.md`: `[Graphics Standard Document Loaded]`
   - `Docs/ASSET_AGENTS.md`: `[Asset Standard Document Loaded]`
   - `Docs/DEBUG_AGENTS.md`: `[Debug Standard Document Loaded]`
2. **Front Matter & Verification**:
   - Ensure every `Docs/*_AGENTS.md` has valid YAML front matter (`type: standard`, `status: current`, `authority: normative`, `updated: YYYY-MM-DD`, valid `source_of_truth` paths that exist on disk).
   - Run:
     ```powershell
     powershell -ExecutionPolicy Bypass -File Tools/verify-doc-format.ps1
     powershell -ExecutionPolicy Bypass -File Tools/verify-arch-rules.ps1
     $env:GRADLE_USER_HOME = "E:\project\gradle"
     .\gradlew.bat compileJava
     ```
   - `Docs/` is local-only; do not add it to git or CI.
