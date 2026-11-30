# CS 3354 Team 1 Project — Trap Tile

## Team members

| Full Name            | GitHub nickname  |
| -------------------- | ---------------- |
| Adiyat Abubakirov    | kezy228-pixel    |
| Eladio Gonzalez      | eladiogonz07-max |
| Benjamin Guzman      |                  |
| Brume Esabunor-Nukie | Brume15          |

## Overview

- Starter source: <https://github.com/albertocahdez/cs3354>
- Copied only `groupproject/` from instructor commit `00e1fd7a0382c1e8b8d405e6ad0f2aaedce4acdd`.
- The lecture exercises are not needed for this game.
- Full specification: `groupproject/edu/txst/project/requirements.md`.
- `README.txt` is the short plain-text summary required for the Canvas ZIP; this file is the full version.
- Code walkthrough and Git workflow: `TRAP_TILE_GUIDE.md`.

## Feature Added: Trap Tile

A reusable freeze trap.

- CSV tile code `4`, drawn **red**.
- Attempting to enter it adds **exactly 3 steps**.
- The player does **not** move and the trap is **not** consumed — every repeat attempt costs another 3.
- No extra normal-move step is charged for a trap attempt (3 total, not 4).
- Walls and board edges still cost 0 steps.
- The penalty lowers the final score through the existing `-steps` term; it is never subtracted a second time.

### Tile codes

| Code | Tile   | Color      |
| ---- | ------ | ---------- |
| 0    | Floor  | Light gray |
| 1    | Wall   | Dark gray  |
| 2    | Coin   | Yellow     |
| 4    | Trap   | Red        |
| 5    | Exit   | Magenta    |
| 6    | Player | Blue       |

Score on reaching the exit: `score = steps * -1 + coins * 5`.

## Build & Run

From the repository root. Requires **JDK 14+** (the starter uses arrow `switch`).

```bash
mkdir -p build/classes
javac -d build/classes groupproject/edu/txst/project/*.java
java -cp build/classes edu.txst.project.MazeGUI
```

## Testing the Game and Trap Tile Feature

### 1. Manual Testing: Trap Tile Feature

1. Launch the game and use **Game > Open** to load `tests/levels/trap-demo.csv`.
2. The blue player starts directly left of a red trap. The **Steps** counter shows `0`.
3. Press **Right**: The player stays in place, the trap remains red, and **Steps** shows `3`.
4. Press **Right** again: The player stays in place, and **Steps** shows `6`.
5. Press **Up** into the wall: The player is blocked, and **Steps** stays `6` (walls cost 0 steps).
6. Press **Down**, **Right**, **Right**, **Up**: The player successfully navigates around the trap to its right side.
7. Use **Game > Reset**: The player returns to the start, the trap is red, and **Steps** resets to `0`.
8. Press **Right**: The trap penalty triggers again, and **Steps** shows `3`.

### 2. Automated Testing: Trap Tile Feature

From the repository root, compile and run the regression test suite:

```bash
mkdir -p build/classes
javac -d build/classes groupproject/edu/txst/project/*.java tests/edu/txst/project/TrapTileTest.java
java -cp build/classes edu.txst.project.TrapTileTest
```

Expected Output:

```text
PASS: four directions, repeated traps, existing steps, walls, edges,
floor movement, CSV loading, detour, original board, and reset.
```

- No AssertionError should be thrown.

## Manual Testing: Base Game Functionality

Load any of the submission levels (level1.csv, level2.csv, or level3.csv) using Game > Open and verify the core mechanics:

- Step Counter: Increments by 1 for every valid move onto a floor, coin, or exit tile.
- Coin Counter: Increments by 1 when the player moves onto a yellow coin tile (the tile then becomes a floor).
- Win Condition & Score: Reaching the magenta exit triggers a victory dialog. The final score is correctly calculated using the formula: (steps _ -1) + (coins _ 5).
- Reset: Using Game > Reset clears the step and coin counters back to 0 and restores the board to its initial state.

# Understanding the Game and the Trap Feature

## Start here

A small Java maze game. You control the blue square with the arrow keys and try to reach the
magenta exit. Dark gray = walls, light gray = paths, yellow = coins, red = traps.
Coins help your score; the requirements do not require collecting all of them.

Score = `5 × coins − steps`. Fewer steps and more coins score better. Negative scores are possible.

The starter shipped with intentional bugs. The team's job was to finish the base game and add one
custom feature. The trap is that feature — no new game and no rewrite.

## What the trap does

Standing directly left of a trap, pressing **Right** is an _attempt_ to enter it:

- the engine adds 3 to the step total,
- the player stays where they were,
- the trap is still there, so pressing Right again adds another 3.

The player must find a path around it. There is no timer and no lost keyboard turn — "freeze" means
this attempted move does not change the position. **Level builders must leave a route around every trap.**

## The level is data

Each CSV is a 6-row × 10-column grid of integers:

| Code | Tile   |
| ---- | ------ |
| 0    | floor  |
| 1    | wall   |
| 2    | coin   |
| 4    | trap   |
| 5    | exit   |
| 6    | player |

Rows and columns are zero-based. In the demo the player is at row 1, column 1 and the trap at row 1, column 2.

`4` is the tile **type**; `3` is the **cost** of triggering it. Two separate ideas — the tile code does
not compute the cost. The existing CSV loader already parses any integer, including `4`, so it needed no change.

## How the classes work together

| Class            | Responsibility                                                                               |
| ---------------- | -------------------------------------------------------------------------------------------- |
| `BoardLoader`    | interface describing a way to load a `Board` from a filename                                 |
| `CSVBoardLoader` | implements that interface by reading numbers from a CSV                                      |
| `Board`          | holds the grid, gets/sets cells, holds the `StepCounter` and coin count                      |
| `StepCounter`    | private `steps` value changed only through its methods                                       |
| `GameEngine`     | knows the player position and decides what a move does                                       |
| `MazeGUI`        | draws the board, receives keys, updates the labels (`GamePanel` draws, `InfoPanel` displays) |

Flow for one arrow press:

```text
keyboard -> MazeGUI -> GameEngine.movePlayer -> Board / StepCounter
         -> MazeGUI reads engine.getSteps() -> label refresh + board repaint

```
