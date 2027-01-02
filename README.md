# The Binding of Isaac: Roguelike Dungeon (Project 19)

A 2D top-down roguelike dungeon crawler built in **Standard Desktop Java SE (Swing / Java 2D)** for the Object-Oriented Programming course project.

## Note on Attribution / UI

> **Only `GamePanel.java` was made with AI assistance** because I do not understand UI / Swing rendering yet.
>
> All core OOP classes and game logic (`Entity.java`, `Direction.java`, `HealthContainer.java`, `Player.java`, `Projectile.java`, the `Pickup` hierarchy, `Montster.java`, `Eye.java`, `Spider.java`, `TamerDosny.java`, and `Hanafy.java`) were built by me and my team.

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
        -Map~Direction, BufferedImage~ sprites
        -List~String~ passiveItems
        +Player(xCords, yCords)
        +Player(characterName, xCords, yCords)
        +isInvincible() boolean
        +canFire() boolean
        +tryFire() Projectile
        +addKeys(amount) void
        +addTaemyaMahshya(amount) void
        +addGershnat(amount) void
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

    class Pickup {
        <<abstract>>
        +double SIZE$
        #Pickup(xCords, yCord)
        #applyTo(player)* boolean
        +update(deltatime) void
        +onCollision(other) void
    }

    class RedHeartPickup
    class SoulHeartPickup
    class KeyPickup
    class TaemyaMahshyaPickup
    class GershnatPickup

    class Montster {
        <<abstract>>
        -double maxHp
        -double Hp
        -double contactDamage
        -double speed
        -double damageFlashTimer
        -Player target
        -List~Projectile~ spawnedProjectiles
        #Montster(xCords, yCords, width, height, maxHp, target, speed, contactDamage)
        +takeDamage(damageAmount) void
        +onCollision(other) void
        +update(deltatime) void
        #updateAI(deltatime)* void
        #addProjectile(p) void
        +takeSpawnedProjectiles() List~Projectile~
        #drawHealthBar(g) void
        +isFlashing() boolean
    }

    class Eye {
        -double flapTime
        +Eye(xCords, yCords, target)
        #updateAI(deltatime) void
        +render(g) void
    }

    class Spider {
        -boolean isMoving
        -double stateTime
        -double lungeVx
        -double lungeVy
        -Random random
        +Spider(xCords, yCords, target)
        #updateAI(deltatime) void
        +render(g) void
    }

    class TamerDosny {
        -double fireTime
        -boolean facingLeft
        -Direction lookDirection
        +TamerDosny(xCords, yCords, target)
        #updateAI(deltatime) void
        +render(g) void
    }

    class Hanafy {
        -State state
        -double stateTime
        -double hopVx
        -double hopVy
        -boolean facingLeft
        -Random random
        +Hanafy(xCords, yCords, target)
        +isAirBorne() boolean
        +takeDamage(damageAmount) void
        +onCollision(other) void
        #updateAI(deltatime) void
        +render(g) void
        +getBossPortrait()$ BufferedImage
        -shotgunBurst(target) void
        -Slam() void
    }

    class GamePanel {
        -Player player
        -List~Projectile~ projectiles
        -List~Pickup~ pickups
        -List~Montster~ monsters
        -TestTurret turret
        -Timer gameTimer
        -drawBossHealthBar(g2) void
    }

    class Main {
        +main(args)$ void
    }

    Entity <|-- Player
    HealthContainer <|.. Player
    Entity <|-- Projectile
    Entity <|-- Pickup
    Pickup <|-- RedHeartPickup
    Pickup <|-- SoulHeartPickup
    Pickup <|-- KeyPickup
    Pickup <|-- TaemyaMahshyaPickup
    Pickup <|-- GershnatPickup
    Entity <|-- Montster
    Montster <|-- Eye
    Montster <|-- Spider
    Montster <|-- TamerDosny
    Montster <|-- Hanafy
    Player --> Direction : facing / firing
    Player ..> Projectile : spawns
    Montster --> Player : target
    Montster ..> Projectile : spawns via outbox
    GamePanel --> Player
    GamePanel --> Projectile
    GamePanel --> Pickup
    GamePanel --> Montster
    GamePanel --> Direction
    Main ..> GamePanel : launches
```

---

## OOP Concepts Implemented So Far

| Concept | How It Is Implemented |
| :--- | :--- |
| **Encapsulation** | Fields in `Entity`, `Direction`, `Player`, `Projectile`, `Montster`, `Eye`, `Spider`, `TamerDosny`, and `Hanafy` are `private` with controlled getters/setters. Invalid setup values are rejected with `IllegalArgumentException` in constructors and setters (`width <= 0`, `height <= 0`, blank name, `damage <= 0`, `maxRange <= 0`, `maxHp <= 0`). |
| **Abstraction** | `Entity`, `Pickup`, and `Montster` are `abstract` classes capturing shared state/lifecycle while delegating unique behavior (`updateAI`, `applyTo`, `render`). `HealthContainer` is an `interface` for the Red/Soul Heart contract. |
| **Inheritance** | `Player`, `Projectile`, `Pickup`, `Montster`, and `GamePanel.TestTurret` extend `Entity`. Five pickups extend `Pickup`; `Eye`, `Spider`, `TamerDosny`, and `Hanafy` extend `Montster`. |
| **Polymorphism, Template Method & State Machine** | `Pickup.onCollision(...)` runs the shared collect-and-kill flow and calls subclass `applyTo(Player)`. `Montster.update(...)` counts down hit-flash, calls subclass `updateAI(deltatime)`, then calls `applyVelocity(deltatime)`. `Hanafy` overrides `takeDamage(...)` and `onCollision(...)` to ignore hits while `isAirBorne()`, and drives a 7-state `enum State` boss AI machine (`IDLE`, `HOP`, `CHARGE_SPIT`, `SPIT`, `LEAP_CHARGE`, `LEAP_AIR`, `LAND_SLAM`). |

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
- **Overloaded Constructors:** `Player(xCords, yCords)` chains via `this("3mo3ega", xCords, yCords)` to `Player(characterName, xCords, yCords)`.
- **Heart Container Economy:** Starts at `3.0 / 3.0` Red Hearts, `0.0` Soul Hearts, `12.0`-heart total cap (`DEFAULT_MAX_HEARTS`), Soul-before-Red damage depletion, healing cap, container add/remove (surviving on Soul Hearts if Red containers reach `0`), and `1.0s` i-frames with rapid blink in `render`.
- **Twin-Stick Controls:** 8-directional WASD movement with diagonal normalization (`1.0 / Math.sqrt(2.0)`), and 4-directional Arrow-key shooting (`canFire()`, `tryFire()`) with cooldown (`1.0 / fireRate`) and `25%` momentum inheritance.
- **Consumables & Item Hooks:** `keys`, `taemyaMahshya` (bombs), `gershnat` (coins) with `addKeys`, `addTaemyaMahshya`, `addGershnat`, plus `passiveItems` (`ArrayList<String>`) and active item charge fields.
- **Twin-Stick Split Sprite Sheet (`assets/player_isaac_sheet.png`):** Loads the Binding of Isaac–style split sheet (`320 × 128`) separating `Head` (4 dirs + closed-eye shoot recoil frames) from `Body` (10-frame animated galabeya walk cycle, horizontally flipped for left) plus hurt flinch and death poses — so `3mo3ega` can run one way while shooting another! Falls back cleanly to `assets/player_sheet.png` (`128 × 48`) if missing.

### 5. `Projectile.java` (`extends Entity`)
Shared projectile class for player shots (`fromPlayer = true`) and enemy shots (`fromPlayer = false`):
- **Overloaded Constructors:** Center-based spawn, non-solid (`false`), validates `damage > 0` and `maxRange > 0`, starts at `heightOffset = DEFAULT_HEIGHT` (`18.0`).
- **Range & Drop Arc:** Accumulates `distanceTraveled += Math.hypot(dx, dy)`; drops `heightOffset` to `0.0` during the last 25% (`DROP_START_RATIO = 0.75`); calls `kill()` when `distanceTraveled >= maxRange`.
- **Collision:** Enemy shots damage `Player` and call `kill()`; player shots damage any `Montster` subclass and call `kill()` unless `piercing` is `true`.
- **Sprite Rendering:** Draws cached `assets/ta3mya tears.png` (crispy Egyptian ta3mya with green herb bite) for default player shots over a floor shadow, and color-coded circles for enemy, homing (purple), and poison (green) shots.

### 6. Pickup Hierarchy (`abstract class Pickup extends Entity`)
Using an `abstract class` instead of an `interface` lets all pickups inherit `Entity`, share the `22 × 22` non-solid constructor, and reuse the Template Method in `onCollision`:
- **`Pickup.java`:** Calls `applyTo(Player)` on overlap and calls `kill()` only when collected (so full-HP players don't waste hearts).
- **`RedHeartPickup.java`:** Heals `+1.0` Red Heart if below `maxRedHearts`; renders `assets/issac heart.png`.
- **`SoulHeartPickup.java`:** Adds `+1.0` Soul Heart if total `< DEFAULT_MAX_HEARTS`; renders `assets/soul heart.png`.
- **`KeyPickup.java`:** Adds `+1` key; renders `assets/key.png`.
- **`TaemyaMahshyaPickup.java`:** Adds `+1` bomb (`taemyaMahshya`); renders `assets/taemya mahshya.png`.
- **`GershnatPickup.java`:** Adds `+1` coin (`gershnat`); renders `assets/floos issac.png`.

### 7. Monster Hierarchy (`abstract class Montster extends Entity`)
- **`Montster.java`:** Holds `maxHp`, `Hp`, `contactDamage`, `speed`, `damageFlashTimer`, `target` (`Player`), and `spawnedProjectiles` outbox. Provides `takeDamage`, player-contact `onCollision`, `update` (Template Method calling `updateAI`), `addProjectile`/`takeSpawnedProjectiles`, `drawHealthBar(Graphics2D)`, and `isFlashing()`.
- **`Eye.java`:** Chasing winged eyeball enemy (`DEFAULT_SIZE = 34.0`, `DEFAULT_HP = 7.0`, `DEFAULT_SPEED = 115.0`, `DEFAULT_CONTACT_DAMAGE = 0.5`). Steers smoothly toward `3mo3ega` with a sinusoidal hover wobble. Loads and caches `assets/Eye_Sheet.png` (4 frames of `40 × 40`), plays a ping-pong flap sequence (`0 → 1 → 2 → 3 → 2 → 1`), and pre-builds white-silhouette hit-flash frames.
- **`Spider.java`:** Erratic pause-and-lunge enemy (`DEFAULT_SIZE = 26.0`, `DEFAULT_HP = 6.5`, `DEFAULT_SPEED = 240.0`, `DEFAULT_CONTACT_DAMAGE = 0.5`). Pauses randomly (`0.4s–1.1s`), then dashes straight toward `3mo3ega` with erratic angle jitter (`±0.6 rad`). Loads and caches all 12 frames of `assets/Spider_Sheet.png` (`4 × 3` of `48 × 48`) with crouch anticipation → mid-air leap arc (`jumpLift` + shrinking shadow) → dive → land slam.
- **`TamerDosny.java` (Goblin — ranged kiting enemy):** (`DEFAULT_WIDTH = 36.0`, `DEFAULT_HEIGHT = 44.0`, `DEFAULT_HP = 12.0`, `DEFAULT_SPEED = 110.0`, `DEFAULT_CONTACT_DAMAGE = 0.5`). Uses 3-zone AI: **flees** when `3mo3ega` comes closer than `170 px`, **holds position & shoots** red enemy `Projectile`s (`addProjectile(...)`) between `170–320 px`, and **chases** beyond `320 px`. Loads and caches the full 4-directional `assets/Goblin_Sheet.png` (`4 × 6` of `32 × 44` at `1.5×`).
- **`Hanafy.java` (Floor 1 Boss — Monstro):** `250 HP` boss (`DEFAULT_WIDTH = 84.0`, `DEFAULT_HEIGHT = 72.0`, `DEFAULT_SPEED = 170.0`, `DEFAULT_CONTACT_DAMAGE = 1.0`). Uses a 7-state `enum State` machine (`IDLE`, `HOP`, `CHARGE_SPIT`, `SPIT`, `LEAP_CHARGE`, `LEAP_AIR`, `LAND_SLAM`), fires a 10-shot scattered shotgun cone (`shotgunBurst`) and a 12-shot 360° landing ring (`Slam`), overrides `takeDamage`/`onCollision` to be invulnerable while `isAirBorne()`, flips horizontally to face `3mo3ega`, and renders all 10 `96 × 96` frames of `assets/Monstro_Sheet.png` at `110 × 110` px with a red slam warning ring.

### 8. `GamePanel.java` *(AI-generated test UI)* & `Main.java`
Single-room Swing / Java 2D test arena running at ~60 FPS (`javax.swing.Timer`, `16 ms` tick):
- Basement room with tiled floor, beveled walls, and wall clamping for player and monsters.
- Top HUD bar using pixel-art `issac heart.png` / `soul heart.png` (with derived empty containers and crisp half-heart slicing), plus `KEYS`, `TAEMYA MAHSHYA`, `GERSHNAT`, and `BASEMENT I` badge.
- Bottom **Boss HP bar** featuring `HANAFY`, numeric HP, crimson fill, and his angry `(1,4)` portrait badge from `Monstro_Sheet.png`.
- Spawns all 5 pickups, 1 `Eye`, 1 `Spider`, 1 `TamerDosny`, 1 `Hanafy` boss (airborne Hanafy renders above `3mo3ega`), and a respawning `TestTurret`.
- Game Over overlay with instant restart (`R`).

---

## Assets (`assets/`)

See **[SPRITE_SIZES.md](SPRITE_SIZES.md)** for the full pixel-art canvas, scale (`1 Tile = 32 × 32 → 48 × 48` at `1.5×`), and hitbox reference.

| File | Size | Used By |
| :--- | :---: | :--- |
| `player_isaac_sheet.png` | `320 × 128` | `Player.java` (split Head + Body twin-stick sheet) |
| `player_sheet.png` | `128 × 48` (4 frames) | `Player.java` fallback (`DOWN, RIGHT, LEFT, UP`) |
| `player.png` | `32 × 48` | Single-frame `3mo3ega` sprite |
| `Eye_Sheet.png` | `160 × 40` (4 frames) | `Eye.java` (translucent icy-cyan wings) |
| `Spider_Sheet.png` | `192 × 144` (12 frames) | `Spider.java` (`4 × 3` of `48 × 48` crouch/leap/dive/land) |
| `spider_hires.png` | `64 × 64` | High-detail orange Spider-Man hoodie reference sprite |
| `Goblin_Sheet.png` | `192 × 176` (24 frames) | `TamerDosny.java` (`4 × 6` of `32 × 44`, `DOWN/RIGHT/LEFT/UP`) |
| `Monstro_Sheet.png` | `480 × 192` (10 frames) | `Hanafy.java` (`5 × 2` of `96 × 96`, 32-color dual-angle boss sheet) |
| `ta3mya boom.png` | — | Explosion sprite ready for upcoming `Bomb` |
| `ta3mya tears.png` | `16 × 16` | `Projectile.java` (player shots) |
| `issac heart.png` | `16 × 16` | `RedHeartPickup.java` & HUD hearts |
| `soul heart.png` | `16 × 16` | `SoulHeartPickup.java` & HUD Soul Hearts |
| `key.png` | `16 × 20` | `KeyPickup.java` |
| `floos issac.png` | `22 × 22` | `GershnatPickup.java` |
| `taemya mahshya.png` | `24 × 24` | `TaemyaMahshyaPickup.java` (spicy red center) |
| `taemya mahshya_flash.png` | `24 × 24` | Ready for upcoming `Bomb` red-flash animation |

---

## How to Run

1. Open `F:\OOP project` in **IntelliJ IDEA** (or compile with `javac src/*.java` and run `java -cp src Main`).
2. Run **`Main.java`** with the working directory set to the project root so `assets/` resolves properly.

### Controls & Debug Test Keys

| Key | Action |
| :--- | :--- |
| **`W / A / S / D`** | Move (8 directions, normalized diagonals) |
| **`Arrow Keys`** | Shoot ta3mya `Projectile` (4 directions, momentum inheritance) |
| **`F`** | Spawn an extra `Eye` enemy |
| **`G`** | Spawn an extra `Spider` enemy |
| **`T`** | Spawn an extra `TamerDosny` (Goblin) enemy |
| **`B`** | Spawn an extra `Hanafy` boss |
| **`J`** | Add `+1.0` Soul Heart (test Soul-before-Red damage) |
| **`H`** | Heal `+1.0` Red Heart (capped at `maxRedHearts`) |
| **`U`** | Add `+1.0` filled Red Heart container (up to `12.0`) |
| **`K`** | Remove `1.0` Red Heart container (test Devil Deal survival/death) |
| **`R`** | Reset the room, pickups, monsters & revive |

---

## Roadmap (Next Steps)

- [x] **Core Entities:** `Entity`, `Direction`, `HealthContainer`, `Player`, `Projectile`
- [x] **Pickups:** `Pickup`, `RedHeartPickup`, `SoulHeartPickup`, `KeyPickup`, `TaemyaMahshyaPickup`, `GershnatPickup`
- [x] **Complete Monster Roster & Floor 1 Boss:** `Montster`, `Eye`, `Spider`, `TamerDosny` (Goblin), and `Hanafy` (`250 HP` Boss AI State Machine)
- [ ] **Obstacles & Bombs:** `Rock`, `Poop`, and timed `Bomb` (using `taemya mahshya.png` + `taemya mahshya_flash.png`)
- [ ] **Item Design Patterns:**
  - *Mutant Spider* (Decorator Pattern on weapon firing)
  - *Spoon Bender* (Strategy Pattern homing trajectory)
  - *Brimstone* (Weapon State Machine laser)
  - *The D6* / *Yum Heart* (Command Pattern active items)
- [ ] **Dungeon World:** Seeded procedural `Floor` graph (12–20 rooms), `Room` types, locked `Door`s, room-clear combat lockdown
- [ ] **Persistence:** Save/load floor seeds, unlocked achievements, and best run logs
