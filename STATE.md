# STATE.md — 跨会话交接账本

> 开工先读本文件；仅由当前主控（Antigravity / Codex）在检查点通过后更新并 `git commit`。

## 1. 当前状态
- **日常主控 / 断粮主控**：Antigravity / Codex（均经 `dsh-bridge` MCP 派单）
- **专职执行方**：Claude Code CLI（OpenCode Go，无头执行）
- **上次交接主控 / Commit**：Antigravity / `M0-2` 已提交
- **当前里程碑**：`M0-2` 已完成（ForgeGradle 6 + Gradle 8.10.2 + Forge 47.4.32 + Create 6.0.8-291 过 `.\gradlew.bat build`），待进入 `M1`

## 2. 下一步待办
- [x] `M0-1`：平台锁死为 MC 1.20.1 Forge 47.4.32 + JDK 17 + Create 6.0.8+，正式标识 `create_no_headache` / `com.nanzhi.createnoheadache` 已敲定
- [x] `M0-2`：JDK 17/21 并存、Git 匿名署名、`git init`、ForgeGradle 6 + Forge 47.4.32 + Create 6.0.8-291 + MixinExtras 0.4.1 过 `.\gradlew.bat build`；`javap` 实测 `fg.deobf` 为 Mojang 名；`docs/api-notes.md`、`mcp-modlens.json`、`.claude/settings.json` 已落盘；用户手动实跑 `.\gradlew.bat runClient` 进游戏加载 Create 6.0.8 + `create_no_headache` 成功，Codex 双主控 `dsh_delegate` 冒烟通过
- [ ] `M1`：MVP（见 `SPEC.md` §4：1 种结构 + 控制器 + 物品输入/输出仓 + 动力输入仓 + 1 个 JSON 配方）

## 3. 已冻结接口与全局约定
- **平台**：Minecraft 1.20.1 + Forge 47.4.32（兼容 `[47.4,)`）+ JDK 17 + Create 6.0.8-291
- **标识**：`Create: No Headache` / `mod_id` = `create_no_headache` / `<pkg>` = `com.nanzhi.createnoheadache` / 协议 `LGPL-3.0`（公开仓）
- **真值缓存**：`docs/api-notes.md`（已建，含已核实 Maven 坐标与 `KineticBlockEntity` 签名）
- **拦截实测结论**：Claude Code v2.1.355 中 `permissions.deny` 的 `Read(...)` 会连 `Grep` 一并拦截，故 `.claude/settings.json` 仅封 `logs/**` 与 `run/crash-reports/**`

## 4. 未决问题 / 重试三行记录
- 无
