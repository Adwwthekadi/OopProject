import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

public class Player extends Entity implements HealthContainer {
public static final double DEFAULT_WIDTH = 36.0, DEFAULT_HEIGHT=48.0;
public static final double SPRITE_SCALE = 1.5;
public static final double DEFAULT_MAX_RED_HEARTS= 3.0, DEFAULT_MAX_HEARTS= 12.0,DEFAULT_INVINCIBILITY_TIMER=1.0;
public static final double DEFAULT_TA3MYA_DAMAGE= 3.5, DEFAULT_FIRE_RATE=2.75;
public static final double DEFAULT_SPEED= 220.0,DEFAULT_TA3MYA_SPEED=360.0,DEFAULT_TA3MYA_RANGE=360.0;
public static final double DEFAULT_CARRY_ON_SPEED=0.25;

 private String characterName;
 private double redHearts;
 private double maxRedHearts;
 private double soulHearts;
 private double invincibilityTimer;

 private int  keys;
 private int taemyaMahshya; //bombs
 private int gershnat; //coins

    private double ta3myaDamage;
    private double fireRate;
    private double speed;
    private double ta3myaSpeed;
    private double ta3myaRange;
    private double fireCooldownTimer;

    private boolean movingUP;
    private boolean movingDOWN;
    private boolean movingLEFT;
    private boolean movingRIGHT;
    private Direction firingDirection;
    private Direction facingDirection;

    private List<String> passiveItems;
    private String activeItemName;
    private int activeItemCharge;
    private int activeItemMaxCharge;

    private Map<Direction, BufferedImage> sprites;

    private static boolean isaacSheetAttempted = false;
    private static boolean isaacSheetLoaded = false;
    private static Map<Direction, BufferedImage> headIdle;
    private static Map<Direction, BufferedImage> headShoot;
    private static BufferedImage[] walkUpDown;
    private static BufferedImage[] walkRight;
    private static BufferedImage[] specialPoses;

    private double walkAnimTimer = 0.0;
    private double shootBlinkTimer = 0.0;
    private double hurtPoseTimer = 0.0;

    public Player(double xCords, double yCords) {
        this("3mo3ega", xCords, yCords);
    }

    public Player(String characterName, double xCords, double yCords) {
        super(xCords, yCords, DEFAULT_WIDTH, DEFAULT_HEIGHT, true);

        if (characterName == null || characterName.isBlank()) {
            throw new IllegalArgumentException("Character name cannot be blank");
        }
        this.characterName = characterName.trim();

        this.maxRedHearts = DEFAULT_MAX_RED_HEARTS;
        this.redHearts = DEFAULT_MAX_RED_HEARTS;
        this.soulHearts = 0.0;
        this.invincibilityTimer = 0.0;

        this.keys = 0;
        this.taemyaMahshya = 1;
        this.gershnat = 0;

        this.ta3myaDamage = DEFAULT_TA3MYA_DAMAGE;
        this.fireRate = DEFAULT_FIRE_RATE;
        this.speed = DEFAULT_SPEED;
        this.ta3myaSpeed = DEFAULT_TA3MYA_SPEED;
        this.ta3myaRange = DEFAULT_TA3MYA_RANGE;
        this.fireCooldownTimer = 0.0;

        this.movingUP = false;
        this.movingDOWN = false;
        this.movingLEFT = false;
        this.movingRIGHT = false;
        this.firingDirection = Direction.NONE;
        this.facingDirection = Direction.DOWN;

        this.passiveItems = new ArrayList<>();
        this.activeItemName = null;
        this.activeItemCharge = 0;
        this.activeItemMaxCharge = 0;

        this.sprites = new EnumMap<>(Direction.class);
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/player_sheet.png"));
            int frameW = sheet.getWidth() / 4;
            int frameH = sheet.getHeight();
            this.sprites.put(Direction.DOWN, sheet.getSubimage(0, 0, frameW, frameH));
            this.sprites.put(Direction.RIGHT, sheet.getSubimage(frameW, 0, frameW, frameH));
            this.sprites.put(Direction.LEFT, sheet.getSubimage(frameW * 2, 0, frameW, frameH));
            this.sprites.put(Direction.UP, sheet.getSubimage(frameW * 3, 0, frameW, frameH));
        } catch (IOException e) {
            System.out.println("Could not load assets/player_sheet.png, using fallback drawing.");
        }
        loadIsaacSheetIfNeeded();
    }

    private static void loadIsaacSheetIfNeeded() {
        if (isaacSheetAttempted) {
            return;
        }
        isaacSheetAttempted = true;
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/player_isaac_sheet.png"));
            if (sheet.getWidth() < 320 || sheet.getHeight() < 128) {
                return;
            }
            headIdle = new EnumMap<>(Direction.class);
            headShoot = new EnumMap<>(Direction.class);
            Direction[] dirs = { Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.LEFT };
            for (int d = 0; d < 4; d++) {
                headIdle.put(dirs[d], sheet.getSubimage((d * 2) * 32, 0, 32, 36));
                headShoot.put(dirs[d], sheet.getSubimage((d * 2 + 1) * 32, 0, 32, 36));
            }
            walkUpDown = new BufferedImage[10];
            walkRight = new BufferedImage[10];
            for (int i = 0; i < 10; i++) {
                walkUpDown[i] = sheet.getSubimage(i * 32, 36, 32, 20);
                walkRight[i] = sheet.getSubimage(i * 32, 56, 32, 20);
            }
            specialPoses = new BufferedImage[8];
            for (int i = 0; i < 8; i++) {
                specialPoses[i] = sheet.getSubimage(i * 32, 76, 32, 52);
            }
            isaacSheetLoaded = true;
        } catch (IOException e) {
            System.out.println("Could not load assets/player_isaac_sheet.png, using player_sheet.png fallback.");
        }
    }

    @Override
    public void update(double deltatime) {
        if (!isAlive() || deltatime <= 0) {
            return;
        }

        if (invincibilityTimer > 0.0) {
            invincibilityTimer = Math.max(0.0, invincibilityTimer - deltatime);
        }
updateMovementVector();
        applyVelocity(deltatime);
        if (Math.abs(getxVelocity()) > 1.0 || Math.abs(getyVelocity()) > 1.0) {
            walkAnimTimer += deltatime;
        } else {
            walkAnimTimer = 0.0;
        }
        shootBlinkTimer = Math.max(0.0, shootBlinkTimer - deltatime);
        hurtPoseTimer = Math.max(0.0, hurtPoseTimer - deltatime);
        if (fireCooldownTimer > 0.0) {
            fireCooldownTimer = Math.max(0.0, fireCooldownTimer - deltatime);
        }
    }   

    @Override
    public void render(Graphics2D g) {
        int x = (int) Math.round(getxCords());
        int y = (int) Math.round(getyCords());
        int w = (int) Math.round(getWidth());
        int h = (int) Math.round(getHeight());

        if (!isAlive()) {
            if (isaacSheetLoaded) {
                g.setColor(new Color(0, 0, 0, 80));
                g.fillOval(x + 2, y + h - 10, w - 4, 14);
                int poseDrawW = (int) Math.round(32 * SPRITE_SCALE);
                int poseDrawH = (int) Math.round(52 * SPRITE_SCALE);
                int poseX = x + (w - poseDrawW) / 2;
                int poseY = y + h - poseDrawH + (int) Math.round(4 * SPRITE_SCALE);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g.drawImage(specialPoses[7], poseX, poseY, poseDrawW, poseDrawH, null);
            }
            return;
        }

        if (isInvincible() && ((int) (invincibilityTimer * 16) % 2 == 0)) {
            return;
        }

        // Floor shadow
        g.setColor(new Color(0, 0, 0, 80));
        g.fillOval(x + 2, y + h - 10, w - 4, 14);

        Direction lookDir = firingDirection.isActive() ? firingDirection : facingDirection;
        if (isaacSheetLoaded) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            if (hurtPoseTimer > 0.0) {
                BufferedImage pose = specialPoses[hurtPoseTimer > 0.125 ? 5 : 6];
                int poseDrawW = (int) Math.round(32 * SPRITE_SCALE);
                int poseDrawH = (int) Math.round(52 * SPRITE_SCALE);
                int poseX = x + (w - poseDrawW) / 2;
                int poseY = y + h - poseDrawH + (int) Math.round(4 * SPRITE_SCALE);
                g.drawImage(pose, poseX, poseY, poseDrawW, poseDrawH, null);
                return;
            }

            double vx = getxVelocity();
            double vy = getyVelocity();
            boolean isMoving = Math.abs(vx) > 1.0 || Math.abs(vy) > 1.0;
            int frameIdx = isMoving ? ((int) (walkAnimTimer * 14.0)) % 10 : 0;

            BufferedImage body;
            boolean flipBody = false;
            if (Math.abs(vx) > 1.0) {
                body = walkRight[frameIdx];
                flipBody = (vx < 0);
            } else if (Math.abs(vy) > 1.0) {
                body = walkUpDown[frameIdx];
            } else if (facingDirection == Direction.LEFT) {
                body = walkRight[0];
                flipBody = true;
            } else if (facingDirection == Direction.RIGHT) {
                body = walkRight[0];
            } else {
                body = walkUpDown[0];
            }

            Map<Direction, BufferedImage> headMap = (shootBlinkTimer > 0.0) ? headShoot : headIdle;
            BufferedImage head = headMap.getOrDefault(lookDir, headMap.get(Direction.DOWN));

            int fullDrawW = (int) Math.round(32 * SPRITE_SCALE);
            int fullDrawH = (int) Math.round(48 * SPRITE_SCALE);
            int drawX = x + (w - fullDrawW) / 2;
            int drawY = y + h - fullDrawH;
            int bodyDrawH = (int) Math.round(20 * SPRITE_SCALE);
            int bodyY = drawY + (int) Math.round(29 * SPRITE_SCALE);
            int headDrawH = (int) Math.round(36 * SPRITE_SCALE);

            if (flipBody) {
                g.drawImage(body, drawX + fullDrawW, bodyY, -fullDrawW, bodyDrawH, null);
            } else {
                g.drawImage(body, drawX, bodyY, fullDrawW, bodyDrawH, null);
            }
            g.drawImage(head, drawX, drawY, fullDrawW, headDrawH, null);
            return;
        }

        BufferedImage currentSprite = sprites.getOrDefault(lookDir, sprites.get(Direction.DOWN));
        if (currentSprite != null) {
            int drawW = (int) Math.round(currentSprite.getWidth() * SPRITE_SCALE);
            int drawH = (int) Math.round(currentSprite.getHeight() * SPRITE_SCALE);
            int drawX = x + (w - drawW) / 2;
            int drawY = y + h - drawH;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(currentSprite, drawX, drawY, drawW, drawH, null);
            return;
        }

        int headDiameter = w;
        int bodyWidth = (int) (w * 0.56);
        int bodyHeight = Math.max(8, h - headDiameter + 6);
        int bodyX = x + (w - bodyWidth) / 2;
        int bodyY = y + headDiameter - 6;

        Color skinColor = new Color(242, 211, 185);
        Color outlineColor = new Color(60, 42, 33);

        // Body
        g.setColor(skinColor);
        g.fillRoundRect(bodyX, bodyY, bodyWidth, bodyHeight, 8, 8);
        g.setColor(outlineColor);
        g.drawRoundRect(bodyX, bodyY, bodyWidth, bodyHeight, 8, 8);

        // Head
        g.setColor(skinColor);
        g.fillOval(x, y, headDiameter, headDiameter);
        g.setColor(outlineColor);
        g.drawOval(x, y, headDiameter, headDiameter);

        // Eyes shifted slightly toward firing or facing direction
        int eyeOffsetX = lookDir.getDx() * 3;
        int eyeOffsetY = lookDir.getDy() * 2;
        int eyeSize = 6;
        int eyeY = y + (headDiameter / 2) - 2 + eyeOffsetY;
        int leftEyeX = x + (headDiameter / 3) - (eyeSize / 2) + eyeOffsetX;
        int rightEyeX = x + (2 * headDiameter / 3) - (eyeSize / 2) + eyeOffsetX;

        g.setColor(Color.BLACK);
        g.fillOval(leftEyeX, eyeY, eyeSize, eyeSize);
        g.fillOval(rightEyeX, eyeY, eyeSize, eyeSize);
    }

    @Override
    public double getRedHearts() {
        return redHearts;
    }

    @Override
    public double getMaxRedHearts() {
        return maxRedHearts;
    }

    @Override
    public double getSoulHearts() {
        return soulHearts;
    }

    @Override
    public double getTotalHearts() {
        return redHearts + soulHearts;
    }
    public boolean isInvincible() {
        return invincibilityTimer > 0.0;
    }

    @Override
    public boolean takeDamage(double damageAmount) {
        if ( damageAmount <= 0 || !isAlive()|| isInvincible() ) {
        return false;
        }
      double remainingDamage= damageAmount;
        if (soulHearts >0) {
            double absorbedDamage=Math.min(soulHearts, remainingDamage);
            soulHearts-=absorbedDamage;
            remainingDamage-=absorbedDamage;

        }
        if (remainingDamage > 0) {
            redHearts=Math.max(0.0,redHearts-remainingDamage);
        }
        if (getTotalHearts() <=0) {
            kill();
        }
        invincibilityTimer=DEFAULT_INVINCIBILITY_TIMER;
        hurtPoseTimer = 0.25;

        return true;
    }

    @Override
    public void healRedHearts(double healAmount) {
    if (healAmount <= 0||!isAlive()) {
        return;
    }
else  {
    redHearts=Math.min(maxRedHearts, redHearts+healAmount);
}
    }

    @Override
    public void addRedHeartContainer(double addAmount, boolean fillNewContainers) {
        if (addAmount <= 0 || !isAlive()) {
            return;
        }

        double actualAdded = Math.min(addAmount, DEFAULT_MAX_HEARTS - maxRedHearts);
        if (actualAdded <= 0) {
            return;
        }

        maxRedHearts += actualAdded;

        if (fillNewContainers) {
            healRedHearts(actualAdded);
        }

        soulHearts = Math.min(soulHearts, DEFAULT_MAX_HEARTS - maxRedHearts);
    }

    @Override
    public void removeRedHeartContainer(double removeAmount) {
        if (removeAmount <= 0 || !isAlive()) {
            return;
        }
        maxRedHearts = Math.max(0, maxRedHearts - removeAmount);
        redHearts = Math.min(redHearts, maxRedHearts);
        if (getTotalHearts() <= 0) {
            kill();
        }
    }

    @Override
    public void addSoulHearts(double soulHeartAmount) {
        if (soulHeartAmount <= 0 || !isAlive()) {
            return;
        }
        soulHearts = Math.min(DEFAULT_MAX_HEARTS - maxRedHearts, soulHearts + soulHeartAmount);
    }


    public void setMovingUP(boolean movingUP) {
this.movingUP = movingUP;
    }

    public void setMovingDOWN(boolean movingDOWN) {
this.movingDOWN = movingDOWN;
    }

    public void setMovingLEFT(boolean movingLEFT) {
this.movingLEFT = movingLEFT;
    }

    public void setMovingRIGHT(boolean movingRIGHT) {
this.movingRIGHT = movingRIGHT;
    }

    public void setFiringDirection(Direction firingDirection) {
this.firingDirection = firingDirection;
if (firingDirection == null) {
this.firingDirection = Direction.NONE;
}
    }

    public String getCharacterName() {
return characterName;
    }

    public Direction getFiringDirection() {
return firingDirection;
    }

    public Direction getFacingDirection() {
return facingDirection;
    }

    public int getKeys() {
return keys;
    }

    public int getTaemyaMahshya() {
        return taemyaMahshya;
    }

    public int getGershnat() {
return gershnat;
    }
    private void updateMovementVector() {
        double dirX = 0.0;
        double dirY = 0.0;
        if (movingUP) {
            dirY -= 1;
        }
        if (movingDOWN) {
            dirY += 1;
        }
        if (movingLEFT) {
            dirX -= 1;
        }
        if (movingRIGHT) {
            dirX += 1;
        }
        if (dirX != 0 && dirY != 0) {
            double invSqrt2 = 1.0 / Math.sqrt(2.0);
            dirX *= invSqrt2;
            dirY *= invSqrt2;
        }
        setxVelocity(dirX * speed);
        setyVelocity(dirY * speed);
        if (dirX < 0) {
            facingDirection = Direction.LEFT;
        } else if (dirX > 0) {
            facingDirection = Direction.RIGHT;
        } else if (dirY < 0) {
            facingDirection = Direction.UP;
        } else if (dirY > 0) {
            facingDirection = Direction.DOWN;
        }
    }
    public void addKeys(int amount) {
        if (amount <= 0) {
            return;
        }
        keys += amount;
    }

    public void addTaemyaMahshya(int amount) {
        if (amount <= 0) {
            return;
        }
        taemyaMahshya += amount;
    }

    public void addGershnat(int amount) {
        if (amount <= 0) {
            return;
        }
        gershnat += amount;
    }
    public boolean canFire() {
        return isAlive() && firingDirection.isActive() && fireCooldownTimer <= 0.0;
    }

    public Projectile tryFire() {
        if (!canFire()) {
            return null;
        }
        double vx = firingDirection.getDx() * ta3myaSpeed + getxVelocity() * DEFAULT_CARRY_ON_SPEED;
        double vy = firingDirection.getDy() * ta3myaSpeed + getyVelocity() * DEFAULT_CARRY_ON_SPEED;
        fireCooldownTimer = 1.0 / fireRate;
        shootBlinkTimer = 0.14;
        return new Projectile(getCenterx(), getCentery(), vx, vy, ta3myaDamage, ta3myaRange, true);
    }
}