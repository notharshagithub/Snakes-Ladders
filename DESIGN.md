# Snakes & Ladders — Low Level Design

## Class Diagram

```mermaid
classDiagram
    direction TB

    %% ─── Enums ───────────────────────────────────────────────
    class DifficultyLevel {
        <<enumeration>>
        EASY
        HARD
    }

    class GameStatus {
        <<enumeration>>
        NOT_STARTED
        IN_PROGRESS
        FINISHED
    }

    %% ─── Models ──────────────────────────────────────────────
    class Snake {
        - int head
        - int tail
        + Snake(int head, int tail)
        + getHead() int
        + getTail() int
    }

    class Ladder {
        - int start
        - int end
        + Ladder(int start, int end)
        + getStart() int
        + getEnd() int
    }

    class Dice {
        - int FACES = 6
        - Random random
        + roll() int
        + getFaces() int
    }

    class Player {
        - String name
        - int position
        - boolean active
        - int rank
        + Player(String name)
        + getName() String
        + getPosition() int
        + isActive() boolean
        + getRank() int
        + setPosition(int)
        + finish(int rank)
    }

    class Board {
        - int size
        - int totalCells
        - Map~Integer,Snake~ snakeMap
        - Map~Integer,Ladder~ ladderMap
        + Board(int n, List~Snake~, List~Ladder~)
        + getSize() int
        + getTotalCells() int
        + getSnakeAt(int pos) Snake
        + getLadderAt(int pos) Ladder
        + getSnakeMap() Map
        + getLadderMap() Map
    }

    class Game {
        - Board board
        - Dice dice
        - List~Player~ allPlayers
        - Queue~Player~ turnQueue
        - DifficultyLevel difficultyLevel
        - GameStatus status
        - int finishRank
        + Game(Board, Dice, List~Player~, DifficultyLevel)
        + getBoard() Board
        + getDice() Dice
        + getAllPlayers() List~Player~
        + getTurnQueue() Queue~Player~
        + getDifficultyLevel() DifficultyLevel
        + getStatus() GameStatus
        + setStatus(GameStatus)
        + nextRank() int
    }

    %% ─── Strategy ────────────────────────────────────────────
    class BoardPlacementStrategy {
        <<interface>>
        + placeSnakes(int n) List~Snake~
        + placeLadders(int n) List~Ladder~
    }

    class EasyPlacementStrategy {
        - double SNAKE_DROP_RATIO = 0.15
        - double LADDER_CLIMB_RATIO = 0.30
        + placeSnakes(int n) List~Snake~
        + placeLadders(int n) List~Ladder~
    }

    class HardPlacementStrategy {
        - double SNAKE_DROP_RATIO = 0.40
        - double LADDER_CLIMB_RATIO = 0.10
        + placeSnakes(int n) List~Snake~
        + placeLadders(int n) List~Ladder~
    }

    %% ─── Factory ─────────────────────────────────────────────
    class GameFactory {
        + createGame(int n, int numPlayers, DifficultyLevel) Game
        - selectStrategy(DifficultyLevel) BoardPlacementStrategy
    }

    %% ─── Service ─────────────────────────────────────────────
    class GameService {
        + startGame(Game game)
        - activeCount(Game) long
        - printBoardSummary(Board)
        - printResults(Game)
    }

    %% ─── Main ────────────────────────────────────────────────
    class Main {
        + main(String[] args)
    }

    %% ─── Relationships ───────────────────────────────────────

    BoardPlacementStrategy  <|..  EasyPlacementStrategy  : implements
    BoardPlacementStrategy  <|..  HardPlacementStrategy  : implements

    GameFactory     ..>  BoardPlacementStrategy  : uses (selects)
    GameFactory     ..>  Game                    : creates
    GameFactory     ..>  Board                   : creates
    GameFactory     ..>  Dice                    : creates
    GameFactory     ..>  Player                  : creates

    Game            *--  Board                   : has
    Game            *--  Dice                    : has
    Game            *--  "1..*" Player           : manages
    Game            -->  DifficultyLevel         : uses
    Game            -->  GameStatus              : uses

    Board           *--  "0..*" Snake            : contains
    Board           *--  "0..*" Ladder           : contains

    GameService     ..>  Game                    : orchestrates
    GameService     ..>  Player                  : moves
    GameService     ..>  Board                   : queries
    GameService     ..>  Dice                    : rolls

    Main            ..>  GameFactory             : uses
    Main            ..>  GameService             : uses
    Main            ..>  DifficultyLevel         : uses
```

---

## Package Structure

```
com.snakeladder
│
├── Main.java                          ← Entry point (reads input, wires factory + service)
│
├── enums/
│   ├── DifficultyLevel.java           ← EASY | HARD
│   └── GameStatus.java                ← NOT_STARTED | IN_PROGRESS | FINISHED
│
├── model/
│   ├── Snake.java                     ← head (high) → tail (low)
│   ├── Ladder.java                    ← start (low) → end (high)
│   ├── Dice.java                      ← 6-sided, random roll()
│   ├── Player.java                    ← name, position, active, rank
│   ├── Board.java                     ← n×n grid, O(1) snake/ladder lookup
│   └── Game.java                      ← full game state (board, dice, players, queue)
│
├── strategy/
│   ├── BoardPlacementStrategy.java    ← interface: placeSnakes() + placeLadders()
│   ├── EasyPlacementStrategy.java     ← short snakes, long ladders
│   └── HardPlacementStrategy.java     ← long snakes, short ladders
│
├── factory/
│   └── GameFactory.java               ← builds Game (selects strategy, wires all parts)
│
└── service/
    └── GameService.java               ← game loop: turns, movement, win detection
```

---

## Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `BoardPlacementStrategy` | Swap Easy/Hard placement logic without changing `GameFactory` |
| **Factory** | `GameFactory` | Encapsulates complex object construction; `Main` stays clean |
| **Single Responsibility** | All classes | Each class owns exactly one concern |
| **OCP** | Strategy + Factory | Adding `MEDIUM` difficulty = one new class, zero edits elsewhere |

---

## Key Design Decisions

### 1. Cycle-Free Guarantee
Each cell index appears in **at most one** snake/ladder endpoint. The placement strategies track `used` positions in a `HashSet`; if a randomly chosen position is already taken, it retries. Because no position can be both a snake-head **and** a ladder-start (or any other combination), cycles are structurally impossible.

### 2. O(1) Snake / Ladder Lookup
`Board` stores `Map<Integer, Snake>` and `Map<Integer, Ladder>` keyed by the **entry** position. After every move, checking for a snake or ladder is a single `Map.get()` call — no linear scan.

### 3. Turn Queue (`LinkedList` as `Queue`)
Players are held in a `Queue<Player>`. Each turn, the front player is `poll()`-ed; if they haven't won, they are `offer()`-ed back. Finished players are simply not re-added, removing them from rotation with zero bookkeeping.

### 4. Difficulty via Strategy Pattern
`EasyPlacementStrategy` caps snake drops at 15 % of the board and floors ladder climbs at 30 %.  
`HardPlacementStrategy` inverts this: drops ≥ 40 %, climbs ≤ 10 %.  
The `GameFactory` selects the right strategy from the `DifficultyLevel` enum — **no conditionals leak into the game loop**.

### 5. "Do Not Move" Rule
If `currentPosition + diceRoll > totalCells`, the player's position is **unchanged**. The check is a single `if` guard in `GameService` before any movement is applied.

### 6. Game Termination
The loop condition is `activeCount(game) >= 2`. When only one player remains active (i.e., all others have reached the final cell), the loop exits and the last player is assigned the final rank automatically.

---

## Game Flow (Sequence Summary)

```
Main
 └─► GameFactory.createGame(n, players, level)
       ├─► selectStrategy(level)          → BoardPlacementStrategy
       ├─► strategy.placeSnakes(n)        → List<Snake>
       ├─► strategy.placeLadders(n)       → List<Ladder>
       ├─► new Board(n, snakes, ladders)
       ├─► new Player × numPlayers
       ├─► new Dice
       └─► new Game(board, dice, players, level)   → Game

 └─► GameService.startGame(game)
       LOOP while activePlayers >= 2:
         player  = queue.poll()
         roll    = dice.roll()
         newPos  = player.position + roll
         if newPos > totalCells → skip (no move)
         player.position = newPos
         if snake at newPos → slide to snake.tail
         if ladder at newPos → climb to ladder.end
         if player.position == totalCells → player.finish(rank++)
         else queue.offer(player)
       END LOOP
       → last active player gets final rank
       → print rankings
```

---

## Input / Output Contract

| Input | Type | Constraint |
|---|---|---|
| `n` | `int` | ≥ 2 |
| `numPlayers` | `int` | ≥ 2 |
| `difficultyLevel` | `String` | `"easy"` or `"hard"` (case-insensitive) |

The board has cells **1 … n²**, with **n snakes** and **n ladders** placed randomly according to the chosen difficulty strategy. Players start at position **0** (off-board) and must land **exactly** on cell **n²** to win.
