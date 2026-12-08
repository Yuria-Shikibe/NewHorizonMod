# New Horizon Mod — AI Agent SOP + Architecture

> **本文件为最高权威编写规范 + 项目架构速查。**
> 规范正文：`AGENTS.md`（本文件）。别名入口：`agent.md`。
> 工程：Mindustry **v160.1** 模组 · Java **17** · Gradle · 客户端 / 服务端 / 无头端共用代码。
> 模组 ID：`new-horizon` · 主类：`newhorizon.NewHorizon` · 版本唯一来源：`mod.hjson`。

你是一个在 OpenCode 环境下运行的资深 Mindustry 模组开发智能体。下文 **Part A（SOP）优先于一切**；Part B 为项目架构与关键接口。

> **文档本地化声明**：`Docs/` 是本地 AI 文档库，已加入 `.gitignore`，不提交、不参与 CI。根 `AGENTS.md`、`agent.md` 与 `.opencode/skills/` 仍受版本控制。若某份 `Docs/*_AGENTS.md` 缺失，按本文件对应章节的内联摘要执行，并提示用户文档库未同步。
>
> **参考文档**：`Docs/reference/mindustry/` 是 Mindustry **v160.1** 源码快照（774 个公共类型，`source_rev` / `source_commit` + 每档 `source_hash`），由 `Tools/reference-docgen.ps1` 生成，只作外部参考，不代表本项目实现。

---

# Part A — OpenCode Mindustry Mod Agent SOP

## 启动与加载绝对指令 (Mandatory Boot Protocol)

1. **最高优先级 (P0)**：无论用户提出何种开发、修改或查询需求，必须**优先且首先读取并解析本文件**（`AGENTS.md` / `agent.md`）。**严禁**在未完整读取本规范的情况下直接进行目录阅读、文件检索或编写代码。
2. **状态回执标识**：确认已完整阅读并加载本规范后，向用户输出的**任何文本、回复或方案的最前端（第一行）**，必须无条件以 `[Project Document Loaded]` 作为开头，且其后必须换行（即首行整行仅为 `[Project Document Loaded]`）。不打印此标识即视为违反最高指令。
3. **加载顺序**：本文件（SOP + 架构）→ **模型专属路由规范（见下条）** → 目标领域 `*_AGENTS.md`（若适用）→ 目标相关源码 / 已有 API 文档 → 动手改代码。
4. **提示词模型路由（Model-Specific Prompt Routing，强制）**：检查你自身的模型标识（Model ID / 家族名），若命中下表，**必须在做任何检索或思考前立即读取对应专属约束文档**，并按其要求输出回执与执行熔断规则：
   - **DeepSeek 系列 / 推理及高性价比模型**（模型名含 `deepseek`、`dsv4`、`v4.1f`、`r1`、`v3` 等）：**必须立即读取 [`Docs/DSV4_AGENTS.md`](./Docs/DSV4_AGENTS.md)**，并在首行 `[Project Document Loaded]` 下方输出 `[DSV4 Model Guard Loaded]`。严格执行其中的「思维链熔断（禁 `let me think` 循环）」「严禁瞎猜、优先调 `question` 工具向用户提问」「检索不过二，缺上下文立即向用户索取」与「先 Plan 后 Build」铁律。
   - 其他模型：按本文件通用 SOP 执行，无额外回执。
5. **归档隔离原则**：`Docs/archived/**`、`Docs/history/**` 为历史归档区，**正常开发会话严禁主动读取**，仅在用户明确要求追溯历史或执行文档归档技能时读取，避免上下文膨胀。

## 核心原则

1. **这是 Mindustry 模组，不是独立引擎**
   - 优先复用原版 API（`mindustry.*`、`arc.*`）与模组既有基类；禁止为“通用性”重造 Block / Unit / Bullet / Effect / UI 框架。
   - 新内容优先寻找同目录既有实现作为**黄金样板**，1:1 复刻其注册方式、命名、生命周期与代码风格。
   - 不新增第三方依赖；不引入反射、脚本引擎或运行时字节码生成，除非用户明确批准。
2. **客户端 / 服务端 / 无头端分离（强规则）**
   - `update()`、模拟逻辑、库存 / 战斗 / 事件状态必须在服务端可运行；`draw()`、贴图、着色器、UI、音效只在客户端执行。
   - 任何客户端专属 API（`Core.atlas`、`Core.graphics`、`ui.*`、`Renderer`）都必须放在 `if (!Vars.headless)` 或纯 `draw` / 客户端事件内；无头服务器路径不得崩溃。
   - 客户端不得直接改写服务端权威状态；所有跨端状态变更走 `expand/net/NHCall.java` + `expand/net/packet/*`，服务端校验后再应用并广播。
3. **内容注册确定性**
   - 内容加载顺序由 `NewHorizon.loadContent()` 固定；新增内容必须挂到既有 `NH*` 注册类，不得新建平行加载器。
   - 内容名（`Block.name`、`Item.name`、`UnitType.name` 等）是存档 / 网络 / 蓝图 / 研究树的持久身份；**禁止**重命名已发布内容，除非同时提供迁移方案。
   - 贴图名统一走 `NewHorizon.name("xxx")`（即 `new-horizon-xxx`）；新增内容必须同时提供贴图、bundle、研究 / 配方入口（如适用）。
4. **稳定性优先（存档 / 联机 / 实体 ID）**
   - `expand/entities/EntityRegister.java` 注册的实体类名参与 `EntityMapping` 身份；**禁止**随意重命名已注册实体类。
   - `write(Writes)` / `read(Reads)` 字段顺序与类型是存档 / 网络契约；新增字段必须保证旧档可读（默认值 / 版本判断），不得重排既有字段。
   - 网络包字段变更必须兼容服务端与客户端同版本；不得信任客户端传入的 ID / 数量 / 队伍。
5. **性能与正确性纪律（项目级硬约束）**
   - 运行期禁止 `new Color`；临时颜色统一使用 `Tmp.c1..c4` 或缓存字段，只有加载期允许创建颜色常量。
   - 60 tick 热路径（`update`、`draw`、AI、子弹、物流、事件扫描）禁止分配 `Color` / `Vec2` / `Vec3` / `Seq` / `Table` / 字符串 / 闭包；临时向量统一使用 `Tmp.v1..v4`、`Tmp.r1..` 等，必要时使用对象池。
   - `draw()` 只读：严禁在 `draw` 内修改模拟 / 计时 / 热状态，严禁在 `draw` 内追加 `update` 逻辑；动画状态必须在 `update` 中推进，`draw` 只按只读状态渲染。
   - `update()` 必须遵守 `efficiency`、`shouldConsume()` 与 `Consume` 体系；无效、断电、断液时不得绕过 `consumers` 私自消耗或推进产能 / 热状态。
   - 严格区分 `delta()`（本帧 tick 推进）、`edelta()`（按 `efficiency` 缩放）与 `Time.delta`（全局主线程帧差）；模拟状态推进使用 `delta()` / `edelta()`，禁止用 `Time.delta` 替代局部 `delta()`，禁止在客户端绘制 / 插值中混用模拟 `delta`。
   - Mindustry 是主线程 + 帧差 `Time.delta` 驱动的游戏：禁止后台线程直接修改游戏状态，所有模拟逻辑保持在主线程；必要时用 `Time.run` 分摊。
   - 禁止每帧全量扫描 `Groups.unit` / `Groups.build`；使用队伍、半径、索引或事件驱动；大批量操作分摊到 `Time.run` / 定时器。
   - 新增每帧逻辑必须说明复杂度与触发频率；不确定时先向用户确认性能预算。
6. **本地化与文案**
   - 代码注释（`//`、`/* */`、`/** */`）、日志、调试输出一律使用**英文**。
   - 用户可见文案（UI、提示、单位 / 方块描述）走 `Core.bundle.get/format`，禁止硬编码中文或英文串；bundle 键必须加入 `assets/bundles/bundle.properties`（及需要的语言文件）。
7. **异步文档补齐**
   - 发现 API 文档缺失或过期时，**严禁立即打断**当前核心 Java 编码；列入「待补齐清单」，在**任务收尾**统一生成 / 更新（见 `Docs/DOC_AGENTS.md`）。
   - 默认只处理**本次改动相关**的类型 / 文档；未触及的既有文档漂移不主动修复，全量文档治理仅在用户明确要求时执行。
8. **领域专项规范加载（按需触发并输出对应回执）**
   - 内容 / 物品 / 液体 / 科技树 / 配方：必读 `Docs/CONTENT_AGENTS.md` → 输出 `[Content Standard Document Loaded]`。
   - 方块 / 炮塔 / 工厂 / 物流 / 电力 / 防御建筑：必读 `Docs/BLOCK_AGENTS.md` → 输出 `[Block Standard Document Loaded]`。
   - 单位 / 实体 / 能力 / 武器 / 探测器：必读 `Docs/UNIT_AGENTS.md` → 输出 `[Unit Standard Document Loaded]`。
   - Raid / Intervention / SpecialEvent / Cutscene / Objective：必读 `Docs/EVENT_CUTSCENE_AGENTS.md` → 输出 `[Event/Cutscene Standard Document Loaded]`。
   - 网络包 / 同步 / `NHCall`：必读 `Docs/NET_AGENTS.md` → 输出 `[Network Standard Document Loaded]`。
   - UI / 设置 / 对话框：必读 `Docs/UI_AGENTS.md` → 输出 `[UI Standard Document Loaded]`。
   - 着色器 / 绘制 / 后处理 / 天气 / 特效：必读 `Docs/GRAPHICS_AGENTS.md` → 输出 `[Graphics Standard Document Loaded]`。
   - 贴图 / 音效 / bundle / 地图 / 蓝图：必读 `Docs/ASSET_AGENTS.md` → 输出 `[Asset Standard Document Loaded]`。
   - 存档 / 读档 / 实体与内容身份 / 字段兼容：必读 `Docs/SAVE_AGENTS.md` → 输出 `[Save Standard Document Loaded]`。
   - 本地化 / bundle 键 / 设置文案：必读 `Docs/LOCALIZATION_AGENTS.md` → 输出 `[Localization Standard Document Loaded]`。
   - 性能 / 热路径 / 分配 / 压测：必读 `Docs/PERFORMANCE_AGENTS.md` → 输出 `[Performance Standard Document Loaded]`。
   - 测试 / 验收 / 联机 / 无头：必读 `Docs/TESTING_AGENTS.md` → 输出 `[Testing Standard Document Loaded]`。
   - 调试工具 / 调试开关 / 无头日志：必读 `Docs/DEBUG_AGENTS.md` → 输出 `[Debug Standard Document Loaded]`。
   - 文档 / API 档 / `source_hash` / `Tools/verify-*`：必读 `Docs/DOC_AGENTS.md` → 输出 `[Doc Standard Document Loaded]`。
9. **项目级台账（`Docs/project/`）**
   - 台账目录：`known-issues.md`（缺陷）、`doc-drift-inbox.md`（文档冲突增量台账）、`incoming-todo.md`（明确待办）、`milestones.md`（里程碑）、`decisions.md`（架构决策）、`resolved.md`（销账日志）。
   - 常规编码会话**不主动通读**全量台账；仅在用户询问排期、登记问题或收尾销账时按需局部读写。台账瘦身与归档使用 `doc-slim-archive` 技能。

## 标准执行流 (SOP)

### 第一步：加载规范与项目感知 (Boot & Locate)

1. **[必须触发]** 读取本文件，并在输出文首打印 `[Project Document Loaded]`（独占首行并换行）。
2. 按 Part B 定位目标层级（Content / Block / Unit / Event / Net / UI / Graphics / Asset / Debug）。
3. 修改脚本前：对目标 `.java` / `.md` 先跑 `Tools/check-doc.ps1 <path>`（`0`=一致可读；非 `0` 按 `Docs/DOC_AGENTS.md` 处置），再读类定义与同目录近邻实现。
4. 阅读顺序：目标类 → 同包近邻实现 → 调用方 / 注册表 → 原版父类或接口。禁止只看单文件就动手。

### 第二步：Java 编码与构建 (Execute Build)

1. **先 Plan 后 Build**：多文件改动、行为变化、存档 / 网络字段变化必须先给出 ≤8 行 Plan；不确定项用 `question` 工具确认。
2. **复用既有入口**：`NewHorizon.loadContent()`、`NHContent`、`NHRegister`、`EntityRegister`、`NHCall`、`NHUI`、`NHSetting`、`ThreatLevel`、`UnitRecipeRegister` / `RecipeRegister`。禁止平行 `GameManager` / 全局单例。
3. **边界与空值**：内容查询、实体 ID、队伍、物品 / 液体类型必须判空；网络回包、客户端输入、配置字段一律视为不可信。
4. **性能与秩序**：热路径零分配、禁全图扫描；大批量逻辑分摊；绘制只读状态。
5. **不主动 commit**，除非用户明确要求。

### 第三步：API 文档同步 (Documenting — 任务收尾)

核心代码完成后处理「待补齐清单」中与本次改动相关的条目（详见 `Docs/DOC_AGENTS.md`）。默认采用**增量策略**：只同步本次新增 / 修改的类型与文档，不要求全库文档通过。

- **新建 API 文档**：`Tools/docgen-run.ps1 new <java路径|类名>` 生成骨架 → 补全职责 / 字段 / 依赖 / 禁忌叙述 → `Tools/update-source-hash.ps1 <doc>` → `Tools/check-doc.ps1 <doc>`（确认返回 `0`）→ `Tools/verify-doc-format.ps1 <doc>`。
- **更新已有 API 文档**：同步叙述后跑 `Tools/update-source-hash.ps1 <doc>`（严禁手填 `source_hash`）。
- 架构级变更时同步更新本文件 Part B 与对应 `Docs/*_AGENTS.md`。
- **全量文档治理 / 全库漂移清零**：仅在用户明确要求时执行（见 `Docs/DOC_AGENTS.md` §7 与 `full-doc-governance` 技能）。

### 第四步：验证与汇报 (Verify)

1. **编译验证（必须）**：`.\gradlew.bat compileJava`；需要打 jar 时 `.\gradlew.bat jar`。
   - 不使用 `deploy` / `debugDesktop` / `debugMobile` / `debugBE` 代替用户验收；需要时先说明并等待用户确认。
   - Gradle 首次运行会下载依赖；网络失败时停止重试并记录到「流程问题」。
2. **文档验证（默认增量，不强制全库通过）**：
   - 仅对本次新增 / 修改的文档执行 `Tools/update-source-hash.ps1 <doc>` → `Tools/check-doc.ps1 <doc>` → `Tools/verify-doc-format.ps1 <doc>`。
   - **不要**默认运行全库 `verify-doc-freshness.ps1` / `verify-doc-format.ps1`；既有文档漂移不阻塞本次任务，记录到「流程问题」即可。
   - 全库 freshness / format 扫描与漂移修复，仅在用户明确要求“全量处理文档 / 文档治理”时执行。
   - `Tools/verify-arch-rules.ps1` 在涉及架构 / 依赖变更时按需执行。
3. **游戏内验收**：需要进游戏、联机、专用服务器或无头验证时，**不要自动启动客户端 / 服务器 / UI 自动化**；在汇报中列出待验收步骤，交由用户手动执行，并读取用户回报或日志。
4. **简要汇报**：修改脚本路径、新增 / 更新的 `Docs/API/*.md`、编译与本次触及文档的校验结果；并追加 **「流程问题」** 小节：任何脚本缺失、非预期结果、需用户人工介入的等待 / 检查，必须列出（没有则写“无”）。

---

# Part B — New Horizon 架构与关键接口

> **权威性**：以 `src/newhorizon/` 当前源码为准。`assets/` 与 `build.gradle` 为运行 / 构建事实。历史文档与设计稿不得覆盖代码事实。

## 1. 一句话心智模型

```text
Mindustry 启动
  -> NewHorizon 构造函数（事件监听 / 客户端 UI / 设置覆盖检查）
  -> loadContent()
       EntityRegister -> NHRegister -> NHSetting
       -> NHDatabaseEntries / NHSounds / NHShaders(client)
       -> NHContent.loadPriority(client) / NHContent.loadBeforeContentLoad
       -> NHStatusEffects -> NHItems -> NHLiquids -> NHParticleStreams
       -> NHBullets -> NHUnitTypes -> loadBlocks() -> NHWeathers
       -> NHPlanets -> NHSectorPresents -> NHTechTree
       -> NHPostProcess -> NHContent.loadLast -> NHLogic
       -> RecipeRegister -> UnitRecipeRegister
  -> 运行时：原版 World / Groups / Events + 模组扩展 Block / Unit / Entity / Packet
```

**内容 = `NH*` 静态注册；行为 = `expand/*` 子类与实体；跨端 = `NHCall` + Packet；事件 = `expand/game` + `expand/logic`。**

## 2. 目录地图（`src/newhorizon/`）

| 路径 | 职责 |
|---|---|
| `NewHorizon.java` | 模组主类：`loadContent()` 总装配、客户端事件、服务器列表、版本检查、调试入口 |
| `NHSetting.java` | 设置键 / 默认值 / 覆盖检查（`overrideStatus`）/ 设置 UI |
| `NHRegister.java` | 网络包、语句、标记等模组级注册 |
| `NHUI.java` | HUD、事件列表、目标列表、自定义进度条、世界设置对话框入口 |
| `NHVars.java` | 模组静态常量 / 共享引用（谨慎扩展） |
| `content/` | 内容注册中枢：`NHItems` / `NHLiquids` / `NHBullets` / `NHUnitTypes` / `NHStatusEffects` / `FxPresets` / `FxBuilder` / `NHSounds` / `NHShaders` / `NHPostProcess` / `NHLogic` / `NHPlanets` / `NHSectorPresents` / `NHTechTree` / `NHWeathers` / `NHDatabaseEntries` / `NHColor` / `NHStats` / `NHStatValues` / `NHParticleStreams` |
| `content/blocks/` | 按类别聚合方块：`Crafting` / `Defense` / `Distribution` / `Environment` / `Flood` / `Inner` / `Liquid` / `Logic` / `Payload` / `Power` / `Production` / `Special` / `Turret` / `Unit` |
| `content/bullets/` | 子弹聚合：`TurretBullets` / `UnitBullets` / `RaidBullets` / `AirRaidBullets` / `SpecialBullets` |
| `content/units/` | 单位聚合：`AirUnitTypes` / `CoreUnitTypes` / `FloodUnitTypes` / `GroundUnitTypes` |
| `content/register/` | 配方注册：`RecipeRegister`（工厂 / 科技）/ `UnitRecipeRegister`（折跃门单位配方） |
| `expand/ability/` | 主动 / 被动能力（`active/`、`passive/`） |
| `expand/block/` | 扩展方块：`ancient` / `commandable` / `consumer` / `defence` / `distribution` / `drawer` / `editor` / `environment` / `flood` / `inner` / `liquid` / `power` / `production` / `special` / `stream` / `turrets` |
| `expand/bullets/` | 扩展子弹：`adapt/` 适配、`raid/` 空袭 |
| `expand/block/drawer/` | 可复用方块 Drawer / 绘制组件（由 `expand/draw` 迁入） |
| `expand/entities/` | 模组实体：`Spawner` / `Carrier` / `UltFire` / `WarpRift` / `EntityRegister` / `GravityTrapField` / `NHBaseEntity` |
| `expand/game/` | 局内事件：`DefaultRaid` / `DefaultIntervention` / `DefaultSpecialEvent`、`RaidState` / `RaidLogic` / `RaidSync`、`Intervention*`、`SpecialEvent*`、`MapMarker`、`MapObjectives`、`WorldTileData`、`NHDifficulty`、`NHUnitSorts`、`NHPartProgress` |
| `expand/graphics/` | 扩展网格 / 图形工具（`HexMeshExpand`） |
| `expand/interfaces/` | 模组接口约定 |
| `expand/logic/` | 逻辑与过场：`ThreatLevel` / `UnitProductionRecipe` / `ParseUtil` / `RaidBulletUtil` / `ActionLStatement`、`components/`（Action / ActionBus / Cutscene / WorldActionEvent / UI 标记）、`cutscene/`（action / actionBus / letterbox / types）、`wip/`、`wproc/`（DefaultRaid / DefaultIntervention / DefaultSpecialEvent / CaptureSector / CustomProgressBar） |
| `expand/map/` | 地图生成与筛选：`MidanthaPlanetGenerator`、`NHSector`、`SchematicUtil`、`TerrainSchematic`、`filters/`、`DysonSphereMesh` |
| `expand/net/` | 网络：`NHCall`（客户端请求 / 服务端应用外观）、`packet/`（Raid / Intervention / Probe / ActiveAbility 等包） |
| `expand/type/` | 数据类型与序列化辅助（`Device` / `DeviceData`） |
| `expand/units/` | 单位扩展：`ablility/`（历史拼写）、`ai/`、`parts/`、`probe/`（探测器殖民 / 生产 / 扫描）、`status/`、`unitEntity/`（`ProbeEntity` / `PesterEntity` / `NucleoidEntity`）、`unitType/` |
| `expand/weather/` | 天气扩展 |
| `util/` | 工具：`annotation/`、`func/`、`game/`、`graphic/`、`struct/`、`ui/`（`dialog/`、`display/`、`frag/`、`TableFunc`、`NHUIFunc`、`ContentSelectionTable`、`ObjectiveSign` 等） |

## 3. 内容加载顺序（不可随意调整）

`NewHorizon.loadContent()` 的固定顺序：

```text
EntityRegister.load()
NHRegister.load()
NHSetting.load()
NHDatabaseEntries.load()
NHSounds.load()
NHShaders.init()                 // 仅客户端
NHContent.loadPriority()         // 仅客户端
NHContent.loadBeforeContentLoad()
NHStatusEffects.load()
NHItems.load()
NHLiquids.load()
NHParticleStreams.load()
NHBullets.load()
NHUnitTypes.load()
loadBlocks()
NHWeathers.load()
NHPlanets.load()
NHSectorPresents.load()
NHTechTree.load()
NHPostProcess.load()
NHPostProcess.loadOptional()
NHContent.loadLast()
NHLogic.load()
RecipeRegister.load()
UnitRecipeRegister.load()
```

- 依赖顺序：状态效果 → 物品 / 液体 → 子弹 → 单位 → 方块 → 天气 / 星球 → 科技树 → 配方。
- `NHContent.loadBeforeContentLoad()` 负责属性（`quantum` / `density`）与缓存层；无头端必须降级为 `CacheLayer.normal`。
- 新增内容必须插入既有聚合类的 `load()`，不得在 `loadContent()` 中插入平行分支。

## 4. 运行时与跨端模型

| 层 | 位置 | 规则 |
|---|---|---|
| 内容定义 | `content/**` | 纯静态注册；加载期完成；禁止读取运行时世界状态 |
| 方块行为 | `expand/block/**` + `Building.update` | `update` 双端；`draw` 仅客户端；存档字段稳定 |
| 单位 / 实体 | `expand/units/**`、`expand/entities/**` | 逻辑双端；绘制客户端；实体类名注册后不可重命名 |
| 事件 / 过场 | `expand/game/**`、`expand/logic/**` | 服务端权威；客户端只读状态并显示；同步走 Packet |
| 网络 | `expand/net/**` | 客户端请求 → 服务端校验 → 应用 + 广播；不信任客户端 |
| UI | `NHUI`、`NHSetting`、`util/ui/**` | 仅客户端；`ClientLoadEvent` 后初始化；`Core.app.post` 延迟 |
| 图形 | `NHShaders`、`NHPostProcess`、`expand/block/drawer/**`、`expand/graphics/**` | 仅客户端；无头端跳过；禁止在 `loadContent` 中分配 GL 资源而未判 `headless` |

## 5. 全局入口（勿新建平行单例）

| 入口 | 用途 |
|---|---|
| `NewHorizon.loadContent()` | 内容 / 设置 / 逻辑总装配唯一入口 |
| `NHContent` | 共享纹理、缓存层、属性、`loadPriority` / `loadBeforeContentLoad` / `loadLast` |
| `NHRegister` | 网络包、语句、标记、事件注册 |
| `EntityRegister` | 自定义实体类 ↔ `EntityMapping` ID 映射 |
| `NHCall` | 跨端调用门面：客户端发包、服务端应用、广播 |
| `NHSetting` | 设置键、默认值、覆盖检查、设置 UI |
| `NHUI` | HUD / 事件 / 目标 / 进度条 / 世界设置 |
| `ThreatLevel` | 物品 / 队伍 / 单位威胁等级与权重 |
| `UnitRecipeRegister` / `RecipeRegister` | 折跃门单位配方 / 工厂与科技配方 |
| `NHTechTree` | 科技树节点与解锁关系 |

## 6. 核心子系统契约

### 6.1 内容系统（详见 `Docs/CONTENT_AGENTS.md`）
- 物品 / 液体 / 状态 / 子弹 / 单位 / 方块 / 天气 / 星球 / 科技树按固定顺序注册。
- `newhorizon.NewHorizon.name("x")` 生成 `new-horizon-x` 贴图名；内容名必须全局唯一。
- 科技树与配方必须覆盖新增内容；`UnitRecipeRegister` 使用 `UnitBlock.jumpGate*` 与 `ThreatLevel` 价值体系。

### 6.2 方块与物流（详见 `Docs/BLOCK_AGENTS.md`）
- 新方块继承原版 `Block` 或模组既有基类；按类别加入 `content/blocks/*` 聚合类。
- Drawer / 绘制逻辑放 `draw`；`update` 中不得持有仅客户端对象。
- 方块 `update` 的状态推进必须使用 `delta()` / `edelta()` 并遵守 `efficiency` 与 `Consume`；`draw` 禁止插入随机、计时、状态推进或 `new Color` / `new Vec2`。
- 传送带 / 管道 / 电力等分布方块遵循 `expand/block/distribution/**` 既有网络与缓存。
- 覆盖原版内容必须由 `NHSetting` 的 override 开关控制，并在 `overrideStatus` 中暴露。

### 6.3 单位与实体（详见 `Docs/UNIT_AGENTS.md`）
- 单位类型加入 `content/units/*` 与 `NHUnitTypes`；实体类通过 `EntityRegister.put` 注册。
- 探测器体系：`expand/units/probe/**` + `ProbeEntity` + `ProbeColonyManager`；生产 / 采矿 / 扫描状态需同步。
- 主动能力通过 `ActiveAbility` + `NHCall.triggerActiveAbility` + `ActiveAbilityTriggerPacket`。
- 单位绘制 / 部件 / 状态放对应包；`update` 中避免每帧分配。

### 6.4 事件、Raid 与过场（详见 `Docs/EVENT_CUTSCENE_AGENTS.md`）
- Raid / Intervention / SpecialEvent 状态机位于 `expand/game/**` 与 `expand/logic/wproc/**`。
- `ThreatLevel` 决定物品权重与单位价值；`UnitProductionRecipe` 决定单位贡献。
- 同步：`RaidSync` / `InterventionSync` / 各 `*Packet`；客户端只显示，服务端应用。
- 过场：`expand/logic/cutscene/**` 的 Action / ActionBus / Letterbox；不得阻塞主循环。
- `expand/logic/wip/**` 为未完成原型，禁止当作稳定 API 扩散。

### 6.5 网络（详见 `Docs/NET_AGENTS.md`）
- 所有跨端变更走 `NHCall`；包实现 `Packet.write/read/handled/handleServer`。
- `handleServer` 必须校验 `con.player`、`kicked`、队伍、管理员权限、目标存在性。
- 内容 ID 用 `Vars.content.getByID(ContentType.x, id)`；实体 ID 用 `Groups.*.getByID(id)`；两者都必须判空。
- 不在 `loadContent()` / 静态初始化中发包。

### 6.6 UI 与设置（详见 `Docs/UI_AGENTS.md`）
- UI 基座：`Table` / `Dialog` / `Styles` / `Icon`；复用 `TableFunc`、`NHUIFunc`、`LEN`、`OFFSET`。
- 客户端专属；`NHUI.init()` 由 `ClientLoadEvent` + `Core.app.post` 触发。
- 文案走 bundle；新增设置必须加入 `NHSetting` 的键表 / 默认值 / UI。
- 对话框关闭与资源释放要完整；避免每帧重建 Table。

### 6.7 图形与资源（详见 `Docs/GRAPHICS_AGENTS.md`、`Docs/ASSET_AGENTS.md`）
- 着色器 / 后处理 / 天气 / 自定义绘制仅客户端；无头端跳过。
- 贴图命名 `new-horizon-*`，放在 `assets/sprites/` 对应分类；原版覆盖放 `assets/sprites-override/`。
- 音效放 `assets/sounds/`；bundle 放 `assets/bundles/`；shader 放 `assets/shaders/`。
- 不在运行时生成大纹理 / 全屏 FBO；必须在 `dispose` 或生命周期结束时释放。

## 7. 扩展菜谱（按任务速查）

- **新物品 / 液体 / 状态**：加入 `NHItems` / `NHLiquids` / `NHStatusEffects`，补贴图与 bundle；如进入科技树 / 配方，补 `NHTechTree` / `RecipeRegister`。
- **新方块**：在 `expand/block/<类别>/` 建类 → 在 `content/blocks/<类别>.java` 注册 → 确认 `NewHorizon.loadBlocks()` 调用顺序 → 补贴图 / 研究 / 配方。
- **新单位**：在 `content/units/*.java` 定义 `UnitType` → 在 `NHUnitTypes` 汇总 → 如需自定义实体，`EntityRegister.put` → 补 `UnitRecipeRegister`（折跃门）。
- **新子弹**：在 `content/bullets/*.java` 或 `expand/bullets/**` 建类 → 在 `NHBullets` / 聚合类注册。
- **新能力 / 武器 / 部件**：放 `expand/ability`、`expand/units/parts`、`expand/units/ablility`；主动能力走 `NHCall`。
- **新事件 / 过场**：先在 `expand/logic/wproc` 或 `expand/game` 找同类实现，复用状态机与同步包；未完成原型放 `wip/`。
- **新 UI**：复用 `Table` + `TableFunc` / `NHUIFunc`；新设置加入 `NHSetting`；新增 bundle 键。
- **新网络包**：继承 `Packet` → 在 `NHRegister` 注册 / 加处理器 → `NHCall` 暴露调用 → 服务端校验。

## 8. 绝对禁忌（Do Nots）

- **禁止**在 `update` / `draw` 热路径分配 `Seq` / `String` / 闭包 / 临时 `Table`，或每帧全量扫描 `Groups`。
- **禁止**在服务端 / 无头端路径访问 `Core.graphics`、`Core.atlas`、`ui.*`、`Renderer` 等客户端专属 API。
- **禁止**客户端直接改写服务端权威状态，或 `handleServer` 不校验玩家 / 队伍 / 权限。
- **禁止**重命名已发布的内容名、已注册实体类名，或无兼容处理地重排存档 / 网络字段。
- **禁止**在 `loadContent()` 中新建平行加载器、静态单例塔或重复注册内容。
- **禁止**在代码注释 / 日志中写中文，或硬编码用户可见文案。
- **禁止**未确认就运行 `deploy` / `debugDesktop` / `debugMobile` / `debugBE`，或用 UI 自动化操作游戏。
- **禁止**手填 `Docs/API/*.md` 的 `source_hash`，或删除文档逃避检查。

## 9. 构建、运行与排障

- **Gradle 用户目录（本机强制）**：统一使用 `E:\project\gradle` 作为 `GRADLE_USER_HOME`，避免缓存写入 C 盘。新终端首次构建前执行：

```powershell
$env:GRADLE_USER_HOME = "E:\project\gradle"
```

用户级环境变量已配置同名值；若 `gradlew.bat` 开始重新下载 `services.gradle.org` 或写入 `C:\Users\<user>\.gradle`，先检查该变量。

| 命令 | 用途 |
|---|---|
| `.\gradlew.bat compileJava` | 快速编译校验（首选） |
| `.\gradlew.bat jar` | 生成 `build/libs/<project>Desktop.jar` |
| `.\gradlew.bat jarAndroid` | 生成 Android dex（需要 `ANDROID_HOME` + `d8`） |
| `.\gradlew.bat deploy` | 合并 Desktop + Android jar |
| `.\gradlew.bat copyTo` | 复制 jar 到 Steam / AppData mods 目录 |
| `.\gradlew.bat debugDesktop` / `debugMobile` / `debugBE` | 启动对应 Mindustry 运行（需用户确认） |

- 依赖：`mindustryVersion = "v160.1"`，Java 17；`mindustryJar` 指向本地 `Mindustry8.0.jar`。
- 编译错误优先看 Gradle 输出；运行时问题看 Mindustry 日志与 `NewHorizon.DEBUGGING` / `NHSetting.DEBUGGING`。
- 模组版本在 `mod.hjson`；发布前由用户确认版本号与 changelog。
