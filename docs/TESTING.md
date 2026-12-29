# 验证记录 · Test notes

## 1.3.0 · 2026-12-30 · Minecraft 26.3 / 26.4

- 同一个 Fabric 客户端 JAR，JDK 25、Loader 0.20.1。Gradle 配方书 6009 项、身份 15 项、炫彩 75 项、马具 14 项。新增近白色装饰标记回归。
- 两版均在独立 Fabric 客户端回放原版配方书数据包，各 19 项。覆盖原料、嵌套展示、晚到和持续缺失的标签、截断包、非起源与切服，核对剩余字节、分组、标志和其他配方。两版背包时序回放各 477 项，13 组重复图标消失，11 组正常保留，另有两组同刻确认。26.4 使用 SlotWidget，保留原版点击和绘制入口。
- 26.3 搭配 Iris、Sodium、Item Zoomer 2.4.0、REI 启动，另测与 OR+ 10.5.0 同装自动停用。26.4 搭配 Iris 1.12.5、Sodium 0.9.4、Item Zoomer 2.4.0 beta，分别装 REI 26.4.827 或 JEI 32.5.0.18 启动。两版均到达主菜单，并在 OpenGL 下使用本地服包的函数库编译炫彩管线，验证图集及皮肤纹理注册。第三方包、测试素材和诊断代码不随 JAR 发布。
- **OE 与光影**　26.3 同装 Origins Enhanced 1.12.3、Iris 1.12.3 和 Sodium 0.9.4，以 Complementary Unbound r5.7.1 分别在 OpenGL 和 Vulkan 载入起源服包所用的函数库和测试材质。重载前后，宝箱、发光宝箱和气泡样本各只提交一次绘制，OE 重复接管次数为零。两个普通样本各进入 OE 一次。关闭光影后五个样本各进入 OE 一次。两种后端各 18 组同屏像素对照通过，覆盖不同摆放顺序、平移、旋转和投影轴。另通过 477 项同装背包检查。
- **26.4 光影**　同一光影包配合 Iris 1.12.5、Sodium 0.9.4，在 OpenGL 和 Vulkan 两端分别测试。重载前后均通过 16 种炫彩、6 种视角效果、普通与发光宝箱、174 个雕像部件（29 套配色）、皮肤纹理注册、头像缓存和 3 种罐壁的透明度、气泡及误匹配检查。两个后端分别完成 18 组炫彩像素对照。未取得匹配 26.4 的 OE 客户端，26.4 的 OE 同装仍待验证。
- **重载压力测试**　26.4 OpenGL 烘焙炫彩后立即重载时曾偶发客户端退出。只重载资源的对照组装与不装 OR Fixes 均通过 8 轮，只运行雕像、头像和罐壁检查也通过 8 轮。改为在开始重载前等待显卡完成图集绘制并清理旧资源。修订后连续 9 次重载均确认旧图集释放并通过完整检查。此处理限 26.4 的 OpenGL，且必须已使用炫彩图集。
- **26.3 重载限制**　在本机 AMD 显卡上，精简 Iris、Sodium 环境准备资源重载时偶发进程退出（0xC0000005），Vulkan 下即使移除 OR Fixes 和 OE 也能复现。使用完整 Fabric API 0.170.0、Java 25.0.5 和 OE 1.12.3，在每轮绘制后留出间隔，OpenGL、Vulkan 各连续重载 3 次通过。两组测试条件不同，尚不能确定根因。如遇到相同情况，建议先重启客户端切换资源包。
- 待实服复核各个装扮和捕捉网的姿态、开光影时的实际材质和命名雕像外观。服务端资源变化可能影响识别。

Both versions passed isolated recipe packet and inventory replays, title screen startup and GPU pipeline, atlas and skin texture checks. Item Zoomer was loaded with REI on 26.3 and separately with REI and JEI on 26.4. With OE 1.12.3 on 26.3, three affected samples drew once each without repeating the OE pass. Ordinary items continued to reach OE. With shaders off, all five samples reached OE. Each backend passed 18 paired pixel comparisons. On 26.4, shader tests ran without OE. An intermittent OpenGL exit after baking was addressed by releasing the atlas before a resource reload. The revised build passed nine consecutive reloads. Both versions were tested with Complementary Unbound r5.7.1 on OpenGL and Vulkan. On this AMD system a minimal 26.3 Iris and Sodium setup sometimes exited during resource reloads (0xC0000005). This also occurred on Vulkan with both OR Fixes and OE removed. With full Fabric API 0.170.0, Java 25.0.5, OE 1.12.3 and a delay between rendering and reloading, three consecutive reloads passed on each backend (OpenGL and Vulkan). The cause remains unknown. Live server visuals and OE on 26.4 remain unverified.


## 1.2.0 · Minecraft 26.3 · 2026-12-27

**实服验证**　在 Origin Realms 同装 Origins Enhanced 1.12.3。先验证同屏炫彩和冰霜天马马具，再用 1.2.0-dev.2 复测钻石矛连续拿放，确认原格残影已消失。正式 JAR 与这次实测的 JAR 逐项比对，60 个 class 及所有运行资源一致。只有 `fabric.mod.json` 的版本号和中英文说明变更。

**正式包检查**　JDK 25、Fabric Loader 0.20.1。Gradle 构建运行四组自动检查，配方书 6,009 项、物品身份与地址 15 项、炫彩 74 项、马匹模型与几何 14 项，合计 6,112 项。核对 15 个 Mixin、JAR 和 ZIP 的 CRC、内嵌 JAR 及 SHA-256。测试驱动、诊断文件、第三方模组和资源包均不随模组分发。

**联测**　OE 1.12.3、Iris 1.12.3、Sodium 0.9.4。使用正式包分别按操作顺序和记录的毫秒间隔回放，477 项检查通过。13 组晚到确认和 2 组边界时序均无重复绘制，11 组正常操作保持正常。Vulkan 加 Complementary Unbound r5.7.1 的 18 组同屏炫彩对照通过。OpenGL 与 BSL 的已知限制见下文。

**English**　Live testing alongside Origins Enhanced confirmed the finish and tack changes, then the rapid pickup fix on 1.2.0-dev.2. All 60 classes and runtime resources match the release, with only the version and description changed in `fabric.mod.json`. The release passed 6,112 build checks, 477 inventory replay checks and 18 Vulkan finish comparisons using Complementary Unbound r5.7.1.

## 1.2.0-dev.2 · 2026-12-27 · 连续拿放原格残影

**实服取样**　在独立实例中同装 OE 1.12.3 和 1.2.0-dev.1。同屏炫彩和冰霜天马已正常，快速拿起钻石矛时原格仍偶尔短暂显示。下方样本仅保留匿名的操作顺序、格号和间隔。26 次放下后同格拿回中，13 次拿起后才收到放下的槽位确认，原格回填至全量清空相隔 110～219 毫秒。11 次先收到并处理了确认。另外 2 次收发只差 1 毫秒，拿起包仍带旧状态号，单列边界样本。点击均走 PICKUP，部分附带 PICKUP_ALL。

**处理**　沿用背包主格、快捷栏、三行和六行箱子及潜影盒两侧的限制。仅跟踪左键整组放入空格后 350 毫秒内在原格取回的操作。服务器单格回包照常应用，只有同一界面、槽位、下一状态号、物品、数量、组件和光标都匹配时才暂时跳过该格图标，最迟在拿起 350 毫秒后恢复。光标、玩家背包、后续槽位或整窗同步都会解除遮挡。服务器仍决定实际物品，未拦截回包或添加点击。资源包、延迟或手势改变可能导致放弃处理。单次相同内容的拒绝若没有任何后续确认，图标最多延后到上述时限显示。

**离线回放**　[测试代码](../tests/pickup-replay/Replay.java)读取[匿名操作时序](../tests/pickup-replay/timing.txt)，用真实 Fabric 和 26.3 界面、点击、包处理与格子绘制方法，模拟连接、玩家和绘图输出。旧包重复图标为 13/13，边界 2/2。新版按顺序和原时间间隔回放均为 0/13、0/2，11 次正常对照通过。最终同装 OE、Iris 1.12.3、Sodium 0.9.4 共 477 项检查通过，覆盖服务器拒绝、同类不同组件、改数量、同物两件、状态号回绕、超时、换窗和菜单排除。单装、OR+ 10.3.0-dev.5 同装自动让位、原拖放回放、槽位锁、马具 22,440 项、Vulkan + Complementary Unbound r5.7.1 的 18 组炫彩图集对照及 Gradle 自测均通过。装包前核对同一 JAR 的 SHA-256。后续实服复测已确认该残影消失。

**复测**　使用本地 JDK 25、26.3 Fabric 运行库和测试依赖目录（Mockito Core 5.20.0、Byte Buddy 与 Agent 1.17.7、Objenesis 3.3）。设置下文的 ORFIX_INSTANCE 后运行 `python tests/pickup-replay/run.py pickup1 <测试依赖目录> --timed`。用 `--mod <jar>` 逐个附加本地客户端模组。用 `--old --subject <旧包>` 检验旧版。每次选用新目录名。测试代码与诊断文件不打入 Mod。

**English**　Rapidly picking a stack back up before the placement was acknowledged could briefly draw the item twice. The new code observes completed updates and only skips the matching slot icon for up to 350 ms from pickup. All server corrections still apply. Offline replay with OE, Iris and Sodium passed 477 checks. Live verification confirmed that the duplicate icon no longer appeared.

## 1.2.0-dev.1 · 2026-12-27 · 本地测试，未发布

此轮在隔离目录测试同屏炫彩、单格拖放及冰霜天马马具，保留原模组 ID 和与 OR+ 同装时自动停用的行为。

**构建**　JDK 25、Minecraft 26.3、Fabric Loader 0.20.1。Gradle 的 check 执行四个 Java 程序，普通 JUnit 任务按项目设置跳过。配方书 6,009 项、物品身份与服务器地址 15 项、炫彩 74 项、马匹模型和几何 14 项，共 6,112 项通过。核对 JAR 和 ZIP 的 CRC、包内 JAR、说明、14 个 Mixin 及依赖。没有打入探针、用户资源、第三方模组或 OR+ 类。

**对照结果**　以已发布的 1.1.0 及本地 1.2.0-dev.1 两个 JAR 分别回放。数字为出现异常的组数。

| 检查 | 1.1.0 | 1.2.0-dev.1 |
|---|---:|---:|
| 同屏炫彩，Vulkan 和 BSL | 10 / 18 | 0 / 18 |
| 背包单格拖放，重放既有点击和光标确认 | 5 / 16 | 0 / 16 |
| 箱子及潜影盒，模拟菜单同步 | 20 / 40 | 0 / 40 |

- **炫彩**　比较铬质、宝箱、虹彩、雪花、肥皂泡和气泡在平移、旋转和相机方向变化时的 GPU 图集。两种提交顺序都与各自单独绘制的结果比较，任一颜色或透明度通道差值超过 3 计为差异。60 帧内 1,800 次重复取样命中，同一场景保持 34 个槽位。填满图集后下一帧重新分配正常。
- **OE 兼容**　使用 Origins Enhanced 1.12.3+mc26.3。旧的 Mixin 类优先级仍让 OE 先收到请求，现将炫彩注入顺序设为 900。仅在测试驱动内统计 OE 绘制入口的调用次数。重载前后，已接管的三种样本每次向 OE 提交 0 次，两个普通样本各 1 次，每件物品最终只绘制一次。光影关闭时五个样本均正常传递。未模拟服务器握手。
- **拖放**　Fabric Knot 加载真实菜单与点击处理，模拟玩家、回包和锁定策略。分别在 REI 26.3.824、ItemLocks 1.3.15 同装及再加 OE 两种环境下，额外通过 1,728 个容器和 432 个背包组合。覆盖槽位锁拒绝、服务器纠正、多格分摊、切换界面、菜单按钮、其他服务器、装备及副手。
- **马具**　分别单装及加 OE，使用本机资源包的烟火之星模型树、马具模型和既有马匹部件记录，离线模拟姿态。两组各 22,440 项断言通过。覆盖原色、16 种炫彩的两种发光标记、头身相对转动、缰绳、普通马、预览、不同载具、零件隐藏、顺序变化和资源重载。取样包含真实模型和位置，骑乘及角度为模拟，未进行实服目测。

**隔离客户端**　使用同一成品，以下组合通过。除最后一行外，使用光影时为 Iris 1.12.3、Sodium 0.9.4。

| 环境 | 验证内容 |
|---|---|
| OpenGL，无 Iris，单装及另加 OE | 拖放和马具注入可用，光影绘制不接管 |
| Vulkan，OR+ 10.3.0 | 合集停用，新增三项均不接管 |
| Vulkan，OE，关闭光影 | 普通绘制和 OE 传递 |
| OpenGL，Complementary Unbound r5.7.1，缺少服包 | 维持原绘制 |
| Vulkan 与 OpenGL，OE，Complementary Unbound r5.7.1 | 资源重载、OE 调用次数、雕像、头像、罐壁、炫彩像素和压力测试 |
| Vulkan，BSL v8.2.09p2 | 资源重载、炫彩像素和压力测试 |
| OpenGL，BSL v8.2.09p2，Iris 1.11.7、Sodium 0.9.2 | 炫彩像素和压力测试 |

**未通过的组合**　OpenGL、BSL v8.2.09p2、Iris 1.12.3、Sodium 0.9.4 在本机 AMD RX 7900 XTX 环境下编译阴影顶点着色器时出现 max 函数重载歧义，Iris 退回原版渲染。1.1.0 和 1.2.0-dev.1 均可复现。未改动第三方着色器。此前 1.1.0 的 dist-gl 日志实际使用 Iris 1.11.7 和 Sodium 0.9.2，不能据旧记录推断新组合兼容。

**实服复测方法**　使用独立测试实例加入起源，与 OE 同装时确认同屏两件相同炫彩的反射和白边。左右键单格拖放并测试锁槽、商店和多格分摊。切换光影，观察原色和炫彩天马转头、骑乘、两马交错和资源重载后的笼头、马鞍及缰绳。

**English**　This local build passed 6,112 checks. The offline GPU comparison found 0 of 18 cases with mismatched views, down from 10 in 1.1.0. The isolated client verified OE submission order, fallback and reload. Simulated inventory and container replays found no duplicate cursors. Pegasus poses were simulated using local models. Live results from the follow-up build appear above. On the test machine BSL v8.2.09p2 failed to compile a shadow shader under OpenGL with Iris 1.12.3 and Sodium 0.9.4 on both mod versions. The same shader passed on Vulkan. Complementary Unbound r5.7.1 passed on both backends with OE.

## 1.1.0 · Minecraft 26.3 · 历史记录

运行 `./gradlew build` 或 Windows 下的 `.\gradlew.bat build`。构建在打包后的 JAR 上运行三组 Java 检查，无需安装 OR+ 或服务器资源包。Gradle 默认的 JUnit 任务已停用，以下三个任务直接挂在 `check` 下。

Run `./gradlew build` or `.\gradlew.bat build` on Windows. Three Java programs check the packaged JAR without OR+ or the server pack. The default JUnit task is disabled. These tasks run under `check`.

| Task | 覆盖范围 · Coverage | 通过 · Passed |
| --- | --- | ---: |
| `recipeBookSelfTest` | 材料、计数、可替代选项 · Ingredients, counts and alternatives | 6,009 |
| `identitySelfTest` | 物品身份 · Item identity | 6 |
| `finishSelfTest` | 材质标记和渲染逻辑 · Material markers and rendering logic | 56 |

### 隔离客户端 · Isolated clients

最终 JAR 通过了以下七组测试。使用 Fabric Loader 0.20.1、JDK 25 和离线测试身份。光影环境使用 Iris 1.12.3、Sodium 0.9.4。早期隐藏窗口测试在资源加载时曾间歇性退出（Windows 0xC0000005），原因尚未确定。最后一轮限制后台工作线程、使用串行 GC 和空音频设备。**未连接正式服务器进行画面对比。**

All seven cases below passed with the release JAR, Fabric Loader 0.20.1, JDK 25 and an offline test profile. Shader cases used Iris 1.12.3 and Sodium 0.9.4. Some earlier hidden-window runs exited during resource loading with Windows 0xC0000005. The cause remains undetermined. The final run used fewer background threads, serial GC and a null audio device. **No live-server visual comparison was performed.**

| Backend | Mode | 检查内容 · Checks |
| --- | --- | --- |
| Vulkan | `reload` | BSL 8.2.09p2，重载前后检查 · Before and after resource reload |
| OpenGL | `reload` | BSL 8.2.09p2，同上 · Same checks |
| OpenGL | `bare` | 仅 Fabric Loader 和测试探针 · No Iris or full Fabric API |
| Vulkan | `off` | Iris 关闭光影 · Shader pack disabled |
| OpenGL | `nopack` | 光影开启，缺少 OR 材质资源 · Shaders on, OR shader resources absent |
| Vulkan | `plus` | OR+ 10.0.0 同装，合集停用 · Standalone hooks disabled |
| Vulkan | `active` | Origins Enhanced 1.12.3 与 Complementary Unbound r5.7.1 · Coexistence test |

通过真实客户端加载光影，用模拟的渲染数据检查 16 个动态效果、6 个随视角变化的效果、29 组石材配色的 174 个雕像部件组合、三款罐子的贴图匹配及不匹配情况。头像检查覆盖正常、加载中及贴图已释放的缓存项。这些检查验证渲染调用和缓存行为，无法代替对服务器场景的目视检查。

The client loads a real shader pipeline. Synthetic inputs exercise 16 animated finishes, 6 view-dependent finishes, 174 statue part and palette combinations, and matching and mismatched textures for three containers. Portrait tests cover valid, pending and released textures. These checks inspect rendering calls and cache behavior. Actual server scenes still need visual inspection.

## 可选的本地复测 · Optional local smoke tests

`build.py` 是离线编译备选方案。测试脚本也用它读取本机已有的游戏运行库。需要 Python 3.10+、JDK 25 和一个已安装、含完整游戏 JAR 和依赖清单的 26.3 Fabric 实例。以下命令适用于 Windows。修改实例名和路径来匹配本机文件。每次测试使用新的用例名，结果写在 `build/verify-1.2.0/`。

`build.py` is an alternative offline build. The smoke harness uses it to locate existing game libraries. Supply Python 3.10+, a JDK 25 and a local Fabric 26.3 installation with a complete game JAR and library manifest. Adapt these Windows examples to your installation. Use a fresh case name each time. Results go under `build/verify-1.2.0/`.

```powershell
$env:ORFIX_MC_HOME = "$env:APPDATA\.minecraft"
$env:ORFIX_INSTANCE = "26.3+"
$env:ORFIX_TEST_TEMPLATE = "$env:ORFIX_MC_HOME\versions\$env:ORFIX_INSTANCE"
$env:JAVA_TOOL_OPTIONS = "-XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dmax.bg.threads=1 -XX:TieredStopAtLevel=1"
$env:ALSOFT_DRIVERS = "null"
.\gradlew.bat build
python tests/finish-smoke/run.py basic gl bare
# Directory with Mockito, Byte Buddy, its agent and Objenesis
python tests/pickup-replay/run.py pickup1 "C:\path\to\test-libs" --timed
```

光影用例会从模板的 `mods` 和 `shaderpacks` 读取相应文件。需加载服务器材质的用例还需将 `ORFIX_SERVER_PACK` 指向本机的服务器资源包。探针提取测试所需的着色器文件，views 用例还会提取少量样本贴图。可设置 `ORFIX_TEST_OE` 和 `ORFIX_TEST_PLUS` 指向各自的 JAR。使用 OR+ 时模板还需有 Fabric API 和 Mod Menu。测试文件、游戏资源和第三方模组不会打进发布包。

Shader cases read the matching mods and shader pack from the template’s `mods` and `shaderpacks` directories. For cases requiring OR shader resources, point `ORFIX_SERVER_PACK` at your local server pack. The harness uses shader includes and, for views, a small selection of test textures. Use `ORFIX_TEST_OE` and `ORFIX_TEST_PLUS` for their respective JARs. The OR+ case also needs Fabric API and Mod Menu in the template. Test fixtures, game resources and third-party mods stay out of the release.

```powershell
python tests/finish-smoke/run.py reload1 vk reload BSL_v8.2.09p2.zip
python tests/finish-smoke/run.py pixels1 vk views BSL_v8.2.09p2.zip
# Set ORFIX_TEST_OE to the local OE JAR for the next two cases.
python tests/finish-smoke/run.py withOE1 gl reload ComplementaryUnbound_r5.7.1.zip
python tests/finish-smoke/run.py withOE2 gl views ComplementaryUnbound_r5.7.1.zip
```
