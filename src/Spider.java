import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class Spider extends Montster{
    public static final double DEFAULT_SIZE=26.0;
    public static final double DEFAULT_HP= 6.5;
    public static final double DEFAULT_SPEED=240.0;
    public static final double DEFAULT_CONTACT_DAMAGE=0.5;
    public static final double MIN_PAUSE =0.4;
    public static final double MAX_PAUSE =1.1;
    public static final double LUNGE_DURATION =0.35;
    public static final double SPRITE_SCALE = 1.25;

    private static final int SHEET_COLS = 4;
    private static final int SHEET_ROWS = 3;
    private static final int[] AIR_FRAMES = { 4, 5, 6, 7, 8, 9, 10 };

    private static BufferedImage[] frames;
    private static BufferedImage[] flashFrames;
    private static boolean spritesLoaded = false;

    private boolean isMoving;
    private double stateTime;
    private double lungeVx, lungeVy;
    private Random random;
    private double animTime = 0.0;
    private double landTimer = 0.0;

    public Spider(double xCords, double yCords, Player target) {
        super(xCords, yCords, DEFAULT_SIZE, DEFAULT_SIZE, DEFAULT_HP, target, DEFAULT_SPEED, DEFAULT_CONTACT_DAMAGE);
        this.random = new Random();
        this.isMoving = false;
        this.stateTime = MIN_PAUSE + this.random.nextDouble() * (MAX_PAUSE - MIN_PAUSE);
        this.lungeVx = 0.0;
        this.lungeVy = 0.0;
        loadSpritesIfNeeded();
    }

    private static void loadSpritesIfNeeded() {
        if (spritesLoaded) {
            return;
        }
        spritesLoaded = true;
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/Spider_Sheet.png"));
            int frameW = sheet.getWidth() / SHEET_COLS;
            int frameH = sheet.getHeight() / SHEET_ROWS;
            frames = new BufferedImage[SHEET_COLS * SHEET_ROWS];
            flashFrames = new BufferedImage[SHEET_COLS * SHEET_ROWS];
            for (int r = 0; r < SHEET_ROWS; r++) {
                for (int c = 0; c < SHEET_COLS; c++) {
                    int idx = r * SHEET_COLS + c;
                    BufferedImage frame = sheet.getSubimage(c * frameW, r * frameH, frameW, frameH);
                    frames[idx] = frame;
                    flashFrames[idx] = createWhiteFlashFrame(frame);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load assets/Spider_Sheet.png, using fallback drawing.");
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
        landTimer = Math.max(0.0, landTimer - deltatime);

        Player target=getTarget();
        if (target==null || !target.isAlive()) {
            setxVelocity(0);
            setyVelocity(0);
            return;
        }
        stateTime -= deltatime;
        if ( stateTime<=0){
            if (!isMoving){
                isMoving=true;
                stateTime=LUNGE_DURATION;
                double dx = target.getCenterx()-getCenterx();
                double dy = target.getCentery()-getCentery();
                double angle = Math.atan2(dy, dx);
                angle += (random.nextDouble() - 0.5) * 1.2;
                lungeVx = Math.cos(angle) * getSpeed();
                lungeVy = Math.sin(angle) * getSpeed();
            } else {
                isMoving=false;
                lungeVx=0;
                lungeVy=0;
                landTimer = 0.14;
                stateTime= MIN_PAUSE + random.nextDouble()*(MAX_PAUSE-MIN_PAUSE);
            }
        }
        if (isMoving) {
            setxVelocity(lungeVx);
            setyVelocity(lungeVy);
        } else {
            setxVelocity(0);
            setyVelocity(0);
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

        double progress = isMoving ? Math.max(0.0, Math.min(1.0, 1.0 - stateTime / LUNGE_DURATION)) : 0.0;
        int jumpLift = isMoving ? (int) Math.round(Math.sin(progress * Math.PI) * 18.0) : 0;

        // Ground shadow (shrinks slightly when jumping)
        int shadowShrink = jumpLift / 3;
        int shadowW = Math.max(10, w + 4 - shadowShrink * 2);
        int shadowH = Math.max(5, 9 - shadowShrink / 2);
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(x + (w - shadowW) / 2, y + h - shadowH / 2, shadowW, shadowH);

        if (frames != null) {
            int frameIdx;
            if (isMoving) {
                int airStep = Math.min(AIR_FRAMES.length - 1, (int) (progress * AIR_FRAMES.length));
                frameIdx = AIR_FRAMES[airStep];
            } else if (landTimer > 0.0) {
                frameIdx = 11; // Land Slam
            } else if (stateTime < 0.10) {
                frameIdx = 3;  // Max Crouch
            } else if (stateTime < 0.22) {
                frameIdx = 2;  // Crouch 2
            } else if (stateTime < 0.34) {
                frameIdx = 1;  // Crouch 1
            } else {
                frameIdx = ((int) (animTime * 4.0)) % 2; // Idle hype pulse
            }

            BufferedImage sprite = isFlashing() ? flashFrames[frameIdx] : frames[frameIdx];
            int drawW = (int) Math.round(sprite.getWidth() * SPRITE_SCALE);
            int drawH = (int) Math.round(sprite.getHeight() * SPRITE_SCALE);
            int drawX = x + (w - drawW) / 2;
            // Anchor sprite feet baseline (y=40 inside 48x48 cell) to hitbox bottom minus jumpLift
            int feetOffset = (int) Math.round(40.0 * SPRITE_SCALE);
            int drawY = (y + h) - feetOffset - jumpLift;

            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            drawHealthBar(g);
            return;
        }

        // Fallback procedural drawing if Spider_Sheet.png is missing
        g.setColor(isFlashing() ? Color.WHITE : new Color(255, 114, 20));
        g.fillOval(x, y - jumpLift, w, h);
        g.setColor(Color.BLACK);
        g.drawOval(x, y - jumpLift, w, h);
        g.setColor(Color.WHITE);
        g.fillOval(x + 6, y - jumpLift + 8, 5, 5);
        g.fillOval(x + w - 11, y - jumpLift + 8, 5, 5);
        drawHealthBar(g);
    }

}
