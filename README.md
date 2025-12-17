# Guard and Towers - AI Engine

A high-performance AI engine for the strategic board game **Guard and Towers**, built in Java. This project implements advanced game-tree search algorithms with multiple optimizations to achieve competitive play within strict time constraints.

## Overview

Guard and Towers is a two-player abstract strategy game played on a 7×7 board. Each player controls:
- **1 Guard** - the key piece that must reach the opponent's base or capture the enemy guard to win
- **Multiple Towers** - pieces of varying heights (1-7) that can move, stack, and capture

The AI uses bitboard representation for efficient state management and implements Alpha-Beta search with several optimizations to find strong moves quickly.

---

## Features

### Core Components

| Component | Description |
|-----------|-------------|
| [`AlphaBetaAI`](src/main/java/com/boardgame/ai/AlphaBetaAI.java) | Main search algorithm with iterative deepening |
| [`MiniMaxAI`](src/main/java/com/boardgame/ai/MiniMaxAI.java) | Reference implementation for comparison |
| [`EvaluateGameState`](src/main/java/com/boardgame/ai/EvaluateGameState.java) | Position evaluation with multiple heuristics |
| [`MoveGenerator`](src/main/java/com/boardgame/MoveGenerator.java) | Legal move generation using bitboards |
| [`TranspositionTable`](src/main/java/com/boardgame/TranspositionTable.java) | Zobrist hashing for position caching |
| [`GameState`](src/main/java/com/boardgame/GameState.java) | Board representation and move application |

### Search Optimizations

- **Alpha-Beta Pruning** - Eliminates branches that cannot affect the final decision
- **Iterative Deepening** - Searches progressively deeper within time limits
- **Principal Variation Search (PVS)** - Uses null-window search for non-PV nodes
- **Transposition Table** - Caches evaluated positions using Zobrist hashing
- **Move Ordering** - Prioritizes promising moves (captures, stacks, TT best moves)

### Evaluation Heuristics

- **Material Score** - Weighted tower heights
- **Forward Bonus** - Rewards piece advancement toward opponent's side
- **Guard Position** - Evaluates guard safety and winning proximity
- **Offense Bonus** - Rewards towers aligned with enemy guard (within 5×5 area)
- **Defense Bonus** - Rewards towers protecting own guard (3×3 area, max 3 towers)
- **Killer Bonus** - Rewards towers at optimal striking distance (height = distance to opponent)
- **Short/Middle Bonus** - Rewards 2-3 height towers in central positions
- **Long/Edge Bonus** - Rewards 6-7 height towers on board edges

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+

### Build

```bash
# Build with tests
mvn clean install

# Build without tests
mvn clean install -Dmaven.test.skip=true

# Create executable JAR
mvn clean package -DskipTests
```

The JAR file will be located in the `target/` directory, e.g., `guardtowers-1.0.jar`.

### Run the AI Client

Connect to a game server:

```bash
# Using Maven
mvn exec:java -Dexec.mainClass="com.boardgame.client.GameClient" -Dexec.args="<host> <port>"

# Using JAR
java -jar target/guardtowers-1.0.jar <host> <port>
```

**Examples:**
```bash
java -jar ./target/guardtowers-1.0.jar game.guard-and-towers.com 35001
mvn exec:java -Dexec.mainClass="com.boardgame.client.GameClient" -Dexec.args="localhost 5555"
```

---

## Benchmarks

**Test Configuration:** MacBook Air M3 (2024), 8-core Apple M3, 8GB RAM, macOS Ventura 14.0

### Alpha-Beta Search Performance

| Configuration | Total Time | Avg per Position | Speedup |
|--------------|------------|------------------|---------|
| Baseline | 8,765 ms | 134.86 ms | 1.0× |
| + Move Ordering V1 | 4,313 ms | 66.36 ms | 2.0× |
| + Transposition Table | 4,025 ms | 61.92 ms | 2.2× |
| + PVS | 3,589 ms | 55.23 ms | 2.4× |
| + Move Ordering V2 | 3,536 ms | 54.41 ms | **2.5×** |

### Component Benchmarks

| Component | Total Time (65 positions) | Avg per Position |
|-----------|---------------------------|------------------|
| MoveGenerator | 187.20 ms | 2.88 ms |
| Evaluate V1 | 19.16 ms | 0.29 ms |
| Evaluate V2 | 77.77 ms | 1.20 ms |
| MiniMax (depth 6) | 153,681 ms | 2,364 ms |

### Optimization Details

- **Move Ordering V1** - Heuristic-based scoring: winning moves, captures, stack height, center control, forward movement
- **Move Ordering V2** - V1 + best move from transposition table prioritized first
- **Transposition Table** - Caches evaluated positions to avoid redundant computation
- **PVS** - Null-window search for all moves after the first (principal variation)

---

## Running Tests

```bash
# All tests
mvn test

# Specific benchmark tests
mvn -Dtest=MoveGeneratorBenchmarkTest test
mvn -Dtest=AlphaBetaBenchmarkTest test
mvn -Dtest=MiniMaxBenchmarkTest test
mvn -Dtest=EvaluateBenchmarkTest test

# Move generation correctness
mvn -Dtest=MiniMaxAITest test
```

---

## Project Structure

```
src/
├── main/java/com/boardgame/
│   ├── ai/
│   │   ├── AlphaBetaAI.java          # Primary search implementation
│   │   ├── MiniMaxAI.java            # Reference search implementation
│   │   ├── EvaluateGameState.java    # Position evaluation
│   │   └── EvolutionaryTrainer.java  # Weight tuning via evolution
│   ├── client/
│   │   └── GameClient.java           # Server connection handler
│   ├── BitboardUtils.java            # Bitboard operations
│   ├── GameState.java                # Board state representation
│   ├── GameStateGenerator.java       # FEN parsing and state creation
│   ├── Move.java                     # Move representation
│   ├── MoveGenerator.java            # Legal move generation
│   ├── MoveType.java                 # Move categories (NORMAL, STACK, CAPTURE)
│   ├── SortMoves.java                # Move ordering heuristics
│   ├── TimeManagement.java           # Time allocation strategy
│   └── TranspositionTable.java       # Zobrist hashing and caching
└── test/java/com/boardgame/
    └── benchmark/                    # Performance tests
```

---

## FEN Notation

The game uses a FEN-like notation to represent board positions:

```
r1r1r1RGr1r1r1/7/7/7/7/7/b1b1b1BGb1b1b1 r
```

- `RG` / `BG` - Red/Blue Guard
- `r1`-`r7` / `b1`-`b7` - Red/Blue Tower (height 1-7)
- Numbers - Empty squares
- `/` - Row separator
- Final `r` or `b` - Side to move

---

## Evolutionary Weight Tuning

The project includes an evolutionary algorithm for tuning evaluation weights:

```bash
mvn clean compile exec:java -Dexec.mainClass="com.boardgame.ai.EvolutionaryTrainer"
```

Configure parameters in [`EvolutionaryTrainer.java`](src/main/java/com/boardgame/ai/EvolutionaryTrainer.java):
- `POPULATION_SIZE` - Number of individuals per generation
- `GENERATIONS` - Total evolution cycles
- `GAMES_PER_MATCH` - Games played per matchup
- `MUTATION_RATE` - Probability of weight mutation
- `MUTATION_STEP` - Magnitude of weight changes

---

## Tech Stack

- **Java 17** - Core language
- **Maven** - Build and dependency management
- **JUnit 5** - Testing framework
- **Bitboards** - Efficient board representation using 64-bit integers
- **Zobrist Hashing** - Fast position identification for transposition table