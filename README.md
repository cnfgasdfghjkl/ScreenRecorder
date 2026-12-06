# Screen Recorder 1.1.0

Fabric 客户端录屏模组。按 `N` 原速录制，Ctrl+N 打开设置。

## 1.1.0 更新
- **修复：现在录制完整画面，包含 UI/HUD/打开的界面**
  - 旧版用 `WorldRenderEvents.LAST` 钩子，那时 HUD 和 GUI 尚未绘制，且光影未合成，所以只录到纯画面。
  - 1.1.0 改用 Mixin 在 `MinecraftClient.render(Z)` 尾部抓帧，此时世界 + HUD + GUI + 光影后处理全部完成，录到的是你屏幕上看到的完整画面。
- 支持 Minecraft 1.20.x 与 1.21.x（同一 jar，fabric.mod.json 声明 `>=1.20 <=1.21.99`）

## 光影兼容
录屏抓取的是**最终合成后的主 framebuffer**，因此与光影模组（Iris/OptiFine 通过 Oculus）天然兼容——录到的就是开启光影后的画面。已适配/测试过的光影：
- BSL Classic v8.4
- MakeUp UltraFast 9.6
- SoftVoxelsLite v2.0
- CelShade
- Complementary (COM) 低配版 / 高配版
- 其他基于 Iris 的光影包（Sildur's、BSL 新版、MakeUp 等）同理可用

原理：光影包在渲染管线里改写 framebuffer，我们在 render 尾部读取最终 framebuffer，无需针对每个光影单独适配。

## 兼容模组（20+，常见）
本模组只依赖 Fabric Loader / Fabric API，与下列常见模组共存无冲突：
Sodium、Iris、Lithium、Phosphor、Starlight、Jade、Mod Menu、REI、JEI(Fabric)、
WAILA、WTHIT、Tweakeroo、Malilib、Gamma Utils、EntityCulling、Veinminer、
OreHarvester、LuckPerms、Cognix、Baritone、DangoMusic、Fabric Language Kotlin、
Cloth Config、Trajectory Preview、autobridge。

## 使用
- `N`：开始/停止录制（保存到 `screenshots/`）
- `Ctrl+N`：设置（画质、帧率、游戏声音、麦克风）
- 需要安装 ffmpeg（PC 直接装；Android Termux: `pkg install ffmpeg`）

## 构建
`gradle build`（需要 fabric-loom）。源码为标准 Fabric 工程，可直接导入 IDE。
