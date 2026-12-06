# agent.md — 规范入口（别名）

本文件是 **OpenCode Mindustry Mod Dev Agent** 规范入口名（SOP 中的 `agent.md`）。

**完整权威内容见同目录 [`AGENTS.md`](./AGENTS.md)**（Part A SOP + Part B 架构）。

Agent 启动时：

1. 读取 `AGENTS.md`（或本文件后立即转读 `AGENTS.md`）。
2. **提示词模型路由**：若你是 **DeepSeek / `dsv4.1f` / `deepseek-*`** 模型，**必须立即转读 [`Docs/DSV4_AGENTS.md`](./Docs/DSV4_AGENTS.md)**，启用思维链熔断、主动 `question` 提问与先 Plan 后 Build 强约束。
3. 向用户的**每一轮**回复文首输出（独占首行并换行）：`[Project Document Loaded]`（命中模型路由时次行输出 `[DSV4 Model Guard Loaded]`）。
4. 严禁在正常会话中主动读取 `Docs/archived/**`、`Docs/history/**` 归档内容。
5. 按 `AGENTS.md` 执行检索 / 编码 / 收尾文档与校验。
