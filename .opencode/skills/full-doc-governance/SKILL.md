---
name: full-doc-governance
description: Use ONLY when the user explicitly requests a full New Horizon documentation governance pass (文档全量治理 / 文档漂移审计): reconcile Docs/AGENTS/API/ledgers with code, run the local gates, and update the audit baseline. Not for routine tasks; default workflows only maintain their own docs.
---

# Full Documentation Governance（全量文档治理）

> 触发条件：仅当用户明确要求“全量处理文档 / 全量文档治理 / 文档漂移审计”时使用；日常任务默认只处理本次改动相关文档。
> 适用：用户指定的 DOC milestone 之后，或明确要求全库清账时。
> 目标：把“文档声称 ≠ 代码现实”一次性清账，并留下可复用的治理基线。
> `Docs/` 是本地文档库（`.gitignore`），本技能不涉及提交、CI 或远端同步。

## 0. 启动与前置条件（Gate）

1. 读 `AGENTS.md`；若模型为 DeepSeek 系列，读 `Docs/DSV4_AGENTS.md` 并按回执 / 熔断规则执行。
2. 读 `Docs/DOC_AGENTS.md`（含 §7 全量治理基线）。
3. 确认前置已满足，否则先停下并报告：
   - 源码已可编译：`.\gradlew.bat compileJava` 返回 `0`；`compileJava != 0` 时**禁止开始或收尾**全量治理；
   - `git status` 干净，或用户声明本轮快照范围；
   - 没有其他 Agent 正在并发修改 `src/newhorizon/**`（否则 hash 会抖动）。
4. 全量治理是**单写者**任务：同一时间只允许一个 Agent 改文档。不要在源码 WIP 期间强行开始。

## 0.5 最小可行与反过度工程化（Guardrail）

- 优先复用现有 `front matter` / `source_hash` / `check-doc` / 台账 / 本 skill；**不要**新建第二套文档系统、索引生成器或批量字段迁移。
- Tier B 抽检按时限执行（每模块 ≥2 篇或 15 分钟封顶），不要为“全覆盖”读完全部文档。
- 计数类事实带 `(as of YYYY-MM-DD)` 或指向生成物；不要手抄第二份常量。
- 发现冲突先登记 `Docs/project/doc-drift-inbox.md`；能 5 分钟修完的直接修并销账，不做“以后再说”的长清单。
- 并发源码 WIP 时停止追 hash；等冻结后再刷，避免把抖动当回归。

## 1. 读取基线（Baseline）

从 `Docs/DOC_AGENTS.md` §7 读取：

- `last_full_audit`：上次全量治理完成日期；
- `baseline_ref`：上次 git doc milestone（tag 或 commit，可选）；
- `scope` / `known_exceptions`。

用 git 圈定“本轮新增变更”，但**硬门禁始终全量扫描**：

```powershell
git tag --list "doc-audit/*"
git diff --name-only <baseline_ref>..HEAD -- src Docs Tools AGENTS.md
```

> Milestone 只用于**圈定新增漂移的复审重点**，不能替代 `verify-doc-freshness` 的全量扫描。旧文档也可能因新代码而漂移。

## 2. P0 — 工具链与门禁引用

```powershell
Select-String -Path "Docs\**\*.md","AGENTS.md","Tools\*.ps1" -Pattern "verify-all\.ps1|focus-.*\.ps1|check-doc\.ps1" |
  Where-Object { $_.Path -notmatch '\\Docs\\(archived|history)\\' }
```

- 目标：不存在指向已退役脚本的可执行 `.ps1` 引用。
- 同步 `Tools/README.md` 与实际脚本一致。
- 已退役脚本只允许出现在“退役清单”里。

## 3. P1 — AGENTS 与专项规范

对 `AGENTS.md` 与 `Docs/*_AGENTS.md` 逐项核对：

- `NewHorizon.loadContent()` 顺序；
- 内容注册入口、方块 / 单位聚合类名；
- `EntityRegister` 注册表；
- `NHCall` / Packet 安全校验；
- `ThreatLevel` / `UnitProductionRecipe` 价值体系；
- 存档 / 网络字段兼容；
- 资源命名 / bundle 键；
- 调试开关与无头端路径。

原则：**代码领先文档**；不要为了文档成立去改代码。代码违反规范的，登记为技术债或例外，不粉饰。

## 4. P2 — API 文档（source_hash）

1. 先全量跑：
   ```powershell
   powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1
   powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 pending
   ```
2. 对每个 `STALE` / `MISSING`：
   - `check-doc.ps1 <doc>` 确认退出码；
   - 读代码，判断是“仅 hash 过期”还是“叙事过期”；
   - 叙事过期 → 改正文；仅 hash → 不手填；
   - `Tools/update-source-hash.ps1 <doc>`；
   - `Tools/check-doc.ps1 <doc>` 必须 `0`。
3. 新增公开类型必须建档：`Tools/docgen-run.ps1 new <java|Type>` → 补叙述 → 刷 hash。
4. 内部类型不需要 API 档；不要为 `private` / 包级私有类型建公开档。
5. 孤儿档（类型已删）移入 `Docs/archived/API/`，更新仍存活的引用。

## 5. P3 — architecture / design / plans

- 入口：`Docs/architecture/*`、`Docs/design/*`、`Docs/performance/*`、`Docs/plans/*`。
- 对照当前代码改写包名、加载顺序、数据流、已完成 / 未完成边界。
- 过期计划：加一行状态（`superseded` / “部分完成”）或标 `status: superseded`；**不要逐条重写历史计划**。
- 历史设计：标历史 / 归档，不假装仍适用。

## 6. P4 — 台账

`Docs/project/`：

- `doc-drift-inbox.md`：先清开放条目（P0/P1 优先）；本轮新发现的文档-代码冲突当场登记；报告开放数量；`verified` 后从开放表移除并写入 `resolved.md`；
- `incoming-todo.md` / `resolved.md`：更正被实测推翻的完成声明，保留日期与审计链接；
- `known-issues.md`：失败用例、幽灵类型、重复条目入账 / 去重；
- `decisions.md`：历史决策保留原文 + “已退役 / 已修订”注记；
- 计划与台账状态不得互相矛盾。

## 7. P5 — 文档卫生

- **U+FFFD**：`.md` 目标 `0`；`.java` 若仍有，登记给源码修复，不属于文档正文。
- **链接**：扫描 `](*.md)` 与 front matter 路径，失效链接 `0`。
- **编码**：UTF-8；修复 GBK/UTF-8 混编时优先从 `git show <last-clean>:<path>` 对齐恢复，不凭感觉猜字。
- **日期 / 状态**：`updated`、`status`、`superseded_by` 与实际一致。
- **重复 / 残留**：批次替换后检查重复标点、重复词、缺失空格。

## 8. P6 — 覆盖 backlog（非门禁）

```powershell
powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 coverage --list 50
```

- 记录未建档公开类型数量与签名 drift；
- 本轮只要求“新增 / 修改的公开类型已建档”，不要求清零历史存量；
- 若决定推进，按模块分批 `new-all --dry` → `new-all --limit N`，不要一次生成数百空档。

## 8.5 语义一致性验收（Semantic Consistency Gate）

`source_hash` 只能证明“源文件变过”，不能证明“文档说得对”。全量治理必须额外完成：

1. **Tier A（逐段复核，不可抽样）**：`AGENTS.md` Part B、`Docs/*_AGENTS.md`、`Docs/architecture/*`、加载顺序、存档 / 网络 / 内容 / 物流 / UI / 事件契约。每条事实必须能指向代码符号 / 文件，或指向运行证据。
2. **Tier B（变更集 + 抽检）**：自 `baseline_ref` 起变更的所有 `Docs/API/*.md` 全查；其余模块每块至少抽 2 篇未变更档做反向对照。
3. **Tier C（机械门禁）**：全部活动文档的 freshness / format / arch / 链接 / 编码。
4. **断言纪律**：行为性断言必须有复现证据，没有的显式标 `未验证`，不得写成既成事实。设计意图标为设计，不冒充当前实现。
5. **一票否决**：`compileJava != 0`、把历史档当现状、未标注的推测 / TODO、已知矛盾未销账——任一存在即不得宣布全量治理完成。

## 9. 收尾验证（必须全绿）

```powershell
$env:GRADLE_USER_HOME = "E:\project\gradle"
.\gradlew.bat compileJava
powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -FailOnStale -RequireHash
powershell -ExecutionPolicy Bypass -File Tools/verify-doc-format.ps1
powershell -ExecutionPolicy Bypass -File Tools/verify-arch-rules.ps1
git diff --check
```

补充扫描：§2 的 grep 为 0、失效链接为 0、`Docs/**` 的 U+FFFD 为 0。

## 10. 写回基线（Baseline Writeback）

只有全部硬门禁绿、且用户确认后，才更新 `Docs/DOC_AGENTS.md` §7：

```text
last_full_audit: <YYYY-MM-DD>（完成日，不是开始日）
baseline_ref: <doc-audit/YYYY-MM-DD tag 或 commit SHA>
known_exceptions: <覆盖 backlog / 历史裸词 / 其他显式例外>
```

并在 `Docs/project/resolved.md` 追加一行：日期、范围、门禁结果、例外。
**禁止**在门禁未绿时提前写入完成日期。

## 11. 汇报模板

- 基线：`last_full_audit` / `baseline_ref` / 本轮范围；
- 修改：按 P0–P6 列文件与结论；
- 验证：compile / freshness / format / arch / grep / links / U+FFFD 的结果；
- 语义验收：Tier A 覆盖清单、Tier B 变更 / 抽检清单、`未验证` 断言清单；
- 台账：`doc-drift-inbox.md` 开放 / 关闭数量与新增 ID；
- 例外：未修复项、原因、下一轮入口；
- **流程问题**：并发写入、Gradle 下载失败、脚本 skip / 降级、需用户手动验收的项。

## 12. 约束

- 不主动 commit；不重写 `Docs/archived/**`、`Docs/history/**`；
- 不手填 `source_hash`；不绕过 `check-doc`；
- 不为绿灯改生产代码；不删除文档逃避检查；
- 不在源码 WIP / 并发编辑期间追 hash（先冻结，再治理）；
- 代码注释 / 日志英文；用户可见文案走 `Core.bundle`。
