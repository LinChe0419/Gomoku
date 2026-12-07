# Gomoku（五子棋）— Java Swing 人机对战游戏

> 2026 学年度第二学期《Java 程序设计》期末项目
>
> 任课教授：徐東萬 (Dongmahn Seo)

一个使用 **Java Swing** 实现的五子棋游戏，支持 **人机对战** 与 **本地双人对战**，内置评分贪心 AI、悔棋、音效与隐藏彩蛋模式。

---

## ✨ 功能特性

- ♟ **15×15 标准棋盘**：纯代码绘制，径向渐变立体棋子
- 🤖 **人机对战**：评分贪心 AI（进攻分 + 防守分）
- 👥 **本地双人对战**：黑白双方轮流落子
- 🏆 **胜负 / 平局判定**：四方向五连检测
- ↩️ **悔棋 / 重新开始**：通过菜单操作
- 📊 **实时状态栏**：显示当前回合、AI 思考状态、胜负结果
- 🔊 **音效**：落子音效、黑棋 / 白棋胜利音效
- 🐉 **奶龙彩蛋模式**：双人模式下双击状态栏触发，含专属背景与特殊规则

---

## 🛠 技术栈

| 技术 | 用途 |
|---|---|
| Java 17 (Temurin OpenJDK) | 开发语言与运行环境 |
| Java Swing | 图形界面、棋盘绘制、菜单栏 |
| `java.awt.Graphics2D` | 棋盘线条、渐变棋子绘制 |
| `javax.sound.sampled` | WAV 音效播放 |
| `javax.imageio` | 背景图片加载 |
| Git / GitHub | 版本管理与项目托管 |

---

## 🚀 如何运行

### 环境要求

- JDK 8 及以上（推荐 JDK 17）
- Eclipse IDE

### 运行步骤

1. 克隆仓库：

   ```bash
   git clone https://github.com/LinChe0419/Gomoku.git
   ```

2. 打开 Eclipse：**File → Import → General → Existing Projects into Workspace**
3. 选择项目文件夹 `Gomoku`，点击 **Finish**
4. 运行 `src/com/linche0419/gomoku/Main.java`
5. **重要**：运行目录需为项目根目录（Eclipse 默认即是），否则 `res/` 下的图片和音效无法加载

---

## 📁 项目结构

```
Gomoku/
├── src/com/linche0419/gomoku/
│   ├── Main.java          # 程序入口：窗口、菜单栏、状态栏
│   ├── BoardPanel.java    # 棋盘状态、绘制、落子、游戏流程
│   ├── GreedyAI.java      # 评分贪心 AI
│   ├── WinChecker.java    # 五连胜负判断
│   └── SoundPlayer.java   # WAV 音效播放工具
├── res/
│   ├── sounds/            # place.wav / black_win.wav / white_win.wav
│   └── images/            # 奶龙模式背景图
├── docs/
│   ├── uml.md             # UML 类图（Mermaid）
│   ├── report.md          # 项目报告
│   ├── code_authorship.md # 代码归属说明
│   └── video_script.md    # 演示视频讲解稿
├── screenshots/           # 运行截图
├── .classpath
├── .project
└── .gitignore
```

---

## 🧠 核心设计

### 类职责

| 类 | 职责 |
|---|---|
| `Main` | 创建主窗口、菜单栏（游戏 / 模式）、底部状态栏，启动程序 |
| `BoardPanel` | 维护棋盘二维数组与落子历史，负责绘制、鼠标落子、回合切换、模式切换 |
| `GreedyAI` | 遍历空位计算进攻分与防守分，选择最优落子位置 |
| `WinChecker` | 从落子点向四个方向统计连续同色棋子，判断是否五连 |
| `SoundPlayer` | 在独立线程中异步播放 WAV 音效，失败时静默处理 |

### AI 算法（评分贪心）

对每个空位执行以下评分：

```
进攻分 = 假设 AI 在此落子后形成的连子价值
防守分 = 假设玩家在此落子后形成的连子价值
总分   = 进攻分 × 2 + 防守分
```

选择总分最高的空位落子。连子分值如下：

| 连子数 | 分值 | 含义 |
|---|---|---|
| ≥ 5 | 100000 | 直接获胜 |
| 4 | 10000 | 极大威胁 |
| 3 | 1000 | 明显威胁 |
| 2 | 100 | 有一定威胁 |
| 1 | 1 | 基本忽略 |

> 进攻权重 ×2 使 AI 优先完成自己的进攻，同时兼顾封堵对手。

完整的类图见 [docs/uml.md](docs/uml.md)。

---

## 📸 运行截图

### 主界面

![主界面](screenshots/main_menu.png)

### 人机对战进行中

![人机对战](screenshots/pve_game.png)

### 胜利提示

![胜利提示](screenshots/win_dialog.png)

### 🐉 奶龙模式

![奶龙模式](screenshots/nailong_mode.png)

### 奶龙模式 · 背景变化

![奶龙模式背景变化](screenshots/nailong_background_change.png)

---

## 🎨 素材来源与版权说明

> 本项目为课程学习用途，以下素材均**非商业使用**，版权归原权利人所有。

| 素材 | 文件 | 来源 / 版权说明 |
|---|---|---|
| 落子音效 | `res/sounds/place.wav` | 截取自游戏《明日方舟》角色「望」的音效。版权归上海鹰角网络科技有限公司（Hypergryph）所有。 |
| 白棋胜利音效 | `res/sounds/white_win.wav` | Bilibili 视频《Original version of Nai Long laughing his guts out》（BV1auFZzaE4W）：https://b23.tv/QjVOmFE 。版权归原作者所有。 |
| 黑棋胜利音效 | `res/sounds/black_win.wav` | Bilibili 视频《🥳kkr：⚡️‌Friend's Wine🍺DJ Full Version⚡️‌》：https://b23.tv/ybctDPI 。版权归原作者所有。 |
| 奶龙模式背景 ×4 | `res/images/nailong_*.png` | 网络流传的「奶龙」表情包素材，原始作者与许可协议无法确认。版权归原权利人所有。 |

> 如需将本项目用于商业用途，请自行替换上述素材。

---

## 👤 作者

- **LinChe0419**
- 课程：2026 学年度第二学期 Java 程序设计
- 任课教授：徐東萬 (Dongmahn Seo)

---

## 📄 代码归属与学术诚信说明

本项目为课程期末项目，开发过程中使用了大语言模型编程助手辅助。详细的代码归属（本人编写 / AI 辅助生成）见 **[docs/code_authorship.md](docs/code_authorship.md)**。

项目使用的第三方素材均已在「素材来源与版权说明」及报告参考文献中标注，仅用于课程学习、非商业用途。
