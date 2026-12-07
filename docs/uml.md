# UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
        -createMenu(String text) JMenu
    }

    class BoardPanel {
        -int BOARD_SIZE
        -int CELL_SIZE
        -int MARGIN
        -int[][] board
        -List~int[]~ moveHistory
        -GreedyAI ai
        -int currentPlayer
        -boolean gameOver
        -boolean pvpMode
        -boolean nailongMode
        -int winner
        -Image nailongInitialBg
        -Image nailongMidBg
        -Image nailongWhiteWinBg
        -Image nailongBlackWinBg
        +BoardPanel()
        +setStatusListener(Consumer~String~ listener)
        +setPvpMode(boolean pvp)
        +enterNailongMode()
        +reset()
        +undo()
        -placePiece(int mouseX, int mouseY)
        -aiMove()
        -isBoardFull() boolean
        -selectBackground() Image
        -paintComponent(Graphics g)
    }

    class GreedyAI {
        -int aiPiece
        -int humanPiece
        +GreedyAI(int aiPiece)
        +chooseMove(int[][] board) int[]
        -evaluatePoint(int[][] board, int row, int col, int piece) int
        -countDirection(int[][] board, int row, int col, int dRow, int dCol, int piece) int
        -scoreOf(int count) int
    }

    class WinChecker {
        +checkWin(int[][] board, int row, int col, int piece) boolean$
        -countDirection(int[][] board, int row, int col, int dRow, int dCol, int piece) int$
    }

    class SoundPlayer {
        +play(String path) void$
    }

    Main --> BoardPanel : creates
    BoardPanel --> GreedyAI : uses
    BoardPanel --> WinChecker : uses
    BoardPanel --> SoundPlayer : uses
```

## 类关系说明

| 关系 | 说明 |
|---|---|
| `Main --> BoardPanel` | `Main` 创建并持有 `BoardPanel`，负责窗口与菜单 |
| `BoardPanel --> GreedyAI` | 人机模式下调用 AI 计算落子 |
| `BoardPanel --> WinChecker` | 每次落子后调用静态方法判断胜负 |
| `BoardPanel --> SoundPlayer` | 落子与胜利时调用静态方法播放音效 |

## 设计要点

1. **单一职责**：`BoardPanel` 负责游戏流程与绘制，`GreedyAI` 只负责决策，`WinChecker` 只负责判定。
2. **静态工具类**：`WinChecker` 与 `SoundPlayer` 无状态，使用静态方法，便于调用。
3. **回调解耦**：`BoardPanel` 通过 `Consumer<String>` 回调更新状态栏，不直接依赖 Swing 组件。
4. **状态驱动绘制**：`paintComponent` 根据棋盘数组、模式、回合、胜者等状态实时重绘。
