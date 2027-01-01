# OR Fixes · OR 修复合集

**Minecraft Java 26.1.2 / 26.2 / 26.3 / 26.4 · Fabric Loader 0.20.1+ · Java 25 · Client · MIT**

[Download 1.4.2 / 下载 JAR](https://github.com/PolarN1ght/OR-Fixes/releases/download/v1.4.2/OR-Fixes-1.4.2-fabric-26.1.2-26.2-26.3-26.4.jar) · [Releases / 发行页](https://github.com/PolarN1ght/OR-Fixes/releases) · [中文](#中文) · [Issues / 反馈](https://github.com/PolarN1ght/OR-Fixes/issues)

## English

OR Fixes brings standalone Origin Realms client fixes from [OR+](https://github.com/PolarN1ght/ORQoL). **Version 1.4.2** covers all four game versions supported by Origins Enhanced (OE) 1.12.3 in one JAR. This update fixes wing colors and BSL compatibility and refreshes Jade and REI translations. See the [release notes](docs/releases/1.4.2.md).

### Install or upgrade

1. Close Minecraft and remove previous OR RecipeBookFix or OR Fixes JARs. Keep one copy of `or_recipebook_fix`. The mod disables itself when OR+ is installed.
2. Place `OR-Fixes-1.4.2-fabric-26.1.2-26.2-26.3-26.4.jar` in your client’s `mods` folder.
3. **The recipe book, portraits, inventory fixes and tack** work without shaders, OR+ or the full Fabric API. **Finishes, crates, statues and glass containers** require compatible versions of Iris and Sodium, Fabric resource loading (usually via Fabric API), an active shader pack and the Origin Realms server resource pack. Without active shaders or the required resources, the renderer keeps its usual behavior.

### Fixes

| Fix | What changes in game |
| --- | --- |
| Jade | Shows names and available icons for custom blocks, furniture and creatures. Recognized ores use the appropriate mining tool hint. |
| REI catalog | Browse 3,295 entries across 54 groups, including variants that share an ID. The search index follows your client language. The recipe book and inventory can add entries. Switching servers clears them. |
| REI lookups | Restores missing recipe displays. In the recipes or uses view, open Origin Catalog and click the button to query the server. Press Esc to cancel. |
| REI matching | Distinguishes server items that share a base item such as paper, keeping unrelated recipes and uses out of results. Ordinary item comparisons stay unchanged. |
| BuildPrint | Separates custom materials by name, icon, count and shortage. Assisted placement selects matching inventory items and a suitable face for the target axis. Carried supply uses the same identity checks when enabled. |
| Litematica | Counts custom materials separately. Pick block and Easy Place select matching stacks and respect axis changes when rotating a schematic. Plain paper and display icons do not count as building materials. |
| Missing recipe tags | Rechecks late display and ingredient tags on the client to avoid disconnects. Incomplete recipes stay out of the craftable list. Other recipes, groups and flags are preserved. |
| Capture net zoom | With Item Zoomer, shows the creature inside a filled net. Falls back to the normal item picture if the model is unavailable. |
| Cosmetic previews | With Item Zoomer and either REI or JEI, hover a supported token in the browser or auction house to see hats, back accessories, balloons and held items on a preview avatar. Your equipment stays unchanged. |
| Rapid pickups | When you place a whole stack into an empty slot and immediately pick it back up with the left button, a late placement confirmation can briefly duplicate the icon. The fix skips drawing this copy for up to 350 ms. All clicks and server updates still apply. |
| Single-slot drags | Prevents a ghost item remaining on the cursor after a drop in the inventory, hotbar, single and double chests or shulker boxes. Preserves slot locks, multi-slot distribution and server corrections. Skips recognized custom menus. |
| Frozen Pegasus | Aligns visible bridles, saddles and reins with the animated head and body, preserving dyes and finishes. Requires the server models. Ordinary horses and menu previews stay unchanged. |
| Recipe book | Carrying plain paper or sticks no longer lights up every custom recipe built on that item. The craftable indicator and filter check the actual ingredients, quantities and alternatives shown in the recipe. The server still handles crafting. |
| Item finishes | Corrects blue wing textures with anisotropic filtering and a BSL entity shader compile error on AMD OpenGL. Fixes items turning solid magenta with shaders on. Supports the updated pack, limits retries and excludes near-white decorations. Restores animated surfaces. Chrome, crate, pearl, snow, soap and bubble now use the correct view for each visible instance, including transparent edges. |
| Crate textures | Restores surface detail, angle-dependent shading and glowing layers on Origin Realms crates that use finish 11. Ordinary chests are unaffected. |
| Player statues | Brings back missing or misplaced statues by positioning all six body parts correctly. Supports named and default skins, wide and slim arms, and 29 stone palettes read from the server pack. |
| Glass containers | Makes the walls of the Cryotank, Brain Jar and Eye Jar translucent again so the contents and bubbles stay visible. Both the model ID and the texture must match. |
| Realm list portraits | When you turn a page and a player head stays blank, the client retries the entry if its texture has been released. Valid skins and pending requests stay in the cache. This also helps other screens using the same skin cache. |

### Compatibility and reporting issues

Tag recovery, zoom previews, inventory and tack fixes and the new integrations target `play.originrealms.com` and `spectrum.originrealms.com` on the default port. OE and the supported companion mods are optional. Install matching versions with their own dependencies. Placement and material selection follow the host mod’s settings and actions. Unknown materials do not count as matches.

All four versions were tested with OE 1.12.3. On 26.1.2 and 26.2 the shader tests used Iris 1.11.4, Sodium 0.9.2 and OpenGL. Vulkan did not activate the shader pipeline on 26.2. If resource reloads cause exits, restart the client to change packs. See [test notes](docs/TESTING.md).

A resource reload rebuilds the material cache. Look for `[OR-Fixes]` in `latest.log` after viewing a finished item. Changes to the server pack’s material format may require an update. When reporting a problem, include your Minecraft, Iris and Sodium versions, shader pack, graphics backend and reproduction steps. Remove personal information from logs before sharing.

### Build from source

With JDK 25 and Git installed, run the following from the repository root. The first build downloads dependencies and all four official clients. The build applies the patches in `src/compat/` in a temporary directory to generate separate 26.2 and 26.1.2 adapters. The 26.4 adapter lives in `src/mc264/java`. The installable JAR goes to `build/loom/libs/` and the player ZIP to `build/loom/distributions/`. The `-sources.jar` is for reading the code. The build runs five sets of checks. See [testing notes](docs/TESTING.md).

```powershell
# Windows
.\gradlew.bat build
```

```sh
# macOS / Linux
./gradlew build
```

### License

[MIT](https://github.com/PolarN1ght/OR-Fixes/blob/main/LICENSE) © 2026 dsh (OR+ / ORQoL)

The complete standalone mod source, shader integration, build scripts and tests are public. Minecraft, the server resource pack, third-party mods and shader packs are distributed separately.

## 中文

从 [起源助手 OR+](https://github.com/PolarN1ght/ORQoL) 独立出来的 Origin Realms 客户端修复合集。**1.4.2** 用同一个 JAR 支持 Origins Enhanced（OE）1.12.3 对应的四个游戏版本，修复翅膀偏色与 BSL 光影兼容问题，并同步 Jade 和 REI 译名。详见[双语更新说明](docs/releases/1.4.2.md)。

### 安装和升级

1. 关闭游戏。移出旧版 OR RecipeBookFix 或 OR Fixes。各版共用模组 ID `or_recipebook_fix`，只保留一个。已安装 OR+ 时合集会自动停用。
2. 将 `OR-Fixes-1.4.2-fabric-26.1.2-26.2-26.3-26.4.jar` 放入当前实例的 `mods` 文件夹。仅安装在客户端。
3. **配方书、头像、物品残影和马具**无需光影，也无需另装 OR+ 或完整 Fabric API。**炫彩、宝箱、雕像和罐壁**还需要对应版本的 Iris、Sodium、Fabric 资源加载支持（通常由 Fabric API 提供）、已启用的光影包和 Origin Realms 服务器资源包。关闭光影或缺少相应资源时，沿用原有渲染。

### 修复范围

| 修复 | 游戏里的变化 |
| --- | --- |
| Jade 识别 | 看向起源自定义方块、家具和生物时，显示对应的名称与可用图标。对已识别的矿石，Jade 可按实际矿石显示采集工具提示。 |
| REI 起源图鉴 | 连入起源后按 54 个分组显示 3,295 项基础图鉴，包括同一 ID 的不同款式。按游戏语言切换中英文索引。服务器配方书和背包物品可补充新条目，切服时清理。 |
| REI 配方与用途 | 补回同步时遗漏的配方。在配方或用途界面的「起源图鉴」中点击按钮查询服务器，按 Esc 取消。 |
| REI 物品匹配 | 区分同样由纸张等物品表示的不同起源物品，减少查询配方或用途时混入无关结果。保留普通物品原有的比较规则。 |
| BuildPrint | 材料表分开显示起源方块的名称、图标、数量和缺口。辅助放置时按方块身份从背包选材，按目标轴向选择放置面。启用随身取材时按相同规则识别材料。 |
| Litematica | 材料表按起源方块统计库存。选取方块和轻松放置时匹配真实材料，随投影旋转修正原木等方块的轴向。不会把普通纸张或预览图标当成建材。 |
| 配方标签缺失 | 在应用配方书时重查晚到的原料和展示标签，避免因缺标签断线。仍不完整的配方暂不计为可合成，保留其他配方、分组和提示。 |
| 捕捉网放大 | 使用 Item Zoomer 查看有生物的捕捉网时显示可识别的生物。缺少模型时保留原物品图。 |
| 装扮试穿 | 使用 Item Zoomer 搭配 REI 或 JEI，在查询列表或拍卖行悬停装扮代币，预览帽子、背饰、气球与手持装扮，不改动玩家装备。 |
| 连续拿放 | 左键放下整组物品再立刻拿回时，避免迟到的确认让原格短暂出现相同图标。只影响显示，最长 350 毫秒。点击和服务器纠正照常处理。 |
| 单格拖放 | 在背包主格、快捷栏、三行或六行箱子、潜影盒放下物品，避免光标留下同一物品的残影。保留多格分配、锁槽和服务端纠正，排除已识别的服务器菜单。 |
| 冰霜天马 | 让可见的笼头、马鞍和缰绳跟随冰霜天马的头和身体，保留原色、炫彩和染色。识别依赖当前起源资源包，普通马和菜单预览保持原样。 |
| 配方书 | 只带普通纸或木棍时，使用同一基础物品的自定义配方不再全部亮起。客户端按配方展示的物品身份、所需数量和可替代材料更新「可合成」标记和筛选。合成仍由服务器处理。 |
| 炫彩 | 修复各向异性过滤下翅膀偏蓝，以及 AMD OpenGL 上 BSL 实体着色器编译失败的问题。 开光影后，带炫彩的物品不再整件变成洋红色。兼容新版服包并限制失败重试，避免把蛛网帘和悬挂秋叶误识别成炫彩。恢复动态纹理和透明边缘。同屏多件物品各自计算铬质反射、宝箱亮度、虹彩颜色、雪花位置、肥皂泡和气泡的高光与描边。 |
| 宝箱材质 | 恢复 Origin Realms 宝箱的纹理细节、随视角变化的明暗和自发光层。只处理对应的 11 号效果，普通箱子保持原样。 |
| 玩家雕像 | 修复开光影后雕像消失或错位的问题。按正确位置拼回六个身体部件，支持指定玩家皮肤、默认皮肤、宽臂和细臂，并从服务器资源包读取 29 组石材配色。 |
| 透明罐壁 | 恢复冷冻罐、大脑罐、眼睛罐的半透明外壁，让内部物品和气泡可见。只在模型编号与贴图同时匹配时生效。 |
| 领域列表头像 | 翻页后再次遇到空白头像时，重新请求贴图已经失效的头像。保留正常缓存和正在加载的请求。使用同一皮肤缓存的其他界面也能受益。 |

### 兼容性与反馈

标签补救、放大预览、单格拖放、连续拿放、马具和新增的模组联动针对 `play.originrealms.com` 与 `spectrum.originrealms.com` 的默认端口。OE 和各联动模组均为可选，按你的游戏版本安装所需模组及其前置。投影放置和取材沿用投影模组的开关及操作，未识别的材料不会当作匹配物品使用。

四版均已与 OE 1.12.3 同装测试。26.1.2 和 26.2 测试使用 Iris 1.11.4、Sodium 0.9.2 和 OpenGL。26.2 的 Vulkan 测试未启用光影管线。部分设备在资源重载时可能退出，建议先退出游戏再切换资源包。详见[测试记录](docs/TESTING.md)。

资源重载后会重建材质缓存。首次处理炫彩时可以在 `latest.log` 里搜索 `[OR-Fixes]`。如果服务器资源包更改了材质格式，部分效果可能需要适配。反馈时请附游戏版本、Iris 和 Sodium 版本、光影包名、图形后端和复现步骤，分享日志前请删去个人信息。

### 从源码构建

安装 JDK 25 和 Git，在项目根目录执行下方命令。首次构建需要联网获取依赖和四版官方客户端。构建脚本在临时目录应用 `src/compat/` 中的补丁，为 26.2 与 26.1.2 分别生成独立的代码。26.4 的适配层位于 `src/mc264/java`。可安装 JAR 在 `build/loom/libs/`，分享包在 `build/loom/distributions/`。`-sources.jar` 供阅读源码使用。构建会运行五组自动检查。详见[测试说明](docs/TESTING.md)。

```powershell
# Windows
.\gradlew.bat build
```

```sh
# macOS / Linux
./gradlew build
```

### 许可

[MIT](https://github.com/PolarN1ght/OR-Fixes/blob/main/LICENSE) © 2026 dsh (OR+ / ORQoL)

本仓库公开独立版的全部源码、着色器适配代码、构建脚本和测试。Minecraft、服务器资源包、第三方模组和光影包均需另行获取。
