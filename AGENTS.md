# AGENTS.md — Create: No Headache（create-multiblocks 公开模组共享契约）

## 背景与目标
本仓是公开的 **Minecraft 1.20.1 Forge** 数据驱动多方块模组 **Create: No Headache**（接入 Create 6.0+ 应力系统），核心卖点是**结构与配方数据驱动、大量机器同屏不卡顿、可选联动缺失不崩溃**。

## 1. 环境与目录
- **平台**：MC 1.20.1 + Forge 47.4.32 + JDK 17；构建 `.\gradlew.bat`；依赖机械动力 **Create 6.0.8+**（含独立包 Ponder / Catnip 与 Flywheel 1.0）
- **标识**：展示名 `Create: No Headache`；`mod_id` = `create_no_headache`；Java 根包 = `com.nanzhi.createnoheadache`（仓库目录保留 `D:\Projects\create-multiblocks`）
- **协作架构**：日常主控 **Antigravity**，断粮主控 **Codex**（均经 `dsh-bridge` MCP 派单）；专职执行方 **Claude Code CLI**（无头实现与只读探路）
- **姊妹仓**：`D:\Projects\MCModpack` 与本仓同级独立
- **目录**：`api/`（对外稳定接口，改动视为破坏性变更）、`multiblock/`（结构解析、校验、控制器方块实体）、`part/`（物品/流体/动力仓室）、`recipe/`（配方类型与序列化）、`compat/`（JEI/EMI/Ponder 可选依赖）；`docs/api-notes.md`（已验证外部签名缓存，按需建立）
- **验收**：日常派单 `.\gradlew.bat compileJava`；检查点/提交前 `.\gradlew.bat build`；游戏内由用户 `runClient` 手动确认，Agent 不启动客户端。成功只贴 `BUILD SUCCESSFUL` 一行，失败贴原始报错

## 2. 硬规则（不可逆风险）
1. **控制面、构建文件与提交归当前主控**：禁止无头执行方修改 `STATE.md`、`docs/api-notes.md`、`build.gradle`、`gradle.properties`、`gradle/`、`gradlew*` 或执行 `git commit`，否则会引发多端状态打架、误改依赖版本或把未核实签名固化进缓存；只由当前主控操作，新增依赖必须经 `.\gradlew.bat dependencies --configuration compileClasspath` 解析确认并写死在 `gradle.properties`。
2. **双仓隔离与公开洁净**：禁止把 `D:\Projects\MCModpack` 挂进 `addDirs`、在本仓引用任何私有扩展内容或写入密钥/token，否则会造成上下文串味或泄露私有资产；发布 token 只放本机环境变量。
3. **Create 6.0+ 与 Forge 1.20.1 外部 API 先核实再写**：禁止凭记忆写 Create / Ponder / Catnip / Flywheel 1.0 类名与方法，或混入 1.21 NeoForge API（`DataComponents`、`BlockCapability` 等），否则会因旧版 0.5.1 记忆或跨版本 API 导致编译失败或运行崩溃；用到的外部符号必须有本地真值依据（优先 `docs/api-notes.md` 或派单签名，其次本地映射后索引/`javap`），交付第 4 项标明核实来源。
4. **性能与类加载底线**：禁止每 tick 校验结构、给普通部件加 tick 逻辑，或让客户端/可选联动类进入服务端主类加载路径，否则机器一多会明显掉 TPS 或在专服/缺联动模组时崩溃；只由控制器 tick，结构仅在放置或邻居变化时校验并缓存、空闲时休眠，结构与配方一律数据驱动。
5. **不整读大索引/日志，改规则先确认**：禁止整文件读取 `build/api-*.txt`、`logs/**`（改用 `Grep` 或截断脚本），否则会撑爆上下文；禁止未经用户明确确认修改 `AGENTS.md` 或 `CLAUDE.md`。

## 3. 默认做法
- **开工与换班**：开工或 Antigravity ↔ Codex 切换主控时，默认先读 `STATE.md` + `git status --short` + `git log -5 --stat`，检查清理残留 `.git/agent-bridge.lock`；换主控或主控手改文件后默认新开 Claude `sessionId`，避免复用到已过期上下文。
- **派单与止损**：派单前默认保证工作区干净，任务单写清目标、精确文件白名单、已核实的外部签名与 `verifyCommand`（常规 `.\gradlew.bat compileJava`，里程碑 `.\gradlew.bat build`），无头执行默认 `allowShell: false`。范围不明时先派 `read-only` 返回 ≤20 行 `文件:行号 | 签名 | 改动` 表（标注 `已读`/`推测`，主控抽查 1~2 行），再下白名单写单。失败默认重派 ≤1 次 → 主控自修 ≤1 轮 → 仍败 `git stash push -u -m "failed-<task>"` 并记三行诊断进 `STATE.md`。审查同看 `git status --short` 与 `git diff HEAD`；发版前跨模型只读审 `git diff <上一版本>..HEAD`。
- **按需读取与真值复用**：每次额外读取往返都会重发全文，默认陌生大文件先 `Grep`/`outline` 定位，探索读命中附近区间（~150 行），待改目标可一次读完整区间（≤400 行）；已知小文件直接整读。查证过的外部签名由主控沉淀进 `docs/api-notes.md` 复用；硬编码数值默认注一行原因；`STATE.md` 控制在 ≤60 行。

## 4. 交付格式
1. 改动文件清单（路径 + 一句话）
2. 验收命令 + 结果
3. 未完成项与风险（无则写"无"）
4. 动过的接口与真值来源（`api/` 签名 / 注册 ID / JSON 字段 / 配方类型 + 外部签名核实依据，无则写"无"）

## 5. 冲突出口
如果本契约规则与任务目标冲突，或执行方在无 shell 条件下查不到所需 Create 6.0+ / Forge 1.20.1 签名，**停下来说明缺口与取舍方案**，既不悄悄硬守规则卡死，也不悄悄靠猜往下写。
