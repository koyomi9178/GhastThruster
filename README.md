# GhastThruster 1.3.1 · 乐魂双涡轮推进器

给成年乐魂装上双涡轮推进器，用熔炉燃料加速飞行。加装绳梯后，可以从地面爬上乐魂，也可以吊运船、竹筏和矿车。

**[下载 1.3.1 模组 JAR](https://github.com/koyomi9178/GhastThruster/raw/refs/heads/main/GhastThruster-1.3.1-fabric-26.4.1.jar)** · [查看合成配方](#安装与合成) · [操作方法](#操作) · [从源码构建](#从源码构建)

测试环境为 Minecraft Java 版 26.4.1、Fabric Loader 0.20.1、Fabric API 0.170.0+26.4.1 和 Java 25。

## 安装与合成

关闭游戏，备份存档。把旧版和名称中带有 `recipe-fix` 的 GhastThruster 文件移出该实例的 `mods` 文件夹，只放入一个新版 `GhastThruster-1.3.1-fabric-26.4.1.jar`。保留匹配的 Fabric API。源码 ZIP 无需放进游戏目录。

拿到任意一种原版乐魂挽具或火焰弹后，打开工作台的配方书，选中双涡轮推进器即可自动摆放已有材料。手动合成时依照下表。

| 工作台 | 左 | 中 | 右 |
| --- | --- | --- | --- |
| 上排 | 空 | 铜锭 | 空 |
| 中排 | 烈焰棒 | 乐魂挽具（任意颜色） | 烈焰棒 |
| 下排 | 空 | 火焰弹 | 空 |

![蓝色挽具在生存模式下合成双涡轮推进器](crafting.png)

下方材料的物品 ID 为 `minecraft:fire_charge`。岩浆膏和风弹都无法代替。成品仍使用带推进器标记和专用模型的红色挽具。各色挽具产出相同，原挽具的染色和自定义数据不会转移。建议用普通、未改装的挽具合成。

## 操作

- 手持推进器右键未装备挽具的成年乐魂。用煤炭等熔炉燃料右键加料，空手潜行右键查看余量。骑乘并输入方向或上升指令时会消耗燃料。
- 拿原版梯子潜行右键已装备挽具或推进器的乐魂。靠近绳梯后，按 W 或空格上爬，按 S 下爬，潜行松开。
- 拿拴绳潜行右键绳梯附近的船、竹筏或受支持的矿车。降至地面或水面附近后重复操作卸载。载具遇到障碍可能脱钩，起飞前请预留空间。
- 先卸货，再手持剪刀潜行右键拆梯，最后用剪刀普通右键拆推进器。

## 修复与验证

1.3.1 修复了旧 `recipe-fix` 版本导致世界加载失败的配方格式错误。新版保留 `jet:propeller` 配方 ID、成品标记及模型，使用 `#minecraft:harnesses` 标签支持全部 16 种原版挽具。获得挽具或火焰弹后就能解锁配方。

在隔离的生存模式测试世界和原世界副本中验证了加载、工作台取出成品、燃料、安装及拆卸。副本同时加载了 Xaero 小地图和世界地图。再次开启副本后，已解锁的配方可自动摆料。另用游戏的配方管理器验证了全部 16 种原版挽具。独立测试还覆盖了七类载具、带村民船只、物品迁移与模型渲染。未验证多人联机和跨维度吊运。

## 从源码构建

在 Windows 上准备 PowerShell 7、Node.js、JDK 25，以及上述已安装的游戏和 Fabric 环境。此源码包未附带游戏、第三方库或世界存档。`source/env.ps1` 默认读取 `%APPDATA%\.minecraft\versions\26.4.1-Fabric 0.20.1` 与 `runtime\java-runtime-epsilon\bin`。如果目录布局不同，请按本机情况调整。请从解压目录运行以下命令。

```powershell
$root = (Get-Location).Path
& "$root\source\turbine\build.ps1"
Set-Location -LiteralPath $root
```

构建生成 `source\GhastThruster-1.3.1-fabric-26.4.1.jar`。当前配方位于 `source/turbine/resources/data/jet/recipe/propeller.json`。较早的两份配方供物品迁移测试使用。以下为可选测试。

```powershell
$root = (Get-Location).Path
& "$root\client\check.ps1"
& "$root\source\turbine\artwork\smoke\run.ps1"
& "$root\source\turbine\artwork\smoke\transport.ps1"
Set-Location -LiteralPath $root
```

客户端测试会启动两次离线游戏，创建独立的 `validation-*` 文件夹，第一轮创建新世界并使用工作台，第二轮重开同一世界并验证配方书自动摆料。请让测试自动完成并退出。日志与截图保存在该文件夹。另两个测试的日志位于 `source/turbine/artwork/smoke`，成功时分别出现 `LOADER PASS` 和 `TRANSPORT PASS`。

本次发行 JAR 的 SHA-256 为 `A75AD6B53EB5D009179C2D4E5A6478D538A5CE38F23FDEE5EB074764DAC8D0A1`。重新构建会改变压缩包时间戳。
