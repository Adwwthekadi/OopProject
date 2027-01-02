import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Playable single-room Swing / Java 2D test arena for testing Player movement,
 * shooting, Projectile range/drop/collision, Red & Soul Hearts, and i-frames.
 */
public class GamePanel extends JPanel implements KeyListener {

    public static final int PANEL_WIDTH = 900;
    public static final int PANEL_HEIGHT = 600;
    private static final int HUD_HEIGHT = 56;
    private static final int WALL_THICKNESS = 48;

    private final int roomLeft = WALL_THICKNESS;
    private final int roomTop = HUD_HEIGHT + WALL_THICKNESS;
    private final int roomRight = PANEL_WIDTH - WALL_THICKNESS;
    private final int roomBottom = PANEL_HEIGHT - WALL_THICKNESS;

    private Player player;
    private final List<Projectile> projectiles;
    private TestTurret turret;
    private final List<Pickup> pickups = new ArrayList<>();
    private final List<Montster> monsters = new ArrayList<>();
    private double turretRespawnTimer;

    private final List<Direction> heldFireDirections;
    private final Timer gameTimer;
    private long lastFrameNanos;

    private BufferedImage hudRedHeart;
    private BufferedImage hudEmptyHeart;
    private BufferedImage hudSoulHeart;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(new Color(28, 22, 20));
        setFocusable(true);
        setDoubleBuffered(true);
        addKeyListener(this);

        this.projectiles = new ArrayList<>();
        this.heldFireDirections = new ArrayList<>();
        loadHudSprites();

        resetRoom();

        this.lastFrameNanos = System.nanoTime();
        this.gameTimer = new Timer(16, e -> tick());
        this.gameTimer.start();
    }

    private void loadHudSprites() {
        try {
            hudRedHeart = ImageIO.read(new File("assets/issac heart.png"));
            hudEmptyHeart = deriveEmptyHeart(hudRedHeart);
            try {
                hudSoulHeart = ImageIO.read(new File("assets/soul heart.png"));
            } catch (IOException ex) {
                hudSoulHeart = deriveSoulHeart(hudRedHeart);
            }
        } catch (IOException e) {
            System.out.println("Could not load assets/issac heart.png for HUD, using fallback drawing.");
            hudRedHeart = null;
            hudEmptyHeart = null;
            hudSoulHeart = null;
        }
    }

    private static BufferedImage deriveEmptyHeart(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int py = 0; py < src.getHeight(); py++) {
            for (int px = 0; px < src.getWidth(); px++) {
                int argb = src.getRGB(px, py);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int r = (argb >>> 16) & 0xFF;
                int gr = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                if (r < 40 && gr < 40 && b < 40) {
                    out.setRGB(px, py, argb); // keep black outline
                } else {
                    out.setRGB(px, py, 0xFF3E3236); // muted dark empty container
                }
            }
        }
        return out;
    }

    private static BufferedImage deriveSoulHeart(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int py = 0; py < src.getHeight(); py++) {
            for (int px = 0; px < src.getWidth(); px++) {
                int argb = src.getRGB(px, py);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int r = (argb >>> 16) & 0xFF;
                int gr = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                if ((r < 40 && gr < 40 && b < 40) || (r > 235 && gr > 235 && b > 235)) {
                    out.setRGB(px, py, argb); // keep black outline & white shine
                } else {
                    // Recolor red shading to vivid Soul-Heart blue preserving brightness
                    int nr = Math.min(255, gr + 35);
                    int ng = Math.min(255, (int) (r * 0.65) + 45);
                    int nb = Math.min(255, r + 40);
                    out.setRGB(px, py, (a << 24) | (nr << 16) | (ng << 8) | nb);
                }
            }
        }
        return out;
    }

    private void resetRoom() {
        double startX = (roomLeft + roomRight) / 2.0 - Player.DEFAULT_WIDTH / 2.0 - 120.0;
        double startY = (roomTop + roomBottom) / 2.0 - Player.DEFAULT_HEIGHT / 2.0;

        this.player = new Player(startX, startY);
        this.projectiles.clear();
        this.heldFireDirections.clear();
        this.pickups.clear();

        this.pickups.add(new RedHeartPickup(roomLeft + 60, roomTop + 60));
        this.pickups.add(new SoulHeartPickup(roomLeft + 120, roomTop + 60));
        this.pickups.add(new KeyPickup(roomLeft + 180, roomTop + 60));
        this.pickups.add(new TaemyaMahshyaPickup(roomLeft + 240, roomTop + 60));
        this.pickups.add(new GershnatPickup(roomLeft + 300, roomTop + 60));

        this.monsters.clear();
        this.monsters.add(new Eye(roomRight - 140, roomTop + 80, player));
        this.monsters.add(new Spider(roomRight - 220, roomTop + 140, player));
        this.monsters.add(new TamerDosny(roomRight - 140, roomBottom - 110, player));
        this.monsters.add(new Hanafy(roomRight - 180, (roomTop + roomBottom) / 2.0 - Hanafy.DEFAULT_HEIGHT / 2.0, player));

        double turretX = roomRight - 140.0;
        double turretY = (roomTop + roomBottom) / 2.0 - 24.0;
        this.turret = new TestTurret(turretX, turretY);
        this.turretRespawnTimer = 0.0;
        this.lastFrameNanos = System.nanoTime();
    }

    private void tick() {
        long now = System.nanoTime();
        double deltaTime = Math.min((now - lastFrameNanos) / 1_000_000_000.0, 0.05);
        lastFrameNanos = now;

        // 1. Update player & keep inside room walls
        player.update(deltaTime);
        clampEntityToRoom(player);

        // 2. Player shooting
        Projectile shot = player.tryFire();
        if (shot != null) {
            projectiles.add(shot);
        }

        // 3. Update test turret (or respawn timer)
        if (turret.isAlive()) {
            turret.update(deltaTime);
            Projectile enemyShot = turret.tryShootAt(player);
            if (enemyShot != null) {
                projectiles.add(enemyShot);
            }
        } else {
            turretRespawnTimer -= deltaTime;
            if (turretRespawnTimer <= 0.0) {
                double turretX = roomRight - 140.0;
                double turretY = (roomTop + roomBottom) / 2.0 - 24.0;
                turret = new TestTurret(turretX, turretY);
            }
        }

        // 3b. Update monsters (Flies, etc.) & contact damage
        for (Montster m : monsters) {
            m.update(deltaTime);
            clampEntityToRoom(m);
            projectiles.addAll(m.takeSpawnedProjectiles());
            if (m.intersects(player)) {
                m.onCollision(player);
            }
        }

        // 4. Update projectiles & resolve collisions
        for (Projectile p : projectiles) {
            p.update(deltaTime);

            if (isOutsideRoom(p)) {
                p.kill();
                continue;
            }

            if (!p.isFromPlayer() && p.intersects(player)) {
                p.onCollision(player);
            } else if (p.isFromPlayer()) {
                for (Montster m : monsters) {
                    if (m.isAlive() && p.intersects(m)) {
                        p.onCollision(m);
                        if (!p.isAlive()) {
                            break;
                        }
                    }
                }
                if (p.isAlive() && turret.isAlive() && p.intersects(turret)) {
                    turret.takeDamage(p.getDamage());
                    if (!turret.isAlive()) {
                        turretRespawnTimer = 3.0;
                    }
                    if (!p.isPiercing()) {
                        p.kill();
                    }
                }
            }
        }

        // 5. Safely remove dead projectiles & monsters after the loop
        projectiles.removeIf(p -> !p.isAlive());
        monsters.removeIf(m -> !m.isAlive());

        for (Pickup pickup : pickups) {
            if (pickup.intersects(player)) {
                pickup.onCollision(player);
            }
        }
        pickups.removeIf(pickup -> !pickup.isAlive());

        repaint();
    }

    private void clampEntityToRoom(Entity entity) {
        double x = entity.getxCords();
        double y = entity.getyCords();
        double maxX = roomRight - entity.getWidth();
        double maxY = roomBottom - entity.getHeight();

        if (x < roomLeft) {
            entity.setxCords(roomLeft);
        } else if (x > maxX) {
            entity.setxCords(maxX);
        }

        if (y < roomTop) {
            entity.setyCords(roomTop);
        } else if (y > maxY) {
            entity.setyCords(maxY);
        }
    }

    private boolean isOutsideRoom(Entity entity) {
        return entity.getxCords() < roomLeft
                || entity.getxCords() + entity.getWidth() > roomRight
                || entity.getyCords() < roomTop
                || entity.getyCords() + entity.getHeight() > roomBottom;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawRoom(g2);
        drawEntities(g2);
        drawBossHealthBar(g2);
        drawHud(g2);
        drawControlsFooter(g2);

        if (!player.isAlive()) {
            drawGameOverOverlay(g2);
        }
    }

    private void drawRoom(Graphics2D g2) {
        // Outer basement wall
        g2.setColor(new Color(58, 44, 34));
        g2.fillRect(0, HUD_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT - HUD_HEIGHT);

        // Inner beveled wall trim
        g2.setColor(new Color(82, 62, 48));
        g2.fillRect(WALL_THICKNESS - 10, HUD_HEIGHT + WALL_THICKNESS - 10,
                PANEL_WIDTH - (WALL_THICKNESS - 10) * 2,
                PANEL_HEIGHT - HUD_HEIGHT - (WALL_THICKNESS - 10) * 2);

        // Basement floor
        int floorW = roomRight - roomLeft;
        int floorH = roomBottom - roomTop;
        g2.setColor(new Color(128, 99, 75));
        g2.fillRect(roomLeft, roomTop, floorW, floorH);

        // Subtle tiled pattern
        g2.setColor(new Color(112, 86, 65));
        int tileSize = 48;
        for (int tx = roomLeft; tx < roomRight; tx += tileSize) {
            for (int ty = roomTop; ty < roomBottom; ty += tileSize) {
                if (((tx - roomLeft) / tileSize + (ty - roomTop) / tileSize) % 2 == 0) {
                    int w = Math.min(tileSize, roomRight - tx);
                    int h = Math.min(tileSize, roomBottom - ty);
                    g2.fillRect(tx, ty, w, h);
                }
            }
        }

        // Crisp room border
        g2.setColor(new Color(38, 28, 22));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRect(roomLeft, roomTop, floorW, floorH);
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawEntities(Graphics2D g2) {
        if (turret.isAlive()) {
            turret.render(g2);
        } else {
            g2.setColor(new Color(255, 240, 210, 180));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            String msg = String.format("Respawning in %.1fs...", Math.max(0.0, turretRespawnTimer));
            g2.drawString(msg, (int) turret.getxCords() - 32, (int) turret.getCentery());
        }
        for (Pickup pickup : pickups) {
            pickup.render(g2);
        }

        for (Montster m : monsters) {
            if (!(m instanceof Hanafy && ((Hanafy) m).isAirBorne())) {
                m.render(g2);
            }
        }

        player.render(g2);

        for (Montster m : monsters) {
            if (m instanceof Hanafy && ((Hanafy) m).isAirBorne()) {
                m.render(g2);
            }
        }

        for (Projectile p : projectiles) {
            p.render(g2);
        }
    }

    private void drawBossHealthBar(Graphics2D g2) {
        Hanafy boss = null;
        for (Montster m : monsters) {
            if (m.isAlive() && m instanceof Hanafy) {
                boss = (Hanafy) m;
                break;
            }
        }
        if (boss == null) {
            return;
        }

        int barW = 360;
        int barH = 22;
        int barX = (PANEL_WIDTH - barW) / 2 + 16;
        int barY = roomBottom - 36;

        // Boss portrait badge on left edge
        int badgeSize = 46;
        int badgeX = barX - badgeSize + 10;
        int badgeY = barY + (barH - badgeSize) / 2;
        g2.setColor(new Color(28, 22, 24, 235));
        g2.fillRoundRect(badgeX, badgeY, badgeSize, badgeSize, 10, 10);
        g2.setColor(new Color(215, 165, 70));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(badgeX, badgeY, badgeSize, badgeSize, 10, 10);
        g2.setStroke(new BasicStroke(1f));

        BufferedImage portrait = Hanafy.getBossPortrait();
        if (portrait != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(portrait, badgeX + 2, badgeY + 2, badgeSize - 4, badgeSize - 4, null);
        }

        // Boss title & numeric HP
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String title = "HANAFY";
        String hpText = (int) Math.ceil(boss.getHp()) + " / " + (int) boss.getMaxHp();
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(title, barX + 16, barY - 5);
        g2.setColor(new Color(255, 220, 130));
        g2.drawString(title, barX + 15, barY - 6);

        FontMetrics fm = g2.getFontMetrics();
        int hpX = barX + barW - fm.stringWidth(hpText) - 4;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(hpText, hpX + 1, barY - 5);
        g2.setColor(new Color(245, 240, 235));
        g2.drawString(hpText, hpX, barY - 6);

        // Bar background
        g2.setColor(new Color(26, 18, 20, 235));
        g2.fillRoundRect(barX, barY, barW, barH, 8, 8);

        // Crimson HP fill with top highlight strip
        double ratio = Math.max(0.0, Math.min(1.0, boss.getHp() / boss.getMaxHp()));
        int fillW = (int) Math.round((barW - 4) * ratio);
        if (fillW > 0) {
            g2.setColor(new Color(205, 42, 42));
            g2.fillRoundRect(barX + 2, barY + 2, fillW, barH - 4, 6, 6);
            g2.setColor(new Color(255, 115, 105, 135));
            g2.fillRect(barX + 4, barY + 4, Math.max(0, fillW - 4), 4);
        }

        // Crisp dark + gold border
        g2.setColor(new Color(215, 165, 70));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(barX, barY, barW, barH, 8, 8);
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawHud(Graphics2D g2) {
        // HUD background bar
        g2.setColor(new Color(20, 18, 22));
        g2.fillRect(0, 0, PANEL_WIDTH, HUD_HEIGHT);
        g2.setColor(new Color(70, 60, 55));
        g2.drawLine(0, HUD_HEIGHT - 1, PANEL_WIDTH, HUD_HEIGHT - 1);

        // Title
        g2.setColor(new Color(245, 200, 90));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("THE BINDING OF ISAAC", 16, 24);
        g2.setColor(new Color(190, 180, 170));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("Hero: " + player.getCharacterName(), 16, 42);

        // Hearts (Red containers + Soul Hearts)
        int heartX = 220;
        int heartY = 15;
        int heartSize = 24;
        int gap = 26;

        double maxRed = player.getMaxRedHearts();
        double red = player.getRedHearts();
        double soul = player.getSoulHearts();

        int redSlots = (int) Math.ceil(maxRed);
        for (int i = 0; i < redSlots; i++) {
            double fill = Math.max(0.0, Math.min(1.0, red - i));
            drawHeartIcon(g2, heartX, heartY, heartSize, fill, new Color(220, 45, 45), true);
            heartX += gap;
        }

        int soulSlots = (int) Math.ceil(soul);
        for (int i = 0; i < soulSlots; i++) {
            double fill = Math.max(0.0, Math.min(1.0, soul - i));
            drawHeartIcon(g2, heartX, heartY, heartSize, fill, new Color(85, 165, 245), false);
            heartX += gap;
        }

        // Consumables readout
        g2.setColor(new Color(230, 225, 215));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("KEYS: " + player.getKeys()
                + "   TAEMYA MAHSHYA: " + player.getTaemyaMahshya()
                + "   GERSHNAT: " + player.getGershnat(), 470, 33);

        // Floor badge
        g2.setColor(new Color(55, 85, 145));
        g2.fillRoundRect(PANEL_WIDTH - 122, 13, 106, 28, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("BASEMENT I", PANEL_WIDTH - 106, 32);
    }

    private void drawHeartIcon(Graphics2D g2, int x, int y, int size, double fill, Color color, boolean drawOutline) {
        if (hudRedHeart != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            if (drawOutline && hudEmptyHeart != null) {
                g2.drawImage(hudEmptyHeart, x, y, size, size, null);
            }
            BufferedImage activeSprite = drawOutline ? hudRedHeart : hudSoulHeart;
            if (activeSprite != null) {
                if (fill >= 0.99) {
                    g2.drawImage(activeSprite, x, y, size, size, null);
                } else if (fill >= 0.49) {
                    int halfSrcW = activeSprite.getWidth() / 2;
                    int halfDstW = size / 2;
                    g2.drawImage(activeSprite, x, y, x + halfDstW, y + size,
                            0, 0, halfSrcW, activeSprite.getHeight(), null);
                }
            }
            return;
        }

        if (drawOutline) {
            g2.setColor(new Color(65, 50, 50));
            g2.fillOval(x, y, size, size);
        }

        if (fill >= 0.99) {
            g2.setColor(color);
            g2.fillOval(x + 1, y + 1, size - 2, size - 2);
        } else if (fill >= 0.49) {
            g2.setColor(color);
            g2.fillArc(x + 1, y + 1, size - 2, size - 2, 90, 180);
        }

        if (drawOutline) {
            g2.setColor(new Color(220, 210, 210));
            g2.drawOval(x, y, size, size);
        } else {
            g2.setColor(new Color(180, 220, 255));
            g2.drawOval(x, y, size, size);
        }
    }

    private void drawControlsFooter(Graphics2D g2) {
        g2.setColor(new Color(235, 220, 200, 210));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String controls = "WASD: Move | Arrows: Shoot | F:+Eye G:+Spider T:+Tamer B:+Hanafy | J:+Soul H:Heal U/K:±Heart | R:Reset";
        FontMetrics fm = g2.getFontMetrics();
        int textX = (PANEL_WIDTH - fm.stringWidth(controls)) / 2;
        g2.drawString(controls, textX, PANEL_HEIGHT - 18);
    }

    private void drawGameOverOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRect(0, HUD_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT - HUD_HEIGHT);

        g2.setColor(new Color(255, 85, 85));
        g2.setFont(new Font("SansSerif", Font.BOLD, 38));
        String title = "YOU DIED";
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(title, (PANEL_WIDTH - fmTitle.stringWidth(title)) / 2, PANEL_HEIGHT / 2);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        String subtitle = "Press R to Restart";
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(subtitle, (PANEL_WIDTH - fmSub.stringWidth(subtitle)) / 2, PANEL_HEIGHT / 2 + 34);
    }

    private void syncFiringDirection() {
        if (heldFireDirections.isEmpty()) {
            player.setFiringDirection(Direction.NONE);
        } else {
            player.setFiringDirection(heldFireDirections.get(heldFireDirections.size() - 1));
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            // 8-directional WASD movement
            case KeyEvent.VK_W -> player.setMovingUP(true);
            case KeyEvent.VK_S -> player.setMovingDOWN(true);
            case KeyEvent.VK_A -> player.setMovingLEFT(true);
            case KeyEvent.VK_D -> player.setMovingRIGHT(true);

            // 4-directional Arrow key shooting
            case KeyEvent.VK_UP -> addFireDirection(Direction.UP);
            case KeyEvent.VK_DOWN -> addFireDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT -> addFireDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT -> addFireDirection(Direction.RIGHT);

            // Test / Debug keys for Heart Container Economy
            case KeyEvent.VK_J -> player.addSoulHearts(1.0);
            case KeyEvent.VK_H -> player.healRedHearts(1.0);
            case KeyEvent.VK_U -> player.addRedHeartContainer(1.0, true);
            case KeyEvent.VK_K -> player.removeRedHeartContainer(1.0);
            case KeyEvent.VK_F -> monsters.add(new Eye(roomRight - 100, roomTop + 100, player));
            case KeyEvent.VK_G -> monsters.add(new Spider(roomRight - 140, roomBottom - 140, player));
            case KeyEvent.VK_T -> monsters.add(new TamerDosny(roomRight - 140, roomBottom - 120, player));
            case KeyEvent.VK_B -> monsters.add(new Hanafy(roomRight - 180, (roomTop + roomBottom) / 2.0 - Hanafy.DEFAULT_HEIGHT / 2.0, player));
            case KeyEvent.VK_R -> resetRoom();
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> player.setMovingUP(false);
            case KeyEvent.VK_S -> player.setMovingDOWN(false);
            case KeyEvent.VK_A -> player.setMovingLEFT(false);
            case KeyEvent.VK_D -> player.setMovingRIGHT(false);

            case KeyEvent.VK_UP -> removeFireDirection(Direction.UP);
            case KeyEvent.VK_DOWN -> removeFireDirection(Direction.DOWN);
            case KeyEvent.VK_LEFT -> removeFireDirection(Direction.LEFT);
            case KeyEvent.VK_RIGHT -> removeFireDirection(Direction.RIGHT);
            default -> {
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Unused
    }

    private void addFireDirection(Direction dir) {
        if (!heldFireDirections.contains(dir)) {
            heldFireDirections.add(dir);
            syncFiringDirection();
        }
    }

    private void removeFireDirection(Direction dir) {
        heldFireDirections.remove(dir);
        syncFiringDirection();
    }

    /**
     * Simple test enemy entity that periodically fires red damaging projectiles toward the player
     * and can be destroyed by the player's shots (respawning after 3 seconds).
     */
    private static class TestTurret extends Entity {
        private static final double SIZE = 48.0;
        private static final double MAX_HP = 35.0;
        private static final double FIRE_INTERVAL = 1.6;
        private static final double SHOT_SPEED = 240.0;
        private static final double SHOT_DAMAGE = 0.5;
        private static final double SHOT_RANGE = 720.0;

        private double hp;
        private double fireTimer;
        private double hitFlashTimer;

        TestTurret(double x, double y) {
            super(x, y, SIZE, SIZE, true);
            this.hp = MAX_HP;
            this.fireTimer = 1.2;
            this.hitFlashTimer = 0.0;
        }

        @Override
        public void update(double deltatime) {
            if (!isAlive() || deltatime <= 0) {
                return;
            }
            if (fireTimer > 0.0) {
                fireTimer -= deltatime;
            }
            if (hitFlashTimer > 0.0) {
                hitFlashTimer = Math.max(0.0, hitFlashTimer - deltatime);
            }
        }

        Projectile tryShootAt(Player target) {
            if (!isAlive() || target == null || !target.isAlive() || fireTimer > 0.0) {
                return null;
            }

            double dx = target.getCenterx() - getCenterx();
            double dy = target.getCentery() - getCentery();
            double dist = Math.hypot(dx, dy);
            if (dist == 0.0) {
                return null;
            }

            double vx = (dx / dist) * SHOT_SPEED;
            double vy = (dy / dist) * SHOT_SPEED;
            fireTimer = FIRE_INTERVAL;
            return new Projectile(getCenterx(), getCentery(), vx, vy, SHOT_DAMAGE, SHOT_RANGE, false);
        }

        void takeDamage(double amount) {
            if (!isAlive() || amount <= 0) {
                return;
            }
            hp = Math.max(0.0, hp - amount);
            hitFlashTimer = 0.1;
            if (hp <= 0.0) {
                kill();
            }
        }

        @Override
        public void render(Graphics2D g) {
            if (!isAlive()) {
                return;
            }

            int x = (int) Math.round(getxCords());
            int y = (int) Math.round(getyCords());
            int w = (int) Math.round(getWidth());
            int h = (int) Math.round(getHeight());

            // Shadow
            g.setColor(new Color(0, 0, 0, 85));
            g.fillOval(x + 2, y + h - 8, w - 4, 12);

            // Body (flashes white briefly on hit)
            g.setColor(hitFlashTimer > 0.0 ? Color.WHITE : new Color(150, 48, 48));
            g.fillOval(x, y, w, h);
            g.setColor(new Color(55, 20, 20));
            g.drawOval(x, y, w, h);

            // Angry glowing eyes
            g.setColor(new Color(255, 220, 90));
            g.fillOval(x + 12, y + 16, 8, 8);
            g.fillOval(x + w - 20, y + 16, 8, 8);

            // HP bar above turret
            int barW = w;
            int barH = 6;
            int barY = y - 12;
            g.setColor(new Color(30, 30, 30));
            g.fillRect(x, barY, barW, barH);
            g.setColor(new Color(230, 65, 65));
            g.fillRect(x, barY, (int) Math.round(barW * (hp / MAX_HP)), barH);
            g.setColor(Color.BLACK);
            g.drawRect(x, barY, barW, barH);
        }
    }
}
