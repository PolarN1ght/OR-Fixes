# 验证记录 · Test notes

## 1.1.0 · Minecraft 26.3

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

### 可选的本地复测 · Optional local smoke tests

`build.py` 是离线编译备选方案。测试脚本也用它读取本机已有的游戏运行库。需要 Python 3.10+、JDK 25 和一个已安装、含完整游戏 JAR 和依赖清单的 26.3 Fabric 实例。以下命令适用于 Windows。修改实例名和路径来匹配本机文件。每次测试使用新的用例名，结果写在 `build/verify-1.1.0/`。

`build.py` is an alternative offline build. The smoke harness uses it to locate existing game libraries. Supply Python 3.10+, a JDK 25 and a local Fabric 26.3 installation with a complete game JAR and library manifest. Adapt these Windows examples to your installation. Use a fresh case name each time. Results go under `build/verify-1.1.0/`.

```powershell
$env:ORFIX_MC_HOME = "$env:APPDATA\.minecraft"
$env:ORFIX_INSTANCE = "26.3+"
$env:ORFIX_TEST_TEMPLATE = "$env:ORFIX_MC_HOME\versions\$env:ORFIX_INSTANCE"
$env:JAVA_TOOL_OPTIONS = "-XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dmax.bg.threads=1 -XX:TieredStopAtLevel=1"
$env:ALSOFT_DRIVERS = "null"
.\gradlew.bat build
python tests/finish-smoke/run.py basic gl bare
```

光影用例会从模板的 `mods` 和 `shaderpacks` 读取相应文件。需加载服务器材质的用例还需将 `ORFIX_SERVER_PACK` 指向本机的服务器资源包。探针只提取测试所需的着色器文件。可设置 `ORFIX_TEST_OE` 和 `ORFIX_TEST_PLUS` 指向各自的 JAR。使用 OR+ 时模板还需有 Fabric API 和 Mod Menu。测试文件、游戏资源和第三方模组不会打进发布包。

Shader cases read the matching mods and shader pack from the template’s `mods` and `shaderpacks` directories. For cases requiring OR shader resources, point `ORFIX_SERVER_PACK` at your local server pack. The harness extracts the necessary shader includes for testing. Use `ORFIX_TEST_OE` and `ORFIX_TEST_PLUS` for their respective JARs. The OR+ case also needs Fabric API and Mod Menu in the template. Test fixtures, game resources and third-party mods stay out of the release.

```powershell
python tests/finish-smoke/run.py reload1 vk reload BSL_v8.2.09p2.zip
```
