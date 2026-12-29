# Sprite & Hitbox Pixel Size Guide — Project 19 (The Binding of Isaac)

> **Master Scale Rule:** **`1 Tile = 32 × 32` px in Aseprite** → drawn at **`1.5×` (`48 × 48` px)** on screen.
>
> This matches the `32 × 48` px `3mo3ega` sprite (`1.5×` = `48 × 72` px) so every asset shares consistent pixel thickness.

---

## 1. Hero & Projectiles

| Asset | Aseprite Canvas (px) | Drawn on Screen (`1.5×`) | Collision Hitbox (px) |
| :--- | :---: | :---: | :---: |
| **Player (`3mo3ega`)** | `32 × 48` *(done)* | `48 × 72` | `36 × 48` |
| **Player Shot (`Projectile` / Ta3mya)** | `12 × 12` *(or `16 × 16`)* | `16 × 16` to `20 × 20` | `14 × 14` |
| **Enemy Blood Shot** | `12 × 12` | `16 × 16` | `14 × 14` |
| **Brimstone Laser Segment** *(repeatable)* | `32 × 16` | `48 × 24` tiled across room | `24` px thick beam |

---

## 2. Bombs (`TaemyaMahshya`) & Explosions

| Asset | Aseprite Canvas (px) | Drawn on Screen (`1.5×`) | Gameplay Size / Hitbox |
| :--- | :---: | :---: | :---: |
| **Bomb Pickup (on floor)** | `16 × 18` | `24 × 27` | `22 × 22` hitbox |
| **Placed Bomb (lit & pulsing, 2s fuse)** | `24 × 24` *(or `24 × 28`)* | `36 × 36` *(or `36 × 42`)* | `28 × 28` hitbox |
| **Bomb Explosion Cloud** *(3–5 frames)* | `64 × 64` *(or `80 × 80`)* | `110 × 110` to `128 × 128` | **`80–90` px blast radius** *(breaks adjacent rocks & secret doors)* |
| **Scorch Mark** *(optional, left on floor)* | `48 × 48` | `72 × 72` | No hitbox |

---

## 3. Monsters & Floor 1 Boss

| Asset | Aseprite Canvas (px) | Drawn on Screen (`1.5×`) | Collision Hitbox (px) |
| :--- | :---: | :---: | :---: |
| **Eye** *(Attack Eye)* | `20 × 20` *(or `24 × 20` w/ wings)* | `30 × 30` | `26 × 26` |
| **Spider** | `24 × 18` *(or `24 × 24`)* | `36 × 27` | `28 × 24` |
| **Goblin** *(ranged)* | `28 × 36` *(or `32 × 40`)* | `42 × 54` | `36 × 44` |
| **Monstro (Boss, 250 HP)** | `64 × 56` *(or `64 × 64`)* | `96 × 84` to `96 × 96` *(~2×2 tiles)* | `84 × 72` |

---

## 4. Pickups, Chests & Items

| Asset | Aseprite Canvas (px) | Drawn on Screen (`1.5×`) | Collision Hitbox (px) |
| :--- | :---: | :---: | :---: |
| **Red Heart / Soul Heart Pickup** | `16 × 16` | `24 × 24` | `22 × 22` |
| **Key Pickup** | `14 × 20` *(or `16 × 16`)* | `21 × 30` | `22 × 22` |
| **Coin (`Gershnat`) Pickup** | `16 × 16` | `24 × 24` | `22 × 22` |
| **Reward Chest** | `28 × 24` | `42 × 36` | `38 × 32` |
| **Item Pedestal (stone stand)** | `28 × 24` | `42 × 36` | `36 × 32` |
| **Item Icons** *(Mutant Spider, Spoon Bender, Brimstone, The D6, Yum Heart)* | `24 × 24` | `36 × 36` *(floats over pedestal)* | Collected on pedestal touch |

---

## 5. Room Tiles, Obstacles & Doors

| Asset | Aseprite Canvas (px) | Drawn on Screen (`1.5×`) | Collision Hitbox (px) |
| :--- | :---: | :---: | :---: |
| **Floor Tile** | `32 × 32` | `48 × 48` | Walkable |
| **Rock** *(broken by bombs)* | `32 × 32` | `48 × 48` | `44 × 44` |
| **Poop** *(broken by tears, 4 stages)* | `32 × 32` | `48 × 48` | `44 × 44` |
| **Door** *(Normal / Locked / Boss / Cracked Secret)* | `48 × 32` *(rotate for left/right)* | `72 × 48` | `56 × 36` trigger zone |
| **Trapdoor** *(to Catacombs after Monstro)* | `32 × 32` | `48 × 48` | `36 × 36` trigger zone |

---

## 6. Top HUD Icons

| Asset | Aseprite Canvas (px) | Drawn on Screen |
| :--- | :---: | :---: |
| **HUD Hearts** *(Full Red, Half Red, Empty, Full Soul, Half Soul)* | `16 × 16` | `20 × 20` to `24 × 24` |
| **HUD Mini Icons** *(Key, Bomb, Coin)* | `16 × 16` | `18 × 18` |
| **Equipped Active Item Box** *(The D6 / Yum Heart)* | `24 × 24` | `36 × 36` |

---

## Aseprite Export Tip

Export every sprite as **PNG with a transparent background** (`File → Export → .png`) into `assets/` (e.g. `assets/fly.png`, `assets/bomb.png`). Keep pixel art crisp when drawing in Java 2D with:

```java
g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
```
