# docs/api-notes.md — Create: No Headache 已核实外部 API 真值缓存

> 仅由主控维护，控制在 80 行内；每条真值注明本地来源，写代码前先查本文件，再查 `javap` / `modlens-mcp`。

## 1. 构建与依赖真值（来源：`.\gradlew.bat dependencies --configuration compileClasspath`）
- **构建链**：Gradle `8.10.2` + ForgeGradle `[6.0.24,6.2)`（JDK 21 Daemon + JDK 17 Toolchain `D:\JDK\jdk-17.0.21.1+2`）
- **Forge**：`net.minecraftforge:forge:1.20.1-47.4.32_mapped_official_1.20.1`（`mods.toml` 下限 `[47.4,)`）
- **Create 6.0.8**：`com.simibubi.create:create-1.20.1:6.0.8-291:slim`（`transitive = false`，`maven.createmod.net`）
- **Ponder / Catnip**：`net.createmod.ponder:Ponder-Forge-1.20.1:1.0.91`（`maven.createmod.net`）
- **Flywheel 1.0**：API `dev.engine-room.flywheel:flywheel-forge-api-1.20.1:1.0.5`（`compileOnly`），实现 `flywheel-forge-1.20.1:1.0.5`（`runtimeOnly`）
- **Registrate**：`com.tterrag.registrate:Registrate:MC1.20-1.3.3`（`maven.tterrag.com`）
- **MixinExtras**：`io.github.llamalad7:mixinextras-forge:0.4.1`（`runtimeOnly`，Create 6.0.8 有 9 个 Mixin 依赖它且 `:slim` 未内嵌）

## 2. 本地已映射（Mojang 名）JAR 与查证方式
- `fg.deobf` 产物目录：`C:\Users\ZLK\.gradle\caches\forge_gradle\deobf_dependencies\`
  - Create 映射包：`...\com\simibubi\create\create-1.20.1\6.0.8-291_mapped_official_1.20.1\create-1.20.1-6.0.8-291_mapped_official_1.20.1-slim.jar`
- 查签名命令：`& 'D:\JDK\jdk-17.0.21.1+2\bin\javap.exe' -cp <mapped_jar> <FQCN>`（实测全部为 Mojang 名，无 `m_xxxx_` SRG 混淆名）
- 按需反编译查实现：通过 `mcp-modlens.json`（已 `.gitignore`）挂载 `modlens-mcp`，使用 `C:\Users\ZLK\.modlens\data\modlens.db`（Create `6.0.8` 为 dbId=`1`，Vineflower `1.10.1` 已缓存）
- 实测边界：`:modlensExport` 仅完整支持 ModDevGradle 2.x（ForgeGradle 6 导出的 zip 缺 `META-INF/MANIFEST.MF`）；本仓统一用上述 `javap` 查映射包 + `modlens ingest` 反编译（无需生成易被 `clean` 清掉的 `build/api-classes.txt`）

## 3. Create 6.0.8 已核实关键包与签名（来源：本地 `javap` & `modlens` 反编译）
- **应力注册（Create 6.0 新包，非 0.5.1 旧包）**：`com.simibubi.create.api.stress.BlockStressValues`
- **护目镜提示接口**：`com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation`、`IHaveHoveringInformation`
- **Catnip / Flywheel 1.0 / Lang**：`net.createmod.catnip.*`、`dev.engine_room.flywheel.lib.visualization.VisualizationHelper`、`com.simibubi.create.foundation.utility.CreateLang`
- **`com.simibubi.create.content.kinetics.base.KineticBlockEntity`**（继承 `SmartBlockEntity`）：
  - 构造：`KineticBlockEntity(BlockEntityType<?>, BlockPos, BlockState)`
  - 关键可覆写方法：`initialize()`、`tick()`、`getStressConfigKey()`、`calculateStressApplied()`、`calculateAddedStressCapacity()`、`onSpeedChanged(float)`、`updateFromNetwork(float, float, int)`、`write(CompoundTag, boolean)`、`needsSpeedUpdate()`

## 4. Forge 1.20.1 关键入口（来源：Forge 47.4.32 MDK 实编）
- 主类构造：`public CreateNoHeadache(FMLJavaModLoadingContext context)`（`@Mod("create_no_headache")`）
- 能力系统：必须用 1.20.1 `ForgeCapabilities` + `LazyOptional<T>`（禁止 1.21 `BlockCapability` / `DataComponents`）
