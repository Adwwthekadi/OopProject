# The Binding of Isaac: Roguelike Dungeon (Project 19)

A 2D top-down roguelike dungeon crawler built in **Standard Desktop Java SE (Swing / Java 2D)** for the Object-Oriented Programming course project.

## Note on Attribution / UI

> **Only `GamePanel.java` was made with AI assistance** because I do not understand UI / Swing rendering yet.
>
> All core OOP classes and game logic (`Entity.java`, `Direction.java`, `HealthContainer.java`, `Player.java`, and `Projectile.java`) were built by me.

---

## Current Architecture (UML Class Diagram)

```mermaid
classDiagram
    class Entity {
        <<abstract>>
        -double xCords
        -double yCords
        -double xVelocity
        -double yVelocity
        -double width
        -double height
        -boolean alive
        -boolean isSolid
        -double heightOffset
        #Entity(xCords, yCords, width, height, isSolid)
        +update(deltatime)* void
        +render(g)* void
        +onCollision(other) void
        #applyVelocity(deltatime) void
        +getHitbox() Rectangle2D.Double
        +intersects(other) boolean
        +getCenterx() double
        +getCentery() double
        +kill() void
    }

    class HealthContainer {
        <<interface>>
        +getRedHearts() double
        +getMaxRedHearts() double
        +getSoulHearts() double
        +getTotalHearts() double
        +isAlive() boolean
        +takeDamage(damageAmount) boolean
        +healRedHearts(healAmount) void
        +addRedHeartContainer(addAmount, fillNewContainers) void
        +removeRedHeartContainer(removeAmount) void
        +addSoulHearts(soulHeartAmount) void
    }

    class Direction {
        <<enumeration>>
        NONE
        UP
        DOWN
        LEFT
        RIGHT
        -int dx
        -int dy
        +getDx() int
        +getDy() int
        +isActive() boolean
        +opposite() Direction
    }

    class Player {
        -String characterName
        -double redHearts
        -double maxRedHearts
        -double soulHearts
        -double invincibilityTimer
        -int keys
        -int taemyaMahshya
        -int gershnat
        -double ta3myaDamage
        -double fireRate
        -double speed
        -double ta3myaSpeed
        -double ta3myaRange
        -double fireCooldownTimer
        -Direction firingDirection
        -Direction facingDirection
        -List~String~ passiveItems
        +Player(xCords, yCords)
        +Player(characterName, xCords, yCords)
        +isInvincible() boolean
        +canFire() boolean
        +tryFire() Projectile
    }

    class Projectile {
        -double damage
        -double maxRange
        -double distanceTraveled
        -boolean fromPlayer
        -boolean piercing
        -boolean poison
        -boolean homing
        +Projectile(centerX, centerY, vx, vy, damage, maxRange, fromPlayer)
        +Projectile(centerX, centerY, vx, vy, damage, maxRange, size, fromPlayer)
    }

    class GamePanel {
        -Player player
        -List~Projectile~ projectiles
        -TestTurret turret
        -Timer gameTimer
    }

    class Main {
        +main(args)$ void
    }

    Entity <|-- Player
    HealthContainer <|.. Player
    Entity <|-- Projectile
    Player --> Direction : facing / firing
    Player ..> Projectile : spawns
    GamePanel --> Player
    GamePanel --> Projectile
    GamePanel --> Direction
    Main ..> GamePanel : launches
```

---

## OOP Concepts Implemented So Far

| Concept | How It Is Implemented |
| :--- | :--- |
| **Encapsulation** | All fields in `Entity`, `Direction`, `Player`, and `Projectile` are `private` with controlled getters/setters. Invalid values are rejected with `IllegalArgumentException` in constructors and setters (`width <= 0`, `height <= 0`, blank name, `damage <= 0`, `maxRange <= 0`). |
| **Abstraction** | `Entity` is an `abstract` base class defining what every world object must do without concrete details. `HealthContainer` defines the Red/Soul Heart contract without tying pickups or UI to `Player`'s internals. |
| **Inheritance** | `Player`, `Projectile`, and `GamePanel.TestTurret` extend `Entity`, reusing position, velocity, hitbox, collision checks, and lifecycle state. |
| **Polymorphism** | `update(double)`, `render(Graphics2D)`, and `onCollision(Entity)` are overridden per subclass so the engine can manage different entities uniformly. |

---

## Everything Built Till Now (`src/`)

### 1. `Entity.java`
Abstract base class for every physical object in a room:
- **Fields:** `xCords`, `yCords`, `xVelocity`, `yVelocity`, `width`, `height`, `alive`, `isSolid`, `heightOffset` (used for projectile drop arc).
- **Constructor:** Validates `width > 0` and `height > 0`; initializes velocity to `0.0`, `heightOffset` to `0.0`, and `alive` to `true`.
- **Shared Physics & Collision:** `applyVelocity(deltatime)`, `getHitbox()` (`Rectangle2D.Double`), `intersects(Entity other)`, `getCenterx()`, `getCentery()`, `kill()`.
- **Validation:** `setWidth` and `setHeight` reject non-positive values.
- **Polymorphic Hooks:** Abstract `update(double)` and `render(Graphics2D)`, plus overridable `onCollision(Entity)`.

### 2. `Direction.java`
Immutable enum representing cardinal directions with unit vectors (Java 2D Y-axis points downward):
- Constants: `NONE(0, 0)`, `UP(0, -1)`, `DOWN(0, 1)`, `LEFT(-1, 0)`, `RIGHT(1, 0)`.
- Helpers: `getDx()`, `getDy()`, `isActive()` (`this != NONE`), and `opposite()`.

### 3. `HealthContainer.java`
Interface defining the Binding of Isaac **Heart Container Economy**:
- Getters: `getRedHearts()`, `getMaxRedHearts()`, `getSoulHearts()`, `getTotalHearts()`, `isAlive()`.
- Actions: `takeDamage(double)`, `healRedHearts(double)`, `addRedHeartContainer(double, boolean)`, `removeRedHeartContainer(double)` (ready for Devil Deals / items), `addSoulHearts(double)`.

### 4. `Player.java` (`extends Entity implements HealthContainer`)
Playable hero (`3mo3ega` by default) featuring:
- **Overloaded Constructors:** `Player(xCords, yCords)` chains via `this("3mo3ega", xCords, yCords)` to `Player(characterName, xCords, yCords)`, which calls `super(...)` and initializes all default stats.
- **Heart Container Economy:**
  - Starts with `3.0` / `3.0` Red Hearts, `0.0` Soul Hearts, and enforces a `12.0`-heart total cap (`DEFAULT_MAX_HEARTS`).
  - `takeDamage`: drains Soul Hearts **first**, then overflows to Red Hearts, starts `1.0s` invincibility frames (`invincibilityTimer`), and calls `kill()` when total health reaches `0`.
  - `healRedHearts`: refills Red Hearts only, capped at `maxRedHearts` (never refills Soul Hearts).
  - `addRedHeartContainer`: adds container capacity up to `12.0`, optionally fills it, and trims overflow Soul Hearts.
  - `removeRedHeartContainer`: shrinks `maxRedHearts` first, clamps `redHearts`, and only kills if `getTotalHearts() <= 0` (so the player can survive on Soul Hearts).
  - `addSoulHearts`: adds temporary armor hearts up to `12.0 - maxRedHearts`.
- **Invincibility Frames (i-Frames):** `isInvincible()` checks `invincibilityTimer > 0.0`, `update` counts it down, and `render` creates a rapid blink effect.
- **Twin-Stick Controls:**
  - **8-directional WASD movement** (`updateMovementVector()`) with opposite keys canceling and diagonal normalization (`1.0 / Math.sqrt(2.0)`).
  - **4-directional Arrow-key firing** (`canFire()`, `tryFire()`) with fire-rate cooldown (`1.0 / fireRate`) and `25%` momentum inheritance (`DEFAULT_CARRY_ON_SPEED`).
- **Consumables & Item Hooks:** `keys` (`0`), `taemyaMahshya` / bombs (`1`), `gershnat` / coins (`0`), plus `passiveItems` (`ArrayList<String>`) and active item charge fields (`activeItemName`, `activeItemCharge`, `activeItemMaxCharge`).
- **Rendering:** Draws floor shadow, body, head, and directional eyes tracking `firingDirection` or `facingDirection`.

### 5. `Projectile.java` (`extends Entity`)
Shared projectile class for both player shots (`fromPlayer = true`) and enemy shots (`fromPlayer = false`):
- **Overloaded Constructors:** Center-based spawn (`centerX - size / 2.0`, `centerY - size / 2.0`), non-solid (`false`), validates `damage > 0` and `maxRange > 0`, starts at `heightOffset = DEFAULT_HEIGHT` (`18.0`).
- **Range & Drop Arc:** Accumulates `distanceTraveled += Math.hypot(dx, dy)` each frame; during the last 25% (`DROP_START_RATIO = 0.75`), drops `heightOffset` to `0.0`, and calls `kill()` once `distanceTraveled >= maxRange`.
- **Collision:** Enemy projectiles (`!fromPlayer`) hitting `Player` call `player.takeDamage(damage)` and then `kill()`.
- **Modifier Hooks:** `piercing`, `poison`, and `homing` flags with getters/setters and color-coded rendering (red = enemy, purple = homing, green = poison, light blue = default).
- **3D-Style Rendering:** Draws a dark shadow on the floor and shifts the projectile body upward by `heightOffset`.

### 6. `GamePanel.java` *(AI-generated test UI)* & `Main.java`
Single-room Swing / Java 2D test arena running at ~60 FPS (`javax.swing.Timer`, `16 ms` tick):
- Basement room with tiled floor, beveled walls, and wall clamping for entities.
- Top HUD bar showing hero name, drawn Red Hearts (full/half/empty containers), blue Soul Hearts, Keys, Bombs, Coins, and `BASEMENT I` badge.
- Includes a `TestTurret` (`extends Entity`) that fires red damaging projectiles toward the player, takes damage from player shots, displays an HP bar, and respawns after `3.0s`.
- Game Over overlay with instant restart (`R`).

---

## How to Run

1. Open `OOPproject` in **IntelliJ IDEA** (or compile with `javac src/*.java` and run `java -cp src Main`).
2. Run **`Main.java`**.

### Controls & Debug Test Keys

| Key | Action |
| :--- | :--- |
| **`W / A / S / D`** | Move (8 directions, normalized diagonals) |
| **`Arrow Keys`** | Shoot `Projectile` (4 directions, momentum inheritance) |
| **`J`** | Add `+1.0` Soul Heart (test Soul-before-Red damage) |
| **`H`** | Heal `+1.0` Red Heart (capped at `maxRedHearts`) |
| **`U`** | Add `+1.0` filled Red Heart container (up to `12.0`) |
| **`K`** | Remove `1.0` Red Heart container (test Devil Deal survival/death) |
| **`R`** | Reset the room & revive |

---

## Roadmap (Next Steps)

- [ ] **Monsters (`extends Entity`):** Abstract `Monster` → `Fly`, `Spider`, `Goblin`, and `Monstro` (Floor 1 Boss state machine)
- [ ] **Obstacles & Bombs:** `Rock`, `Poop`, and timed `Bomb` explosions
- [ ] **Pickups:** `RedHeartPickup`, `SoulHeartPickup`, `KeyPickup`, `BombPickup`, `CoinPickup`, `ItemPedestal`
- [ ] **Item Design Patterns:**
  - *Mutant Spider* (Decorator Pattern on weapon firing)
  - *Spoon Bender* (Strategy Pattern homing trajectory)
  - *Brimstone* (Weapon State Machine laser)
  - *The D6* / *Yum Heart* (Command Pattern active items)
- [ ] **Dungeon World:** Seeded procedural `Floor` graph (12–20 rooms), `Room` types, locked `Door`s, room-clear combat lockdown
- [ ] **Persistence:** Save/load floor seeds, unlocked achievements, and best run logs
