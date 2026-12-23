---
name: forge-1201-create
description: MC 1.20.1 Forge + JDK 17 + Create 6.0+ 独立模组开发、派单与审查检查单。在 create-multiblocks 仓拆任务、查 Create/Forge API 签名、派单给 Claude Code 或审查 Java diff 时使用。
---

# MC 1.20.1 Forge + Create 6.0+ 模组领域指南（主控框架）

## 背景与目标
本 skill 供 **Antigravity / Codex 主控**在 `create-multiblocks` 仓规划、派单与审查 Java 代码时按需加载，重点防 **1.20.1 Forge vs 1.21 NeoForge 混写**、**Create 0.5.1 旧记忆幻觉**以及**性能/专服崩溃**。当前为 `M0-1` 初始框架，`M0-2` 建好 Gradle 并实测 `fg.deobf` 映射 jar 后迭代完善。

## 硬规则
1. **严格守住 1.20.1 Forge + JDK 17 API**：禁止混入 1.21 NeoForge API（`DataComponents`、`BlockCapability`、`RegisterPayloadHandlersEvent` 等），否则无法编译；仓室与数据流必须使用 `ForgeCapabilities` + `LazyOptional<IItemHandler/IFluidHandler>`、`CompoundTag`、`SimpleChannel`、`DeferredRegister<T>` 与 `ForgeRegistries`。
2. **Create 6.0+ 外部符号写前必查本地真值**：禁止凭记忆写 Create、Ponder（已拆至 `net.createmod.ponder`）、Catnip（`net.createmod.catnip`）或 Flywheel 1.0 的包名与方法签名，否则模型按 0.5.1 记忆写出的代码必踩编译/运行错；主控必须先从 `docs/api-notes.md` 或经 `fg.deobf` 映射后的 `compileClasspath`（`javap`）核实签名，再粘贴进派单任务单。
3. **性能与类加载红线**：禁止每 tick 校验多方块结构、给普通仓室/外壳放 tick 方块实体，或让客户端/可选联动类（JEI/EMI/Ponder）暴露在服务端主类加载路径，否则高密度机器掉 TPS 或专服/缺联动模组直接崩溃；只由控制器 tick，校验事件驱动并缓存，空闲时休眠。

## 默认做法
- **先查缓存再按单查源码/字节码**：主控查外部 API 默认先查 `docs/api-notes.md`；缺项则优先通过 `read-only` 探路单传 `mcpConfig: "mcp-modlens.json"` 挂载 **`@creeperhost/modlens-mcp`**（需 Java 21+，配合 `gradlew -I ... :modlensExport` 导出映射环境，直接查 Create 6.0+ / Ponder / Catnip / Flywheel 1.0 反编译源码与签名）；若某 jar 不兼容再退回本地 `javap` / `tools/api-lookup.ps1`（须确认经 `fg.deobf` 映射为 Mojang 名而非 `m_xxxx_` SRG 名）。核实后由主控沉淀回 `docs/api-notes.md`，后续写单传 `mcpConfig: "none"` 零税运行。
- **快慢分层验收与禁猜依赖**：常规 Java 派单默认 `allowShell: false` + `mcpConfig: "none"` + `verifyCommand: ".\\gradlew.bat compileJava"`；里程碑提交前由主控跑 `.\gradlew.bat build`（1.20.1 ForgeGradle 须用 JDK 17，与系统 JDK 21 并存时通过 `org.gradle.java.home` 指向 JDK 17）。新增 Maven 依赖必须先跑 `.\gradlew.bat dependencies --configuration compileClasspath` 验证解析，再固定到 `gradle.properties`。
- **排查崩溃日志**：`M0-2` 后按需用 `tools/log-errors.ps1` 尾部优先抽取最后一个 `Caused by:` 与 Mixin 摘要，不整读大日志。

## 冲突出口
如果某 Create 6.0+ 类在本地映射 jar 中已改名/拆包且模糊搜索无果，或本指南与实际 Forge/Create 行为冲突，**停下来实测或向用户说明**，不凭旧版经验硬猜。
