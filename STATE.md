# STATE.md — 跨会话交接账本

> 开工先读本文件；仅由当前主控（Antigravity / Codex）在检查点通过后更新并 `git commit`。

## 1. 当前状态
- **日常主控 / 断粮主控**：Antigravity / Codex（均经 `dsh-bridge` MCP 派单）
- **专职执行方**：Claude Code CLI（OpenCode Go，无头执行）
- **上次交接主控 / Commit**：Antigravity / 尚未 `git init`
- **当前里程碑**：`M0-1` 已完成（Create: No Headache / `create_no_headache` / `com.nanzhi.createnoheadache`），正在执行 `M0-2`

## 2. 下一步待办
- [x] `M0-1`：平台锁死为 MC 1.20.1 Forge 47.4.32 + JDK 17 + Create 6.0.8+，正式标识 `create_no_headache` / `com.nanzhi.createnoheadache` 已敲定
- [ ] `M0-2`：前置先安装 **JDK 17**（与现有 JDK 21 并存：JDK 21 给 `@creeperhost/modlens-mcp`，JDK 17 给 ForgeGradle 1.20.1 并写入 `org.gradle.java.home`）→ `git init` + 官方 1.20.1 Forge MDK 建工程接入 Create 6.0+（过 `.\gradlew.bat build`）；实测 `modlens-mcp`（`:modlensExport`）或回退 `javap` 核对 `fg.deobf` 映射名，建立 `docs/api-notes.md` 并实测 `.claude/settings.json`
- [ ] `M1`：MVP（见 `SPEC.md` §4）

## 3. 已冻结接口与全局约定
- **平台**：Minecraft 1.20.1 + Forge + JDK 17 + Create 6.0+
- **真值缓存**：`docs/api-notes.md`（`M0-2` 建好 Gradle 并验证 `fg.deobf` 映射 jar 后建立）

## 4. 未决问题 / 重试三行记录
- 无
