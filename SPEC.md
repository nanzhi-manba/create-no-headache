# SPEC.md — Create: No Headache（create-multiblocks 设计契约）

## 1. 定位与目标平台
- **目标版本**：Minecraft 1.20.1 + Forge 47.4.32（最低兼容 `[47.4,)`）+ JDK 17；机械动力 **Create 6.0.8+**（含独立包 Ponder / Catnip 与 Flywheel 1.0）
- **模组标识**：`mod_id` = `create_no_headache`，根包 `com.nanzhi.createnoheadache`
- 为机械动力添加数据驱动的多方块机器框架：动力走应力（SU），以并行 / 批量处理换效率，以少方块实体降卡顿。其他模组或数据包只写 JSON 即可注册新机器。

## 2. 模块
| 模块 | 职责 |
|---|---|
| 结构定义 | 读取 `data/<ns>/multiblock/*.json`；支持方块 / 标签匹配与水平旋转 |
| 控制器 | 校验并缓存成型状态、执行配方、空闲休眠 |
| 部件仓室 | 物品输入/输出、流体输入/输出、动力输入；通过 1.20.1 `ForgeCapabilities` + `LazyOptional` 对接管道 / 漏斗 / 传送带 |
| 动力 | 动力输入仓消耗应力；转速 → 处理速度，可用应力 → 并行数 |
| 配方 | 自有 `multiblock_processing` 配方类型，支持并行与批量产出 |
| 配方桥接 | 机器可声明 `accepts` 其他模组配方类型，直接复用其配方 |
| 集成 | JEI / EMI 配方页、Ponder 结构演示（均为可选依赖，隔离类加载） |

## 3. 结构 JSON（草案，`M1` 结束时冻结）
```json
{
  "controller": "create_no_headache:controller",
  "layers": [
    ["CCC", "CCC", "CCC"],
    ["C#C", "P P", "CKC"]
  ],
  "keys": {
    "C": { "tag": "create_no_headache:casing" },
    "P": { "part": ["item_input", "item_output", "fluid_input"] },
    "K": { "part": ["kinetic_input"] },
    "#": { "controller": true }
  },
  "recipe_types": ["create_no_headache:multiblock_processing"],
  "accepts": ["farmersdelight:cooking"],
  "stress_per_parallel": 64,
  "max_parallel": 16
}
```

## 4. MVP（`M1`）
1 种结构 + 控制器 + 物品输入/输出仓 + 动力输入仓 + 1 个 JSON 配方，`.\gradlew.bat build` 通过、游戏内可成型并产出。
暂不做：配方桥接、并行、流体、JEI、Ponder（`M2` 起逐项加入）。
