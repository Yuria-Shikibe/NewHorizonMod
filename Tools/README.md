# Tools

本目录存放文档治理工具链与（未来的）开发辅助脚本。文档本体在 `Docs/`（已被 `.gitignore` 忽略，仅本地存在）。

## 文档治理

| 命令 | 用途 |
|---|---|
| `powershell -ExecutionPolicy Bypass -File Tools/check-doc.ps1 <path>` | 单文件文档↔Java 源码一致性检查 |
| `powershell -ExecutionPolicy Bypass -File Tools/update-source-hash.ps1 <doc>` | 刷新单个文档的 `source_hash` |
| `powershell -ExecutionPolicy Bypass -File Tools/update-source-hash.ps1 -All` | 刷新 `Docs/API/*.md` 全部 hash |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1` | 全量 API 文档新鲜度 |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-freshness.ps1 -Scope all` | 全量活动文档新鲜度（含非 API） |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-format.ps1` | 全量活动文档 front matter 格式 |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-doc-format.ps1 -IncludeReference` | 同时校验 `Docs/reference/**` |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-arch-rules.ps1` | Java 包依赖方向规则 |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-compile.ps1` | Gradle compileJava 编译门禁（固定 `GRADLE_USER_HOME`） |
| `powershell -ExecutionPolicy Bypass -File Tools/verify-bundles.ps1` | bundle 键集合 / 重复 / 空值 / 占位符检查 |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 new <Type\|path>` | 生成 `Docs/API/<Type>.md` 骨架 |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 new <Type\|path> --auto` | 生成源派生 API 档（Javadoc + 签名） |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 new-all --auto` | 批量生成全部缺失 API 档 |
| `powershell -ExecutionPolicy Bypass -File Tools/reference-docgen.ps1` | 生成外部源码参考档（默认 Mindustry v160.1） |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 new-all --dry` | 预览缺失 API 档 |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 pending` | 列出未补全的骨架 |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 coverage [--fail]` | 公共类型覆盖率（`--fail` 缺失即非零） |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 owners` | 按策略批量校正 API 档 owner |
| `powershell -ExecutionPolicy Bypass -File Tools/docgen-run.ps1 signatures <Type>` | 提取公共签名参考 |

## check-doc 退出码

| 码 | 状态 | 含义 |
|---|---|---|
| `0` | OK | 文档与主 `.java` hash 一致 |
| `1` | MISMATCH | 文档过期 |
| `2` | MISSING | 文档 / 源码 / 对应档缺失 |
| `3` | FORMAT | front matter 非法或 api 缺 `source_hash` |
| `4` | UNANCHORED | 无单 `.java` 锚点（目录 / 通配 / 非 api） |
| `5` | USAGE | 参数 / 内部错误 |

## 构建环境

本机 Gradle 用户目录固定在 `E:\project\gradle`（避免缓存写入 C 盘）。新终端首次构建前：

```powershell
$env:GRADLE_USER_HOME = "E:\project\gradle"
.\gradlew.bat compileJava
```

用户级环境变量已配置同名值。若 Gradle 开始写入 `C:\Users\<user>\.gradle` 或重新下载 `services.gradle.org`，先检查该变量。

## 策略

- `Tools/docgen/doc-policy.json` 是 `ownerMap`、`hardGateSourcePrefixes`、`requireDocsTypes`、`archRules` 的唯一来源。
- 新增 / 修改公共 Java 类型必须建档；历史存量按 `coverage` 分批推进。
- 文档检查是本地检查：`Docs/` 不提交，CI 不执行这些脚本；默认只检查本次改动相关文档。
- `gradlew compileJava` 是代码编译门禁；文档检查不能替代编译。
- `Docs/reference/**` 是外部源码快照：由 `reference-docgen.ps1` 生成，`source_hash` / `source_rev` / `source_commit` 都在生成时写入，不参与活动 freshness。

## 约束

- 不手填 `source_hash`；本地源码档只由 `update-source-hash.ps1` 写入，外部参考档只由 `reference-docgen.ps1` 写入。
- 不删除文档逃避检查；过期先复核，再重算 hash。
- 代码注释 / 日志英文；用户可见文案走 `Core.bundle`。
