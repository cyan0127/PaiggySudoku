# PaiggySudoku v0.2.0 UI 改动说明（开发交付版）

> 基线：仓库 `cyan0127/PaiggySudoku` 的 `main`（`7d5c3f2`），当前 `versionName = "0.1.2"`、`versionCode = 3`。
> 设计稿：Figma [PaiggySudoku · v0.1.2](https://www.figma.com/design/Qoidkn84sCXgvXwIh16SKT?node-id=7-2)，页面 `7:2`「V2 完整方案 · 淺深對比 (v0.1.2)」。
> 界面文案一律沿用仓库 `values-zh-rTW/strings.xml` 的繁体原文，本文中以「」原样引用。
> 设计稿尺寸基准：412 × 915 dp（1 dp = 1 px）。

---

## 1. GitHub Flow 与版本号建议

### 1.1 现状核对

| 项目 | 现状 |
|---|---|
| `app/build.gradle.kts` | `versionName = "0.1.2"`，`versionCode = 3` |
| Git 标签 | `v0.1.1`、`v0.1.2` |
| GitHub Releases | `v0.1.1`（2026-12-10 00:10 SGT）、`v0.1.2`（2026-12-10 09:22 SGT） |
| 分支 | `main`（默认）、`docs/device-qa-checklist` |
| 流程约定 | `docs/GITHUB_FLOW.md`：`main` 长期分支 + 短期主题分支（`feat/`、`fix/`、`docs/`、`chore/`）→ PR → 合并 → 从 `main` 打 `vMAJOR.MINOR.PATCH` 标签并发布 Release |

### 1.2 建议：本次发布 **v0.2.0**

- `versionName = "0.2.0"`
- `versionCode = 4`
- 标签 `v0.2.0`

**理由：**

1. SemVer 中 `PATCH` 只用于向后兼容的问题修复。本次是一次完整的 UI/UX 改版：首页结构重做、独立难度页下线、游戏页信息层级调整、全套深色模式配色统一、弹窗主次按钮调整。这些是用户可感知的功能与体验变化，属于 `MINOR`。
2. 仍处于 `0.x` 阶段，`MINOR` 递增（`0.1.x → 0.2.0`）正是 0.x 版本表达“有明显改动但尚未 1.0”的常规做法。
3. `0.1.3` 会让人以为只是修 bug，与本次改动的性质不符。
4. `versionCode` 必须单调递增，从 3 升到 4。

### 1.3 建议流程（GitHub Flow）

```bash
git checkout main && git pull origin main
git checkout -b feat/ui-v2-redesign
# 开发（建议按本文第 4 节拆成几个小 PR，或在同一分支分多次提交）
# 发布前：app/build.gradle.kts 改为 versionName = "0.2.0"、versionCode = 4
# 开 PR → feat/ui-v2-redesign → main，自查 + 验收清单（第 5 节）
# 合并后从 main 打标签：
git checkout main && git pull origin main
git tag -a v0.2.0 -m "v0.2.0"
git push origin v0.2.0
# 发布 GitHub Release v0.2.0，并附上 APK / AAB
```

---

## 2. 本次范围锁定

### 2.1 本期要做

- V2 浅色 / 深色全套界面落地（14 个浅色 + 14 个深色画面，共 28 张，含新增的启动页，见 4.A）。
- 启动页改为与首页一致的无圆形立绘，浅色 / 深色各一套（见 4.G）。
- 应用桌面图标统一更换为浅色 test Logo（见 4.H）。
- 修复深色模式配色不统一（硬编码浅色紫、浅色冲突色）。
- Logo 过渡方案（见 2.2）。

### 2.2 Logo 过渡方案

- 本次先用仓库 `logo/test/` 里的两张图：
  - `logo/test/PaiggySudoku.png`（浅色）→ 替换 `app/src/main/res/drawable/logo_paiggy.png`
  - `logo/test/PaiggySudoku_Drak.png`（深色，文件名原文如此）→ 替换 `app/src/main/res/drawable/logo_paiggy_dark.png`
- 现状问题：`logo_paiggy.png` 与 `logo_paiggy_dark.png` 的 SHA1 相同（`0176bfeb…`），即深色图是浅色图的副本（`docs/DARK_LOGO.md` 也写明这一点）。深色模式下首页会出现一块亮白色的圆形底。
- 处理要求：
  - 两张 test 图都是 1024 × 1024，边缘底色分别正好是 `#F7F3EB`（浅）和 `#1C1820`（深）。把接近底色的边缘像素统一到底色，并裁掉多余留白，避免出现色块边界。设计稿中使用的就是这样处理后的版本。
  - 首页立绘**不再做圆形裁切**（去掉 `clip(CircleShape)`），完整展示立绘。
- 正式的照片手绘版完成后，另开 PR 替换，不在本期范围。

### 2.3 字体

- 本期**不引入**任何字体文件，不新增 `res/font/`。
- 继续使用当前系统默认字体（`FontFamily.Serif` / `FontFamily.SansSerif`，见 `ui/theme/Type.kt`）进行测试。
- 设计稿中使用 Noto Serif TC / Noto Sans TC 仅为排版示意，不作为本期字体要求。

### 2.4 本期维持原样（已记录到讨论）

- **每日挑战玩法**：本期玩法不变。首页只做视觉降权（移到「日常練習」主卡下方），逻辑不变。玩法想法留到下个版本，见讨论（待发布）：「每日挑战玩法与卡片信息优化（下个版本）」。
- **纪念向定制成就**：本期 12 个成就不变。纪念向成就想法放到二期，见讨论（待发布）：「纪念向定制成就想法（二期）」。
- 说明：截至本文撰写时，这两条讨论尚未发布到仓库（当前连接的 GitHub 工具没有创建 Discussion 的能力），所以上面暂时没有链接。发布后请把链接补到这里。

---

## 3. 设计 Token 对照表

| Token | Light | Dark | 说明 |
|---|---|---|---|
| 背景 Background | `#F7F3EB` | `#1C1820` | 不变 |
| 卡片 / 浮层表面 Surface | `#FCFAF6` | `#25202A` | 卡片、弹窗、下拉触发区 |
| 主色 Primary | `#6D5D8C` | `#8E82A8` | 浅色由 `#7B6B9A` 调整为 `#6D5D8C`，在 `#F7F3EB` 上对比度 5.28:1（原 `#7B6B9A` 为 4.30:1） |
| 强调 / 玩家填入数字 Accent | `#6D5D8C` | `#A99BC8` | 深色下用于玩家数字、图标描边、选中态文字 |
| 正文文字 On background | `#3A2F4A` | `#B8B0C6`（棋盘题目数字 `#E4DFEC`） | |
| 次要文字 Secondary text | `#5E546E` | 约 `#A79FB6` | 说明文字、未解锁成就 |
| 主按钮文字 On primary | `#F7F3EB` | `#1C1820` | |
| 冲突底 Conflict background | `#F5E6E6` | `#3A2828` | |
| 冲突文字 Conflict text | `#B85C5C` | `#D48A8A` | 深色目前错误地使用了浅色的 `#B85C5C`（见 4.B） |
| 暂停遮罩 Pause overlay | `#EFE9DC` | `#25202A` | 浅色比背景略深、偏暖，不刺眼；描边浅 `#7B6B9A` 22%，深 `#8E82A8` 26% |
| 下拉菜单底 Dropdown menu | `#FBF8F2` | `#2A2431` | 暖米底，不用纯白 |
| 下拉选中项 Selected option | `#6D5D8C` 11% | `#8E82A8` 17% | |
| 细描边 Hairline | `#7B6B9A` 20% 或 `#3A2F4A` 12–14% | `#8E82A8` 22–28% | |
| 版本号文字 | `#5E546E`（不叠加透明度） | 次要文字色（不叠加透明度） | 对比度需 ≥ 4.5:1 |

---

## 4. 逐模块开发改动清单

### A. 设计稿索引

Figma：https://www.figma.com/design/Qoidkn84sCXgvXwIh16SKT?node-id=7-2

| # | 画面 | Light 节点 | Dark 节点 |
|---|---|---|---|
| 00 | 启动页 Splash | `25:3` | `25:69` |
| 01 | 首页（01B 下拉选框版） | `7:71` | `7:677` |
| 01b | 首页 · 难度下拉展开态 | `10:5` | `10:1115` |
| 02 | 游戏主界面 GameScreen V2 | `7:134` | `7:740` |
| 03 | 游戏暂停 V2 | `10:85` | `10:1195` |
| 04 | 统计 StatsScreen V2 | `10:331` | `10:1442` |
| 05 | 成就 AchievementsScreen V2 | `10:378` | `10:1489` |
| 06 | 设定 SettingsScreen V2 | `10:457` | `10:1568` |
| 07 | 外观 ThemeScreen V2 | `10:511` | `10:1622` |
| 08 | 语言 LanguageScreen V2 | `10:529` | `10:1640` |
| 09 | 通关弹窗 CompletionDialog V2 | `10:562` | `10:1673` |
| 10 | 退出确认 ExitGameDialog V2 | `7:366` | `7:973` |
| 11 | 重置确认 ConfirmActionDialog V2 | `10:806` | `10:1918` |
| 12 | 除错面板 DebugPanelDialog V2 | `10:1057` | `10:2170` |

启动页位于页面 `7:2` 右侧新增的分区 `25:2`「啟動頁 · Splash (Light / Dark)」，不影响原有 26 张画面。

基准页（`0:1` 浅色 1:1、`1:2` 深色 1:1）是 v0.1.2 现状复刻，仅用于对照，不是本期目标。

### B. 色彩与深色模式不统一修复

**原则：** 所有颜色改为从主题读取（`MaterialTheme.colorScheme.primary` 或新增的语义色），不再在组件里直接引用浅色常量 `QuietPurple`，也不再写死 `Color(0xFF7B6B9A)`。

**需要修改 `ui/theme/Color.kt` / `Theme.kt`：**

- Light `primary` / `secondary`：`QuietPurple`（`#7B6B9A`）→ `#6D5D8C`。
- 新增语义色（建议）：`PlayerDigit`（浅 `#6D5D8C` / 深 `#A99BC8`）、`NoteDigit`（浅 `#5B4C7A` / 深 `#B3A9C9`）、`PauseOverlay`（浅 `#EFE9DC` / 深 `#25202A`）、`DropdownSurface`（浅 `#FBF8F2` / 深 `#2A2431`）、`CardSurface`（浅 `#FCFAF6` / 深 `#25202A`）。
- `DarkConflictText = #D48A8A` 已存在，但 `GameScreen.kt` 没有使用（见下）。

**硬编码排查清单（`main` 当前代码）：**

| 文件 | 位置 | 现状 | 改为 |
|---|---|---|---|
| `ui/HomeScreen.kt` | 第 30、130 行 | `HomeMenuButton` 默认 `containerColor = QuietPurple` | 首页重构后该按钮组件移除；如保留，用 `MaterialTheme.colorScheme.primary` |
| `ui/DifficultyScreen.kt` | 第 22、52 行 | 难度按钮 `containerColor = QuietPurple` | 整个页面下线（见 4.C） |
| `ui/GameScreen.kt` | 第 394 行 | 计时 / 错误文字 `if (hasConflict) ConflictText else QuietPurple` | `if (hasConflict) conflictText else MaterialTheme.colorScheme.primary`，其中 `conflictText` 按深浅取 `DarkConflictText` / `ConflictText` |
| `ui/GameScreen.kt` | 第 455 行 | 「存在衝突」文字 `color = ConflictText` | 同上按深浅取冲突色 |
| `ui/GameScreen.kt` | 第 573 行 | `CircleIconButton` 激活态 `color = QuietPurple` | `MaterialTheme.colorScheme.primary` |
| `ui/SudokuBoard.kt` | 第 47、52、63、74 行 | 浅色分支写死 `Color(0xFF7B6B9A)`（行列高亮、宫高亮、笔记颜色、选中底） | 浅色改用 `#6D5D8C` 对应透明度；笔记颜色见 4.D |
| `ui/StatsScreen.kt` | 第 85、99 行 | 卡片底 `QuietPurple.copy(alpha = 0.08f)`，数值 `QuietPurple` | 卡片用 `CardSurface` + 细描边；数值用主题主色 / 强调色 |
| `ui/AchievementsScreen.kt` | 第 55、69 行 | 已解锁卡片底与 ✓ 用 `QuietPurple` | 按 4.E 的 V2 样式，颜色取主题 |
| `ui/SettingsScreen.kt` | 第 186、242、281 行 | 「測試震動」按钮与设置卡片底用 `QuietPurple` | 按钮用主题主色；卡片用 `CardSurface` + 细描边 |
| `ui/SettingsScreen.kt` | 第 206 行 | 版本号 `onSurfaceVariant.copy(alpha = 0.7f)` | 去掉 0.7 透明度（估算对比度约 3.25:1，低于 4.5:1） |
| `ui/ThemeScreen.kt` | 第 72、74、93 行 | 选项卡片底与勾选用 `QuietPurple` | 选中：主色 10% 底 + 主色 55% 描边 + 主色文字；未选：`CardSurface` + 细描边 |
| `ui/LanguageScreen.kt` | 第 81、83、102 行 | 同 ThemeScreen | 同 ThemeScreen |
| `ui/DebugPanelDialog.kt` | 第 141 行 | 按钮 `containerColor = QuietPurple` | 主题主色；按 `10:1057` 的按钮层级（描边 / 实心） |

`SudokuBoard.kt` 的冲突色已经按深浅区分（第 65–66 行），无需改动。

### C. 首页重构（`HomeScreen.kt`，下线独立 `DifficultyScreen.kt`）

设计稿：`7:71`（浅）、`7:677`（深）；展开态 `10:5` / `10:1115`。方案为已确认的 **01B 下拉选框版**。

从上到下：

1. **顶栏**（`7:77`，16,40，380 × 44）：右侧两个 44 × 44 圆形图标按钮——成就、设定。底色浅 `#7B6B9A` 8%，深 `#B8B0C6` 7%。原来首页的「統計」「成就」「設定」三个大按钮取消；統計改由底部统计条进入。
2. **立绘**（`7:88` / `7:694`）：184 × 184，水平居中，**不裁圆**。使用 2.2 的 test 图。
   - 注：如产品方希望改为 150 dp，请以最终确认为准；当前设计稿为 184 dp。
3. **标题**「PaiggySudoku」32 sp，正文色；**标语**「紀念一顆聰明的心。」18 sp，浅色 `#7B6B9A`。间距：立绘 → 6 → 标题 → 6 → 标语 → 26 → 主卡。
4. **日常练习主卡**（`7:94`，24,288，364 × 198，圆角 20）：
   - 卡片底浅 `#FCFAF6` + 描边 `#7B6B9A` 20%；深 `#25202A` + 描边 `#8E82A8` 22%。内边距 21。
   - 标题「日常練習」18 sp Medium（新增字符串）。
   - **难度下拉触发区**（`7:97`，322 × 48，圆角 14）：左侧「難度」，右侧当前难度 + 展开箭头。默认 **簡單**。底色浅 `#F7F3EB`，描边浅 `#7B6B9A` 34%；深底 `#1C1820`，描边 `#8E82A8` 40%。
   - 展开态（`10:31`）：描边改为 `#6D5D8C` 50%（深 `#A99BC8` 55%），不要用深色粗描边。
   - **下拉菜单**（`10:70`，324 × 209，圆角 16，内边距 9）：底色浅 `#FBF8F2`，描边 `#3A2F4A` 14%，柔和暖色阴影；深 `#2A2431`，描边 `#8E82A8` 28%。
     - 三个选项，每个 306 × 61，圆角 11：
       - 「簡單」—「輕鬆熱身 · 提示充足」
       - 「中等」—「節奏適中 · 日常推薦」
       - 「困難」—「線索精簡 · 深度思考」
     - 选中项底色浅 `#6D5D8C` 11%（深 `#8E82A8` 17%），文字主色 Medium，右侧勾选图标。
     - 以上说明文字为新增字符串，需同步到各语言资源。
   - **主按钮**「開始練習」`7:103`，322 × 54，圆角 14，底色 `#6D5D8C`（深 `#8E82A8`），文字 16 sp Medium。点击后以所选难度直接进入练习局。
5. **每日挑战横卡**（`7:106`，24,498，364 × 76，圆角 18），位于主卡下方 12 dp：
   - 底色浅 `#7B6B9A` 6% + 描边 26%；深 `#8E82A8` 8% + 描边 30%。
   - 标题「每日挑戰」16 sp Medium；副标题「12月20日 · 今日一局」13 sp（日期按当天显示）。
   - 状态胶囊「未完成」（完成后显示完成态）+ 右侧箭头。
   - **逻辑维持原样**：仍进入每日题（Medium），不改玩法。
6. **底部统计外显条**（`7:115`，24,683，364 × 93）：顶部 1 dp 细线 `#3A2F4A` 12%；三列「已完成」「目前連勝」「平均時長」，数值 22 sp，标签 12 sp，列间 1 × 30 分隔线；下方「查看統計 ›」12 sp Medium 主色。整条可点击，跳转 `StatsScreen`。
7. 测试模式开启时的「快速測試」入口：设计稿未包含，保留现有逻辑，样式跟随次级按钮，放在每日挑战横卡下方即可。

**导航改动（`MainActivity.kt`）：**

- 现在：`onPractice` → `Screen.Difficulty` → `DifficultyScreen` → 选难度 → `Screen.Game`。
- 改为：首页下拉选择难度，`onPractice(difficulty)` 直接 → `Screen.Game`。
- 删除 `Screen.Difficulty` 分支与 `DifficultyScreen.kt`（确认没有其他入口引用后）。

### D. 游戏主界面与暂停态（`GameScreen.kt` + `SudokuBoard.kt`）

设计稿：`7:134` / `7:740`（游戏），`10:85` / `10:1195`（暂停）。

1. **保持仓库原有的工具栏与数字键盘位置和间距，不要压到底部。**
   - 现有代码：内容左右 `padding(horizontal = 14.dp)`；棋盘下方 `Spacer(18.dp)` 接工具栏；工具栏下方 `Spacer(14.dp)` 接 `height(58.dp)`、键间距 `spacedBy(6.dp)` 的数字键盘。
   - 设计稿已按此还原：棋盘 `12,108` 388 × 388（底边 496）→ 工具栏 `12,514` → 数字键盘 `12,600`，高 58。数字键盘下方保留自然留白。
   - 产品方原话：「这里的排版还是改回仓库目前的布局吧……放到底部反而移动距离过长了。」
2. **顶栏**（`7:140`，高 56）：
   - 「← 返回」；中间标题（如「練習 · 簡單」18 sp）下方放计时与错误：「04:32  ·  錯誤 1」13 sp Medium，主色。
   - 右上角**保留深浅切换按钮**和暂停按钮，两者热区由 40 dp 调整为 **44 × 44**。
   - 保留深浅切换的原因：设置里可以开启「離開時不保留進度」。此时退出会直接离开且不保存，用户若想在局中切换主题，只能依赖游戏页右上角的切换按钮。
   - 暂停中时，暂停按钮变为继续图标，底色为主色实心。
3. **区分题目数字与玩家填入数字**（`SudokuBoard.kt`）：
   - 给 `SudokuBoard` 传入题目 `givenBoard`（即 `puzzle.board`），或逐格计算 `isGiven = puzzle.board[r][c] != 0`。
   - 题目数字：22 sp **Bold**，正文色（浅 `#3A2F4A` / 深 `#E4DFEC`）。
   - 玩家填入：22 sp **Medium**，主色 / 强调色（浅 `#6D5D8C` / 深 `#A99BC8`）。
   - 冲突或检查错误时仍优先使用冲突色。
4. **笔记数字**：由 `9.sp` + `FontWeight.Light` 改为 **`10.5.sp` + `FontWeight.Medium`**；颜色浅 `#5B4C7A`（在 `#F7F3EB` 上 6.88:1），深 `#B3A9C9`（7.86:1）。
5. **暂停遮罩**（`10:320` / `10:1431`，与棋盘同位置同大小，圆角 14）：
   - 浅色底 **`#EFE9DC`**，描边 `#7B6B9A` 22%，1 dp。产品方原话：「浅色其实现在已经有点过于亮了，再叠加更浅更趋向白色反而有些刺眼了。」
   - 深色底 **`#25202A`**，描边 `#8E82A8` 26%。
   - 中央为狗狗食盆暂停图标（112 × 84），下方文字。
   - 文案保持不变：「已暫停」（22 sp Medium）、「輕觸棋盤以繼續作答」（13 sp）。其中「輕觸棋盤以繼續作答」为新增字符串；现有代码暂停态只显示「已暫停」。
   - 点击遮罩继续，逻辑不变。
6. **暂停图标 SVG**（从设计稿节点 `14:2` / `14:18` 导出，可直接用 Android Studio 的 Vector Asset 导入，或用 svg2vector 转换）：

浅色（`#6D5D8C`）：

```xml
<svg width="112" height="84" viewBox="0 0 112 84" fill="none" xmlns="http://www.w3.org/2000/svg">
<path d="M49 79.5C76.062 79.5 98 77.2614 98 74.5C98 71.7386 76.062 69.5 49 69.5C21.938 69.5 0 71.7386 0 74.5C0 77.2614 21.938 79.5 49 79.5Z" fill="#6D5D8C" fill-opacity="0.08"/>
<path d="M5 28C4.5 43 1.5 49 1.5 62C1.5 65.3152 6.39909 68.4946 15.1195 70.8388C23.84 73.183 35.6674 74.5 48 74.5C60.3326 74.5 72.16 73.183 80.8805 70.8388C89.6009 68.4946 94.5 65.3152 94.5 62C94.5 49 91.5 43 91 28H5Z" fill="#6D5D8C" fill-opacity="0.12"/>
<path d="M5 28C4.5 43 1.5 49 1.5 62C1.5 65.3152 6.39909 68.4946 15.1195 70.8388C23.84 73.183 35.6674 74.5 48 74.5C60.3326 74.5 72.16 73.183 80.8805 70.8388C89.6009 68.4946 94.5 65.3152 94.5 62C94.5 49 91.5 43 91 28" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" stroke="#6D5D8C"/>
<path d="M7.5 68.8C9.55831 71.0848 14.6914 73.1274 22.0534 74.5911C29.4154 76.0549 38.567 76.8525 48 76.8525C57.433 76.8525 66.5846 76.0549 73.9466 74.5911C81.3086 73.1274 86.4417 71.0848 88.5 68.8" stroke-width="1.5" stroke-linecap="round" stroke="#6D5D8C" stroke-opacity="0.45"/>
<path d="M48 40.6C68.7107 40.6 85.5 34.9588 85.5 28C85.5 21.0412 68.7107 15.4 48 15.4C27.2893 15.4 10.5 21.0412 10.5 28C10.5 34.9588 27.2893 40.6 48 40.6Z" fill="#6D5D8C" fill-opacity="0.15"/>
<path d="M31 33.8C32.6569 33.8 34 32.7703 34 31.5C34 30.2298 32.6569 29.2 31 29.2C29.3431 29.2 28 30.2298 28 31.5C28 32.7703 29.3431 33.8 31 33.8Z" fill="#6D5D8C" fill-opacity="0.42"/>
<path d="M37.5 36.4C38.8807 36.4 40 35.5493 40 34.5C40 33.4507 38.8807 32.6 37.5 32.6C36.1193 32.6 35 33.4507 35 34.5C35 35.5493 36.1193 36.4 37.5 36.4Z" fill="#6D5D8C" fill-opacity="0.36"/>
<path d="M33 37.6C34.1598 37.6 35.1 36.8836 35.1 36C35.1 35.1163 34.1598 34.4 33 34.4C31.8402 34.4 30.9 35.1163 30.9 36C30.9 36.8836 31.8402 37.6 33 37.6Z" fill="#6D5D8C" fill-opacity="0.3"/>
<path d="M91 28C91 37.1127 71.7482 44.5 48 44.5C24.2518 44.5 5 37.1127 5 28C5 18.8873 24.2518 11.5 48 11.5C71.7482 11.5 91 18.8873 91 28Z" stroke-width="2" stroke="#6D5D8C"/>
<path d="M85.5 28.4C85.5 35.3588 68.7107 41 48 41C27.2893 41 10.5 35.3588 10.5 28.4C10.5 21.4412 27.2893 15.8 48 15.8C68.7107 15.8 85.5 21.4412 85.5 28.4Z" stroke-width="1.3" stroke="#6D5D8C" stroke-opacity="0.5"/>
<path d="M5 28C5 32.3761 9.53034 36.5729 17.5944 39.6673C25.6585 42.7616 36.5957 44.5 48 44.5C59.4043 44.5 70.3415 42.7616 78.4056 39.6673C86.4697 36.5729 91 32.3761 91 28" stroke-width="2" stroke-linecap="round" stroke="#6D5D8C"/>
<path d="M44.75 51C44.75 49.6193 43.6307 48.5 42.25 48.5C40.8693 48.5 39.75 49.6193 39.75 51V60.5C39.75 61.8807 40.8693 63 42.25 63C43.6307 63 44.75 61.8807 44.75 60.5V51Z" fill="#6D5D8C"/>
<path d="M56.25 51C56.25 49.6193 55.1307 48.5 53.75 48.5C52.3693 48.5 51.25 49.6193 51.25 51V60.5C51.25 61.8807 52.3693 63 53.75 63C55.1307 63 56.25 61.8807 56.25 60.5V51Z" fill="#6D5D8C"/>
<path d="M97.5 79.4C104.127 79.4 109.5 78.3255 109.5 77C109.5 75.6745 104.127 74.6 97.5 74.6C90.8726 74.6 85.5 75.6745 85.5 77C85.5 78.3255 90.8726 79.4 97.5 79.4Z" fill="#6D5D8C" fill-opacity="0.1"/>
<path d="M90.4711 67.8056C90.3707 62.646 86.7597 61.5314 86.4037 65.0451C86.1445 67.0319 87.6899 68.0121 88.3224 68.8582C87.5783 69.6082 85.9115 70.3637 85.8917 72.3672C85.7552 75.8963 89.4862 75.2951 90.3037 70.1997C92.7159 71.9723 101.893 72.6141 104.529 71.1944C104.629 76.354 108.24 77.4686 108.596 73.9549C108.855 71.9681 107.31 70.9879 106.678 70.1418C107.422 69.3918 109.088 68.6363 109.108 66.6328C109.245 63.1037 105.514 63.7049 104.696 68.8003C102.284 67.0277 93.1065 66.3859 90.4711 67.8056Z" fill="#6D5D8C" fill-opacity="0.16" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" stroke="#6D5D8C"/>
</svg>
```

深色（`#A99BC8`）：

```xml
<svg width="112" height="84" viewBox="0 0 112 84" fill="none" xmlns="http://www.w3.org/2000/svg">
<path d="M49 79.5C76.062 79.5 98 77.2614 98 74.5C98 71.7386 76.062 69.5 49 69.5C21.938 69.5 0 71.7386 0 74.5C0 77.2614 21.938 79.5 49 79.5Z" fill="#A99BC8" fill-opacity="0.1"/>
<path d="M5 28C4.5 43 1.5 49 1.5 62C1.5 65.3152 6.39909 68.4946 15.1195 70.8388C23.84 73.183 35.6674 74.5 48 74.5C60.3326 74.5 72.16 73.183 80.8805 70.8388C89.6009 68.4946 94.5 65.3152 94.5 62C94.5 49 91.5 43 91 28H5Z" fill="#A99BC8" fill-opacity="0.15"/>
<path d="M5 28C4.5 43 1.5 49 1.5 62C1.5 65.3152 6.39909 68.4946 15.1195 70.8388C23.84 73.183 35.6674 74.5 48 74.5C60.3326 74.5 72.16 73.183 80.8805 70.8388C89.6009 68.4946 94.5 65.3152 94.5 62C94.5 49 91.5 43 91 28" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" stroke="#A99BC8"/>
<path d="M7.5 68.8C9.55831 71.0848 14.6914 73.1274 22.0534 74.5911C29.4154 76.0549 38.567 76.8525 48 76.8525C57.433 76.8525 66.5846 76.0549 73.9466 74.5911C81.3086 73.1274 86.4417 71.0848 88.5 68.8" stroke-width="1.5" stroke-linecap="round" stroke="#A99BC8" stroke-opacity="0.45"/>
<path d="M48 40.6C68.7107 40.6 85.5 34.9588 85.5 28C85.5 21.0412 68.7107 15.4 48 15.4C27.2893 15.4 10.5 21.0412 10.5 28C10.5 34.9588 27.2893 40.6 48 40.6Z" fill="#A99BC8" fill-opacity="0.18"/>
<path d="M31 33.8C32.6569 33.8 34 32.7703 34 31.5C34 30.2298 32.6569 29.2 31 29.2C29.3431 29.2 28 30.2298 28 31.5C28 32.7703 29.3431 33.8 31 33.8Z" fill="#A99BC8" fill-opacity="0.42"/>
<path d="M37.5 36.4C38.8807 36.4 40 35.5493 40 34.5C40 33.4507 38.8807 32.6 37.5 32.6C36.1193 32.6 35 33.4507 35 34.5C35 35.5493 36.1193 36.4 37.5 36.4Z" fill="#A99BC8" fill-opacity="0.36"/>
<path d="M33 37.6C34.1598 37.6 35.1 36.8836 35.1 36C35.1 35.1163 34.1598 34.4 33 34.4C31.8402 34.4 30.9 35.1163 30.9 36C30.9 36.8836 31.8402 37.6 33 37.6Z" fill="#A99BC8" fill-opacity="0.3"/>
<path d="M91 28C91 37.1127 71.7482 44.5 48 44.5C24.2518 44.5 5 37.1127 5 28C5 18.8873 24.2518 11.5 48 11.5C71.7482 11.5 91 18.8873 91 28Z" stroke-width="2" stroke="#A99BC8"/>
<path d="M85.5 28.4C85.5 35.3588 68.7107 41 48 41C27.2893 41 10.5 35.3588 10.5 28.4C10.5 21.4412 27.2893 15.8 48 15.8C68.7107 15.8 85.5 21.4412 85.5 28.4Z" stroke-width="1.3" stroke="#A99BC8" stroke-opacity="0.5"/>
<path d="M5 28C5 32.3761 9.53034 36.5729 17.5944 39.6673C25.6585 42.7616 36.5957 44.5 48 44.5C59.4043 44.5 70.3415 42.7616 78.4056 39.6673C86.4697 36.5729 91 32.3761 91 28" stroke-width="2" stroke-linecap="round" stroke="#A99BC8"/>
<path d="M44.75 51C44.75 49.6193 43.6307 48.5 42.25 48.5C40.8693 48.5 39.75 49.6193 39.75 51V60.5C39.75 61.8807 40.8693 63 42.25 63C43.6307 63 44.75 61.8807 44.75 60.5V51Z" fill="#A99BC8"/>
<path d="M56.25 51C56.25 49.6193 55.1307 48.5 53.75 48.5C52.3693 48.5 51.25 49.6193 51.25 51V60.5C51.25 61.8807 52.3693 63 53.75 63C55.1307 63 56.25 61.8807 56.25 60.5V51Z" fill="#A99BC8"/>
<path d="M97.5 79.4C104.127 79.4 109.5 78.3255 109.5 77C109.5 75.6745 104.127 74.6 97.5 74.6C90.8726 74.6 85.5 75.6745 85.5 77C85.5 78.3255 90.8726 79.4 97.5 79.4Z" fill="#A99BC8" fill-opacity="0.12"/>
<path d="M90.4711 67.8056C90.3707 62.646 86.7597 61.5314 86.4037 65.0451C86.1445 67.0319 87.6899 68.0121 88.3224 68.8582C87.5783 69.6082 85.9115 70.3637 85.8917 72.3672C85.7552 75.8963 89.4862 75.2951 90.3037 70.1997C92.7159 71.9723 101.893 72.6141 104.529 71.1944C104.629 76.354 108.24 77.4686 108.596 73.9549C108.855 71.9681 107.31 70.9879 106.678 70.1418C107.422 69.3918 109.088 68.6363 109.108 66.6328C109.245 63.1037 105.514 63.7049 104.696 68.8003C102.284 67.0277 93.1065 66.3859 90.4711 67.8056Z" fill="#A99BC8" fill-opacity="0.2" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" stroke="#A99BC8"/>
</svg>
```

   - 建议：导入为一份 Vector Drawable，颜色用 `android:fillColor` / `android:strokeColor` 配合主题色，或分别放入 `drawable/` 与 `drawable-night/`。
   - 显示尺寸 112 × 84 dp。

### E. 次级页面与弹窗统一

统一样式：卡片底浅 `#FCFAF6` / 深 `#25202A`，1 dp 细描边，圆角 14–18；页面左右边距 24；顶栏「← 返回」+ 居中标题 22 sp。

1. **统计 `StatsScreen`**（`10:331`）：
   - 顶部摘要卡（364 × 89）三列「已完成題數」「目前連勝」「平均時長」，与首页统计条呼应。
   - 下方「詳細紀錄」分组列表，6 行：已完成題數、困難完成數、目前連勝、最佳連勝、總時長、平均時長；行高 52，行间细线；数值主色。
2. **成就 `AchievementsScreen`**（`10:378`）：
   - 顶栏右侧新增「已解鎖 4 / 12」计数（13 sp Medium）。
   - 每项 364 × 65，圆角 14。已解锁：卡片底 `#FCFAF6` + 描边 28%，左侧 30 dp 圆形勾选图标（主色 16% 底）。未解锁：底 `#F2EDE4` 72% + 描边 `#3A2F4A` 10%，左侧空心圆，文字次要色。
   - 成就内容与数量不变。
3. **设定 `SettingsScreen`**（`10:457`）：
   - 第一组：「外觀」「語言」两个导航行（当前代码中「語言」在页面下方，设计稿将其与「外觀」合并为一组）。
   - 第二组：四个开关行。开关开启态主色。
   - 「測試震動」按钮主色实心，364 × 46。
   - 底部「版本 0.2.0」（由 `BuildConfig.VERSION_NAME` 生成），去掉 0.7 透明度，颜色 `#5E546E`。设计稿当前仍写着「版本 0.1.2」，发布时以 0.2.0 为准。
4. **外观 `ThemeScreen` / 语言 `LanguageScreen`**（`10:511` / `10:529`）：选项 364 × 58，圆角 16。选中项：主色 10% 底 + 主色 55% 描边 + 主色 Medium 文字 + 右侧勾选；未选：`CardSurface` + 细描边。
5. **通关弹窗 `CompletionDialog`**（`10:562`）：
   - 卡片 332 × 264，圆角 20，「完成」26 sp 主色。
   - 信息行统一为「用時 04:32  ·  錯誤 1」格式（错误使用「錯誤 N」，与游戏顶栏一致；现有 `mistakes_fmt` 为「%1$d 次錯誤」，需统一或新增格式）。
   - 新成就区块：主色 10% 底，圆角 12。
   - 按钮保持「回首頁」，274 × 48 主色实心。
6. **退出确认 `ExitGameDialog`**（`7:366`）与**重置确认 `ConfirmActionDialog`**（`10:806`）：
   - **按钮主次对调**：安全操作「留下」/「取消」改为右侧实心主按钮；「離開」/「重置」改为左侧轻描边按钮（描边 `#7B6B9A` 38%，文字次要色）。
   - 现在代码相反：「留下」「取消」是描边按钮，「離開」「重置」是实心按钮。
   - 标题改为正文色（现在是主色），文案不变：「離開題目？」「進度已儲存，之後可以繼續。」「重置題目？」「清除所有已填數字與筆記。計時會繼續。」
7. **除错面板 `DebugPanelDialog`**（`10:1057`）：卡片样式统一；「匯出存檔 JSON」为主色实心，其余为描边按钮。版本行发布后显示 `0.2.0 (4)`。
8. **弹窗背后的游戏画面**：`09/10/11` 的背景与 `02` 一致（工具栏与数字键盘在棋盘下方原位置），遮罩黑色 40%。

### F. 其他

- 新增字符串需同步到 `values/`、`values-zh-rTW/`、`values-ja/`、`values-ko/`：「日常練習」「難度」「開始練習」「輕鬆熱身 · 提示充足」「節奏適中 · 日常推薦」「線索精簡 · 深度思考」「今日一局」「未完成」「查看統計」「已解鎖 X / 12」「輕觸棋盤以繼續作答」等。

### G. 启动页（Splash Screen）浅色 & 深色

设计稿：`25:3`「00 · 啟動頁 · 淺色」、`25:69`「00 · 啟動頁 · 深色」（412 × 915）。

#### G.1 仓库现状（`main` @ `7d5c3f2`）

| 文件 | 行号 | 现状 |
|---|---|---|
| `app/src/main/AndroidManifest.xml` | 13、17 | Application 与 MainActivity 都使用 `@style/Theme.PaiggySudoku` |
| `app/src/main/res/values/themes.xml` | 3–4 | `Theme.PaiggySudoku` 继承 `Theme.AppCompat.DayNight.NoActionBar`，`android:windowBackground = @drawable/splash_screen` |
| `app/src/main/res/drawable/splash_screen.xml` | 3–7 | 浅色：底色 `@color/window_background_light`，居中放 `@drawable/logo_paiggy` |
| `app/src/main/res/drawable-night/splash_screen.xml` | 3–7 | 深色：底色 `@color/window_background_dark`，居中放 `@drawable/logo_paiggy_dark` |
| `app/src/main/res/values/colors.xml` | 3–4 | `window_background_light = #F7F3EB`，`window_background_dark = #1C1820` |
| `app/src/main/java/com/paiggysudoku/MainActivity.kt` | 46、53、114、117–124 | `onCreate`、Compose `SideEffect`、`onResume` 调用 `syncWindowBackground()`，按 `AppThemeController.resolveDark()` 把窗口背景换成纯色 `#1C1820` 或 `#F7F3EB` |

结论：
- 仓库**没有**使用 AndroidX `core-splashscreen`，也没有 `installSplashScreen()`，没有 Compose 启动页，也没有 `values-night/themes.xml` 或 `values-v31/`。启动画面就是主题的 `windowBackground` 图层列表。
- 启动图用的仍是旧 Logo：`logo_paiggy.png` 与 `logo_paiggy_dark.png` 的 SHA1 相同（`0176bfeb…`），都是旧的浅色图（1408 × 1408，自带浅色底，还带 “PaiggySudoku” 字样）。所以深色启动时会在 `#1C1820` 上出现一块浅色底。
- `drawable` / `drawable-night` 是按**系统**深浅选择的。应用内主题可以手动设为「淺色 / 深色」（`AppThemeController`），与系统不一致时，系统画出的启动图可能和应用主题不匹配。`MainActivity` 启动后会把窗口背景改成应用主题对应的纯色。
- Android 12+（API 31+）在没有配置 SplashScreen 属性时，会由系统生成启动画面：背景取窗口背景，中央图标取应用图标。因此在 Android 12+ 设备上，现在看到的启动画面很可能是系统样式（中央为桌面图标），而不是上面的图层列表。这一点需要在真机上确认。

#### G.2 设计规格

| 项目 | Light `25:3` | Dark `25:69` |
|---|---|---|
| 背景 | `#F7F3EB` | `#1C1820` |
| 立绘 | 与首页 `01` 相同的边缘融合浅色 test 立绘（`7:88` 同一图片），232 × 232 dp，位于 (90, 262) | 与首页 `01` 相同的边缘融合深色 test 立绘（`7:694` 同一图片），232 × 232 dp，位于 (90, 262) |
| 立绘处理 | **不裁圆、不加边框或圆环**，边缘与背景无缝融合（导出图中立绘四边像素均为 `#F7F3EB`） | 同左，边缘像素均为 `#1C1820` |
| 标题「PaiggySudoku」 | Noto Serif TC 32，`#3A2F4A`，y 508 | 同字号，`#B8B0C6` |
| 标语「紀念一顆聰明的心。」 | Noto Serif TC 18，`#7B6B9A`，y 554 | 同字号，`#A99BC8` |
| 间距 | 立绘 → 14 → 标题 → 6 → 标语，整体略高于垂直中心 | 同左 |

字体说明：设计稿用 Noto Serif TC 仅作示意；本期不引入字体文件，开发时沿用现有 `FontFamily.Serif`（见 2.3）。

#### G.3 落地写法

立绘资源：按 2.2 替换后的 `drawable/logo_paiggy.png`（浅色 test）与 `drawable/logo_paiggy_dark.png`（深色 test）。

1. **启动图跟随应用内主题，而不只是系统深浅。** 建议在 `MainActivity.onCreate` 调用 `super.onCreate()` 之前，根据 `AppThemeController.resolveDark(this)` 设置 `AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_YES / MODE_NIGHT_NO)`（跟随系统时不改）。这样 `drawable-night` 资源会按应用主题选择。若不想改全局夜间模式，也可以改为 Compose 启动页（见第 4 点）。
2. **Android 11 及以下（API 26–30）：** 继续使用现有图层列表，只替换图片并控制显示尺寸：
   ```xml
   <!-- res/drawable/splash_screen.xml -->
   <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
       <item android:drawable="@color/window_background_light" />
       <item
           android:width="232dp"
           android:height="232dp"
           android:gravity="center">
           <bitmap
               android:gravity="fill"
               android:src="@drawable/logo_paiggy" />
       </item>
   </layer-list>
   ```
   `drawable-night/splash_screen.xml` 同样处理，底色 `@color/window_background_dark`，图片 `@drawable/logo_paiggy_dark`。（`android:width/height` 需要 API 23+，本项目 minSdk 26，可用。）
   图层列表无法在立绘下方再排文字；如必须显示「PaiggySudoku」与标语，请使用第 4 点的 Compose 启动页。
3. **Android 12+（API 31+）：** 系统启动画面的中央图标会被裁进直径 240 dp 的圆形区域（无图标背景时图标区域为 160 dp）。要得到与设计稿一致的非圆形立绘，有两种做法：
   - **推荐：系统启动画面只显示纯色背景，再由一个很短的 Compose 启动页绘制立绘和文字。** 新增依赖 `androidx.core:core-splashscreen`，主题改为继承 `Theme.SplashScreen`，设置 `windowSplashScreenBackground` 为 `#F7F3EB`（`values-night` 为 `#1C1820`），`windowSplashScreenAnimatedIcon` 用一张全透明图标，并在 `super.onCreate()` 前调用 `installSplashScreen()`。随后 Compose 显示启动页内容约 600–800 ms 或直到首页准备好，再淡入首页。
   - 或者保留系统图标，但把 `windowSplashScreenBackground` 设为与立绘边缘相同的 `#F7F3EB` / `#1C1820`。这样圆形裁切在视觉上不明显，但立绘会被限制在圆形区域内，尺寸和位置也无法与设计稿完全一致，而且无法显示下方文字。
4. **Compose 启动页（推荐方案的第二段）：**
   ```kotlin
   @Composable
   fun SplashScreen(dark: Boolean) {
       Box(
           Modifier.fillMaxSize().background(if (dark) Color(0xFF1C1820) else Color(0xFFF7F3EB)),
           contentAlignment = Alignment.Center
       ) {
           Column(
               horizontalAlignment = Alignment.CenterHorizontally,
               modifier = Modifier.offset(y = (-24).dp) // 整体略高于垂直中心
           ) {
               Image(
                   painter = painterResource(if (dark) R.drawable.logo_paiggy_dark else R.drawable.logo_paiggy),
                   contentDescription = stringResource(R.string.logo_cd),
                   contentScale = ContentScale.Fit,
                   modifier = Modifier.size(232.dp) // 不使用 clip(CircleShape)
               )
               Spacer(Modifier.height(14.dp))
               Text("PaiggySudoku", fontFamily = FontFamily.Serif, fontSize = 32.sp,
                   color = if (dark) Color(0xFFB8B0C6) else Color(0xFF3A2F4A))
               Spacer(Modifier.height(6.dp))
               Text(stringResource(R.string.slogan), fontFamily = FontFamily.Serif, fontSize = 18.sp,
                   color = if (dark) Color(0xFFA99BC8) else Color(0xFF7B6B9A))
           }
       }
   }
   ```
   `dark` 取 `resolveAppDarkTheme()`，与首页保持一致。

#### G.4 System splash exception

The Compose splash and the in-app UI follow the app theme. The Android system splash has one deliberate exception:

- When the app preference is Light and the system is Dark, the Android system splash follows the system night mode and may briefly appear dark (`#1C1820`).
- This is intentional. On the OnePlus QA phone, forcing a Light `uiMode` while the system was Dark caused the system to force-dark the light interface.
- After the Android system splash, the Compose splash and the app UI use the in-app Light theme.
- An explicit Dark preference still forces night mode, so the system splash stays dark. System continues to follow the system night mode.

### H. 应用桌面图标（App Launcher Icon）

#### H.1 仓库现状

| 文件 | 现状 |
|---|---|
| `AndroidManifest.xml` 第 8、11 行 | `android:icon="@mipmap/ic_launcher"`，`android:roundIcon="@mipmap/ic_launcher_round"` |
| `res/mipmap-anydpi-v26/ic_launcher.xml`、`ic_launcher_round.xml` | Adaptive Icon：背景 `@color/ic_launcher_background`，前景 `@drawable/ic_launcher_foreground` |
| `res/values/ic_launcher_background.xml` | `#F7F3EB` |
| `res/drawable/ic_launcher_foreground.png` | 旧 Logo（侧脸狗狗 + “PaiggySudoku” 字样），四周透明留白 |
| `res/mipmap-*/ic_launcher.png`、`ic_launcher_round.png` | 旧版位图图标，背景 `#F7F3EB` |
| 单色图标 | 没有 `monochrome` 层，也没有 `drawable-night` 版本的图标 |

#### H.2 能否跟随系统深浅模式？

**不能可靠地做到。**
- Android 没有为 Adaptive Icon 提供按浅色 / 深色模式切换前景或背景的机制。`mipmap-night` 之类的资源限定符即使存在，启动器也会缓存图标，切换深浅后不一定刷新，各厂商启动器行为也不一致。
- Android 13+ 的 `monochrome` 层只用于“主题图标”：用户开启后，系统用壁纸颜色给单色图形上色。它不是两套全彩的浅色 / 深色图片，而且依赖用户手动开启。

**因此按确认方案：桌面图标统一更换为浅色 test Logo `logo/test/PaiggySudoku.png`，浅色和深色模式下都使用它。**

#### H.3 交付要求

- 用 Android Studio 的 Image Asset 重新生成 Adaptive Icon：
  - 前景层：`logo/test/PaiggySudoku.png`（先按 2.2 做边缘融合）。
  - 背景层：纯色 `#F7F3EB`（保持 `ic_launcher_background` 不变）。
  - 画布 108 dp × 108 dp；系统可见区域约 72 dp；关键内容须落在中央直径 66 dp 的安全圆内，避免被圆形、方形等不同启动器遮罩裁掉。前景四周保留足够留白，可适当缩小立绘。
- 重新生成 `mipmap-*` 下的 `ic_launcher.png` 与 `ic_launcher_round.png`。
- 不需要 `monochrome` 层；如后续需要支持主题图标，再单独设计单色版本。
- 检查圆形、方形、圆角方形三种遮罩下立绘都不被裁切，且没有出现底色方块边界。

---

## 5. 验收自检清单

- [ ] `versionName = "0.2.0"`、`versionCode = 4`；设置页显示「版本 0.2.0」，除错面板显示 `0.2.0 (4)`。
- [ ] 版本号文字对比度 ≥ 4.5:1（浅色、深色都检查）。
- [ ] 深色模式下全局搜索 `QuietPurple` 与 `Color(0xFF7B6B9A)`，组件中不再直接使用；`GameScreen` 的冲突文字在深色下为 `#D48A8A`。
- [ ] 浅色主色 `#6D5D8C` 在 `#F7F3EB` 上 ≥ 4.5:1（实测 5.28:1）。
- [ ] 首页：立绘无圆形裁切；「日常練習」主卡在上，默认「簡單」；下拉展开三项说明；「開始練習」直接进入对应难度；「每日挑戰」在下方且逻辑不变；底部统计条点击进入统计页；顶栏成就 / 设定图标热区 44 dp。
- [ ] 下拉菜单底色为暖米 `#FBF8F2`（深 `#2A2431`），与卡片和背景协调，无纯白或冷灰突兀感。
- [ ] 游戏页：工具栏在棋盘下方 18 dp，数字键盘在工具栏下方 14 dp，**没有被压到底部**；键盘手感与 v0.1.2 一致。
- [ ] 游戏页右上角深浅切换与暂停按钮热区 44 dp；开启「離開時不保留進度」后，局中仍可通过右上角切换深浅。
- [ ] 切换深浅或暂停 / 继续不会丢失当前进度。
- [ ] 题目数字 Bold 正文色，玩家填入 Medium 主色，深浅两套都正确。
- [ ] 笔记数字 10.5 sp Medium，清晰可读。
- [ ] 暂停遮罩浅色 `#EFE9DC`、深色 `#25202A`；显示狗狗食盆 + 骨头饼干 + 暂停 `||` 图标；文案为「已暫停」「輕觸棋盤以繼續作答」。
- [ ] 退出 / 重置弹窗：「留下」「取消」为实心主按钮，「離開」「重置」为描边按钮。
- [ ] 通关弹窗按钮为「回首頁」，错误格式统一为「錯誤 N」。
- [ ] 深色首页 Logo 不再出现亮白圆底。
- [ ] 启动页：浅色 `#F7F3EB`、深色 `#1C1820`，使用 test 立绘，无圆形裁切、无边框，边缘与背景无缝；应用内手动切换深浅后，Compose 启动页与应用主题一致。例外见 G.4：应用为浅色且系统为深色时，Android 系统闪屏可以短暂跟随系统深色。
- [ ] 启动页在 Android 11 及以下与 Android 12+ 上都不再出现旧 Logo 或浅色方底。
- [ ] 桌面图标已更换为浅色 test Logo，浅色 / 深色模式下一致；圆形、方形遮罩下不被裁切。
- [ ] 未新增 `res/font/`；每日挑战玩法与成就内容未改动。
