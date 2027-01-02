import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TamerDosny extends Montster{
    public static final double DEFAULT_WIDTH= 36.0;
    public static final double DEFAULT_HEIGHT= 44.0;
    public static final double DEFAULT_HP = 12.0;
    public static final double DEFAULT_SPEED = 110.0 ;
    public static final double DEFAULT_CONTACT_DAMAGE = 0.5;
    public static final double FLEE_DISTANCE =170.0;
    public static final double CHASE_DISTANCE = 320.0;
    public static final double FIRE_COOLDOWN = 1.6;
    public static final double FIRE_SPEED = 260.0;
    public static final double FIRE_DAMAGE = 0.5;
    public static final double FIRE_RANGE = 450.0;
    public static final double SPRITE_SCALE = 1.5;

    private static final int SHEET_ROWS = 4; // 0=DOWN, 1=RIGHT, 2=LEFT, 3=UP
    private static final int SHEET_COLS = 6; // 0/1=Idle, 2/3=Run, 4=Charge, 5=Fire

    private static BufferedImage[][] frames;
    private static BufferedImage[][] flashFrames;
    private static boolean spritesLoaded = false;

    private double fireTime;
    private boolean facingLeft;
    private Direction lookDirection = Direction.DOWN;
    private double animTime = 0.0;
    private double shootAnimTimer = 0.0;

    public TamerDosny(double xCords, double yCords, Player target) {
        super(xCords, yCords, DEFAULT_WIDTH,DEFAULT_HEIGHT,DEFAULT_HP, target,DEFAULT_SPEED,DEFAULT_CONTACT_DAMAGE);
        this.fireTime=FIRE_COOLDOWN;
        this.facingLeft=true;
        loadSpritesIfNeeded();
    }

    private static void loadSpritesIfNeeded() {
        if (spritesLoaded) {
            return;
        }
        spritesLoaded = true;
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/Goblin_Sheet.png"));
            int frameW = sheet.getWidth() / SHEET_COLS;
            int frameH = sheet.getHeight() / SHEET_ROWS;
            frames = new BufferedImage[SHEET_ROWS][SHEET_COLS];
            flashFrames = new BufferedImage[SHEET_ROWS][SHEET_COLS];
            for (int r = 0; r < SHEET_ROWS; r++) {
                for (int c = 0; c < SHEET_COLS; c++) {
                    BufferedImage frame = sheet.getSubimage(c * frameW, r * frameH, frameW, frameH);
                    frames[r][c] = frame;
                    flashFrames[r][c] = createWhiteFlashFrame(frame);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load assets/Goblin_Sheet.png, using fallback drawing.");
            frames = null;
            flashFrames = null;
        }
    }

    private static BufferedImage createWhiteFlashFrame(BufferedImage src) {
        BufferedImage white = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int py = 0; py < src.getHeight(); py++) {
            for (int px = 0; px < src.getWidth(); px++) {
                int argb = src.getRGB(px, py);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha > 0) {
                    white.setRGB(px, py, (alpha << 24) | 0xFFFFFF);
                }
            }
        }
        return white;
    }

    @Override
    protected void updateAI(double deltatime) {
        animTime += deltatime;
        shootAnimTimer = Math.max(0.0, shootAnimTimer - deltatime);

        Player target = getTarget();
        if (target == null || !target.isAlive()) {
            setxVelocity(0);
            setyVelocity(0);
            return;
        }
        double dx = target.getCenterx() - getCenterx();
        double dy = target.getCentery() - getCentery();
        double distance = Math.hypot(dx, dy);
        facingLeft = dx<0;
        if ( distance == 0){
            setxVelocity(0);
            setyVelocity(0);
            return;
        }
        if (distance < FLEE_DISTANCE) {
            setxVelocity(-(dx / distance)*getSpeed());
            setyVelocity(-(dy / distance)*getSpeed());
        }
        else if (distance > CHASE_DISTANCE) {
            setxVelocity(+(dx / distance)*getSpeed());
            setyVelocity(+(dy / distance)*getSpeed());
        }
        else {
            setxVelocity(0);
            setyVelocity(0);
        }
        fireTime-=deltatime;
        if (fireTime <= 0 && distance <= FIRE_RANGE && distance >= FLEE_DISTANCE) {
            double shotVx = (dx / distance)*FIRE_SPEED;
            double shotVy = (dy / distance)*FIRE_SPEED;
            addProjectile(new Projectile(getCenterx(),getCentery(),shotVx,shotVy,FIRE_DAMAGE,FIRE_RANGE,false));
            fireTime=FIRE_COOLDOWN;
            shootAnimTimer = 0.25;
        }

        double speedMag = Math.hypot(getxVelocity(), getyVelocity());
        if (shootAnimTimer > 0.0 || speedMag <= 1.0) {
            lookDirection = vectorToDirection(dx, dy);
        } else {
            lookDirection = vectorToDirection(getxVelocity(), getyVelocity());
        }
    }

    private Direction vectorToDirection(double vx, double vy) {
        if (Math.abs(vx) >= Math.abs(vy)) {
            return vx < 0 ? Direction.LEFT : Direction.RIGHT;
        }
        return vy < 0 ? Direction.UP : Direction.DOWN;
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

        // Floor shadow
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(x + 2, y + h - 6, Math.max(10, w - 4), 10);

        if (frames != null) {
            int row = switch (lookDirection) {
                case RIGHT -> 1;
                case LEFT -> 2;
                case UP -> 3;
                default -> 0;
            };
            boolean moving = Math.hypot(getxVelocity(), getyVelocity()) > 1.0;
            int col;
            if (shootAnimTimer > 0.0) {
                col = 5; // Fire!
            } else if (moving) {
                col = 2 + ((int) (animTime * 8.0)) % 2; // Run A/B
            } else if (fireTime < 0.35) {
                col = 4; // Charge
            } else {
                col = ((int) (animTime * 3.0)) % 2; // Idle 1/2
            }

            BufferedImage sprite = isFlashing() ? flashFrames[row][col] : frames[row][col];
            int drawW = (int) Math.round(sprite.getWidth() * SPRITE_SCALE);
            int drawH = (int) Math.round(sprite.getHeight() * SPRITE_SCALE);
            int drawX = x + (w - drawW) / 2;
            int feetOffset = (int) Math.round(42.0 * SPRITE_SCALE);
            int drawY = (y + h) - feetOffset;

            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            drawHealthBar(g);
            return;
        }

        // Fallback procedural drawing if Goblin_Sheet.png is missing
        g.setColor(isFlashing() ? Color.WHITE : new Color(240, 240, 245));
        g.fillRoundRect(x + 4, y + 16, w - 8, h - 18, 6, 6);
        g.setColor(isFlashing() ? Color.WHITE : new Color(215, 158, 118));
        g.fillOval(x + 4, y, w - 8, 22);
        g.setColor(Color.BLACK);
        g.drawOval(x + 4, y, w - 8, 22);
        drawHealthBar(g);
    }
}
