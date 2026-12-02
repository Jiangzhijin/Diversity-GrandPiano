# Diversity GrandPiano · 音乐厅乐器 Mod

![项目功能示意图，非游戏实拍](docs/images/overview.svg)

在 Minecraft 中放置大型三角钢琴、架子鼓与舞台音响，用电脑键盘、鼠标、MIDI 乐器或 DualSense 演奏，并用连接线搭建具有空间方向感的舞台系统。

**Minecraft Java 1.21.1 · NeoForge 21.1.265+ · Java 21 · 测试版 0.6.0**

## 画廊与功能

<img src="src/main/resources/assets/grandpiano/textures/item/drums.png" width="192" height="192" alt="项目实际鼓组物品图标" />

上图为项目实际鼓组物品图标；页首为功能示意图，不是游戏实拍。模型由原生网格在游戏中绘制。

- **大型三角钢琴**：约 5×5 格占地，曲面琴身、开启琴盖、琴凳、88 键动画、击弦机构、弦列与踏板响应。
- **架子鼓**：鼓腔、鼓皮、调音螺栓、镲片、支架、底鼓踏板和鼓凳，支持击打动画与独立鼓垫界面。
- **多种输入**：键盘、鼠标、Java Sound MIDI；架子鼓支持 GLFW 标准手柄映射并优先选择 DualSense。
- **演奏体验**：入座自动第三人称，离开恢复视角；F4 隐藏面板后仍可演奏；包含简体中文界面。
- **舞台系统**：连接线实际连接乐器与音响，多只音响依据 MC 坐标、玩家视角、距离与朝向形成空间立体声。
- **声场近似**：双耳时间差、声像平滑、高频吸收、方块遮挡及早期反射；提供耳机／桌面音响两种模式。
- **生存合成**：钢琴、架子鼓、音响和连接线均有配方及掉落。

## 安装

从 [仓库内测试成品](dist/grandpiano-0.6.0.jar) 下载 JAR（打开文件页后选择 Download raw file），放入对应 Minecraft 实例的 `mods` 目录。避免同时安装多个版本。无需额外乐器 Mod。

创造模式「功能方块」中获取，或使用：

```mcfunction
/give @s grandpiano:piano
/give @s grandpiano:drums
/give @s grandpiano:speaker
/give @s grandpiano:cable 64
```

乐器需要空旷的 5×5 区域。右键乐器或琴凳入座，Esc 离开。连接线需连续、面相邻地连接乐器占地边缘与音响；没有连接音响时由乐器本体发声。

## 操作

| 功能 | 操作 |
|---|---|
| 显示／隐藏面板 | F4 或界面按钮 |
| 切换耳机／桌面音响模式 | V 或输出模式按钮 |
| 钢琴白键 | `Q W E R T Y U I O P [ ] \` |
| 钢琴黑键 | `2 3 5 6 7 9 0 =`、退格 |
| 切换八度／延音 | Z、X／空格 |
| 琴盖开合 | C、界面按钮，或站立时潜行右键 |
| 鼓组 | Q 底鼓、W 军鼓、E 闭镲、R 开镲、T/Y/U 嗵鼓、I 强音镲、O 叮叮镲 |
| 鼓组额外底鼓 | 空格 |
| MIDI | 在界面循环选择输入设备 |

DualSense：× 军鼓、○ 闭镲、□ 低嗵鼓、△ 强音镲；L1 开镲、R1 叮叮镲、L2 底鼓、R2 军鼓；L3/R3 中／高嗵鼓；Create 隐藏面板，Options 离开。无需振动或自适应扳机功能。

## 合成材料

| 物品 | 材料 |
|---|---|
| 钢琴 | 黑色混凝土、铁锭、石英、金锭 |
| 架子鼓 | 铁锭、音符盒、铜锭 |
| 音响 | 黑色羊毛、红石、音符盒 |
| 8 个连接线 | 铜锭、红石 |

准确布局见 [配方目录](src/main/resources/data/grandpiano/recipe)。

## 构建与验证

macOS / Linux：

```sh
chmod +x gradlew
./gradlew build
./gradlew stageAudioCheck
./gradlew audioCheck
./gradlew runClient
```

Windows 使用 `gradlew.bat`。首次构建需要联网。产物位于 `build/libs/`；`audioCheck` 会实际播放短暂和弦。

`stageAudioCheck` 验证声像、衰减、双耳延时及遮挡参数。`test` 允许没有 JUnit 测试，因此 build 成功不代表游戏内或硬件测试已通过。`ClientSmoke` 为独立开发世界的回归检查，会重建指定坐标区域，只能在可丢弃测试世界使用。普通 `runClient` 不会自动启用它。

`tools/macos_launcher.py` 是原开发机专用辅助工具，包含固定的 Java 路径和 NeoForge artifact 名称；移机优先使用 Gradle 启动。

## 验证边界与已知限制

历史开发检查已覆盖构建、音频设备、声场参数、四种配方加载、连线／断线、座位和视角恢复、琴键／延音／琴盖、鼓组独立界面及隐藏面板后演奏。DualSense 曾被 macOS 与 GLFW 实际识别且映射有效；具体按压手感与延迟仍需实机确认。

- 钢琴与鼓组是原创合成音源，没有提取雅马哈音色。Yamaha P-225 的实琴输入与音色匹配尚未验收。
- 真实多人联机、其他操作系统输入兼容性尚未完整验收；联机设计要求服务器和相关客户端安装 Mod。
- 输出为双声道；游戏内多声源不等于真实 5.1／7.1 硬件独立通道。
- 声场是有界几何采样与双耳近似，不是完整声线追踪、材料声学仿真或实测 HRTF。
- 线缆目前为固定十字外观，路由最多扫描 512 个候选位置。

## 项目结构与授权

实现位于 `src/main/java/dev/weiran/grandpiano`，模型和语言资源位于 `src/main/resources`，检查位于 `src/test/java`。

基于 NeoForge 官方 MDK，保留 [模板许可证](TEMPLATE_LICENSE.txt)；Minecraft / Mojang 映射仍适用其各自条款。项目沿用仓库现有的 [MIT 许可证](LICENSE)。没有复制 MIMI / Music Maker 的代码或素材。
