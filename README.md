# OR 修复合集 · OR Fixes

**Minecraft Java 26.3 · Fabric Loader 0.20.1+ · Java 25 · Client · MIT**

[下载模组 / Download JAR](https://github.com/PolarN1ght/OR-Fixes/releases/download/v1.1.0/OR-Fixes-1.1.0-fabric-26.3.jar) · [发行页 / Releases](https://github.com/PolarN1ght/OR-Fixes/releases) · [English](#english) · [反馈 / Issues](https://github.com/PolarN1ght/OR-Fixes/issues)

## 中文

从 [起源助手 OR+](https://github.com/PolarN1ght/ORQoL) 独立出来的六项 Origin Realms 客户端修复。1.1.0 保留「OR 配方书修复」1.0.0 的功能，新增五项显示修复。

### 安装和升级

1. 关闭游戏。升级时先移出旧版 `OR-RecipeBookFix-1.0.0`。两个版本共用模组 ID `or_recipebook_fix`，只保留一个。已安装 OR+ 时合集会自动停用。
2. 将 [OR-Fixes-1.1.0-fabric-26.3.jar](https://github.com/PolarN1ght/OR-Fixes/releases/download/v1.1.0/OR-Fixes-1.1.0-fabric-26.3.jar) 放入当前实例的 `mods` 文件夹。分享包 ZIP 里的 JAR 与直接下载的相同，只需安装一次。服务器无需安装。
3. **配方书和头像**无需光影，也无需另装 OR+ 或完整 Fabric API。**炫彩、宝箱、雕像和罐壁**还需要对应版本的 Iris、Sodium、已启用的光影包和 Origin Realms 服务器资源包。关闭光影或缺少相应资源时，沿用原有渲染。

### 六项修复

| 修复 | 游戏里的变化 |
| --- | --- |
| 配方书 | 只带普通纸或木棍时，使用同一基础物品的自定义配方不再全部亮起。客户端按配方展示的物品身份、所需数量和可替代材料更新「可合成」标记和筛选。合成仍由服务器处理。 |
| 炫彩 | 开光影后，带炫彩的物品不再整件变成洋红色。恢复动态纹理、随视角移动的高光，以及肥皂和气泡的透明边缘。 |
| 宝箱材质 | 恢复 Origin Realms 宝箱的纹理细节、随视角变化的明暗和自发光层。只处理对应的 11 号效果，普通箱子保持原样。 |
| 玩家雕像 | 修复开光影后雕像消失或错位的问题。按正确位置拼回六个身体部件，支持指定玩家皮肤、默认皮肤、宽臂和细臂，并从服务器资源包读取 29 组石材配色。 |
| 透明罐壁 | 恢复冷冻罐、大脑罐、眼睛罐的半透明外壁，让内部物品和气泡可见。只在模型编号与贴图同时匹配时生效。 |
| 领域列表头像 | 翻页后再次遇到空白头像时，重新请求贴图已经失效的头像。保留正常缓存和正在加载的请求。使用同一皮肤缓存的其他界面也能受益。 |

### 兼容性与反馈

资源重载后会重建材质缓存。首次处理炫彩时可以在 `latest.log` 里搜索 `[OR-Fixes]`。如果服务器资源包更改了材质格式，部分效果可能需要适配。反馈时请附游戏版本、Iris 和 Sodium 版本、光影包名、图形后端和复现步骤，分享日志前请删去个人信息。

### 从源码构建

安装 JDK 25，在项目根目录执行下方命令。首次构建需要联网获取依赖。可安装 JAR 在 `build/loom/libs/`，分享包在 `build/loom/distributions/`。`-sources.jar` 供阅读源码使用。构建会运行三组自动检查。详见[测试说明](docs/TESTING.md)。

## English

OR Fixes is a standalone collection of six Origin Realms client fixes extracted from [OR+](https://github.com/PolarN1ght/ORQoL). Version 1.1.0 keeps the recipe book fix from OR RecipeBookFix 1.0.0 and adds five visual fixes.

### Install or upgrade

1. Close Minecraft. Remove the old `OR-RecipeBookFix-1.0.0` JAR before upgrading. Both versions use the same mod ID, `or_recipebook_fix`. If OR+ is installed, OR Fixes disables itself.
2. Put [OR-Fixes-1.1.0-fabric-26.3.jar](https://github.com/PolarN1ght/OR-Fixes/releases/download/v1.1.0/OR-Fixes-1.1.0-fabric-26.3.jar) in your instance’s `mods` folder. The optional ZIP contains the same JAR, this guide and the license. Install the JAR only, on the client.
3. **The recipe book and player heads** work without shaders, OR+ or the full Fabric API. **Finishes, crates, statues and glass containers** require compatible versions of Iris and Sodium, an active shader pack and the Origin Realms server resource pack. Without active shaders or the required resources, the renderer keeps its usual behavior.

### Six fixes

| Fix | What changes in game |
| --- | --- |
| Recipe book | Carrying plain paper or sticks no longer lights up every custom recipe built on that item. The craftable indicator and filter check the actual ingredients, quantities and alternatives shown in the recipe. The server still handles crafting. |
| Item finishes | Fixes items turning solid magenta with shaders on. Restores animated surfaces, highlights that move as you turn, and the translucent edges of soap and bubble finishes. |
| Crate textures | Restores surface detail, angle-dependent shading and glowing layers on Origin Realms crates that use finish 11. Ordinary chests are unaffected. |
| Player statues | Brings back missing or misplaced statues by positioning all six body parts correctly. Supports named and default skins, wide and slim arms, and 29 stone palettes read from the server pack. |
| Glass containers | Makes the walls of the Cryotank, Brain Jar and Eye Jar translucent again so the contents and bubbles stay visible. Both the model ID and the texture must match. |
| Realm list portraits | When you turn a page and a player head stays blank, the client retries the entry if its texture has been released. Valid skins and pending requests stay in the cache. This also helps other screens using the same skin cache. |

### Compatibility and reporting issues

A resource reload rebuilds the material cache. Look for `[OR-Fixes]` in `latest.log` after viewing a finished item. Changes to the server pack’s material format may require an update. When reporting a problem, include your Minecraft, Iris and Sodium versions, shader pack, graphics backend and reproduction steps. Remove personal information from logs before sharing.

### Build from source

With JDK 25 installed, run the following from the repository root. The first build downloads dependencies. The installable JAR goes to `build/loom/libs/` and the player ZIP to `build/loom/distributions/`. The `-sources.jar` is for reading the code. The build runs three sets of checks. See [testing notes](docs/TESTING.md).

```powershell
# Windows
.\gradlew.bat build
```

```sh
# macOS / Linux
./gradlew build
```

## 许可 · License

[MIT](https://github.com/PolarN1ght/OR-Fixes/blob/main/LICENSE) © 2026 dsh (OR+ / ORQoL)

本仓库公开独立版的全部源码、着色器适配代码、构建脚本和测试。Minecraft、服务器资源包、第三方模组和光影包均需另行获取。

The complete standalone mod source, shader integration, build scripts and tests are public. Minecraft, the server resource pack, third-party mods and shader packs are distributed separately.
