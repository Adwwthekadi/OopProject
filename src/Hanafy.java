import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class Hanafy extends Montster{
    private enum State{
        IDLE,
        HOP,
        CHARGE_SPIT,
        SPIT,
        LEAP_CHARGE,
        LEAP_AIR,
        LAND_SLAM
    }

    public static final double DEFAULT_WIDTH = 84.0;
    public static final double DEFAULT_HEIGHT = 72.0;
    public static final double DEFAULT_SPEED = 170.0;
    public static final double DEFAULT_HP = 250.0;
    public static final double DEFAULT_CONTACT_DAMAGE = 1.0;
    public static final double SHOT_DAMAGE  = 0.5, SHOT_SPEED = 260.0, SHOT_RANGE=420.0;
    public static final int DRAW_SIZE = 110;

    private static final int SHEET_COLS = 5;
    private static final int SHEET_ROWS = 2;

    private static BufferedImage[] frames;
    private static BufferedImage[] flashFrames;
    private static boolean spritesLoaded = false;

    private State state;
    private double stateTime;
    private double animTime = 0.0;
    private double hopVx, hopVy;
    private boolean facingLeft;
    private Random random = new Random();

    public Hanafy(double xCords, double yCords, Player target) {
        super(xCords, yCords, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_HP, target, DEFAULT_SPEED, DEFAULT_CONTACT_DAMAGE);
        this.state = State.IDLE;
        this.stateTime = 1.0;
        this.hopVx = 0;
        this.hopVy = 0;
        this.facingLeft = true;
        this.random = new Random();
        loadSpritesIfNeeded();
    }

    private static void loadSpritesIfNeeded() {
        if (spritesLoaded) {
            return;
        }
        spritesLoaded = true;
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/Monstro_Sheet.png"));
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
            System.out.println("Could not load assets/Monstro_Sheet.png, using fallback drawing.");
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

    public static BufferedImage getBossPortrait() {
        loadSpritesIfNeeded();
        return frames != null ? frames[9] : null;
    }

    public boolean isAirBorne() {
        if (state == State.LEAP_AIR && getHeightOffset()>30.0){
            return true;
        }
        return false;
    }

    @Override
    public void takeDamage(double damageAmount) {

        if ( isAirBorne()){
            return;
        }
        super.takeDamage(damageAmount);
    }

    @Override
    public void onCollision(Entity other) {

        if ( isAirBorne()){
            return;
        }
        super.onCollision(other);
    }

    @Override
    protected void updateAI(double deltatime) {
        animTime += deltatime;
        Player target = getTarget();
        if (target == null || !target.isAlive()){
            setxVelocity(0);
            setyVelocity(0);
            setHeightOffset(0);
            return;
        }
        facingLeft = target.getCenterx() < getCenterx();
        stateTime -= deltatime;

        switch (state) {
            case IDLE -> {
                setxVelocity(0);
                setyVelocity(0);
                setHeightOffset(0.0);
                if (stateTime <= 0) {
                    double roll = random.nextDouble();
                    if (roll < 0.40) {
                        double dx = target.getCenterx() - getCenterx();
                        double dy = target.getCentery() - getCentery();
                        double dist = Math.hypot(dx, dy);
                        if (dist > 0) {
                            hopVx = (dx / dist) * getSpeed();
                            hopVy = (dy / dist) * getSpeed();
                        } else {
                            hopVx = 0;
                            hopVy = 0;
                        }
                        state = State.HOP;
                        stateTime = 0.45;
                    } else if (roll < 0.75) {
                        state = State.CHARGE_SPIT;
                        stateTime = 0.45;
                    } else {
                        state = State.LEAP_CHARGE;
                        stateTime = 0.40;
                    }
                }
            }
            case HOP -> {
                setxVelocity(hopVx);
                setyVelocity(hopVy);
                double progress = 1.0 - Math.max(0.0, stateTime) / 0.45;
                setHeightOffset(Math.sin(progress * Math.PI) * 32.0);
                if (stateTime <= 0) {
                    setHeightOffset(0.0);
                    setxVelocity(0);
                    setyVelocity(0);
                    state = State.IDLE;
                    stateTime = 0.6 + random.nextDouble() * 0.5;
                }
            }
            case CHARGE_SPIT -> {
                setxVelocity(0);
                setyVelocity(0);
                setHeightOffset(0.0);
                if (stateTime <= 0) {
                    shotgunBurst(target);
                    state = State.SPIT;
                    stateTime = 0.35;
                }
            }
            case SPIT -> {
                setxVelocity(0);
                setyVelocity(0);
                if (stateTime <= 0) {
                    state = State.IDLE;
                    stateTime = 0.7 + random.nextDouble() * 0.5;
                }
            }
            case LEAP_CHARGE -> {
                setxVelocity(0);
                setyVelocity(0);
                setHeightOffset(0.0);
                if (stateTime <= 0) {
                    state = State.LEAP_AIR;
                    stateTime = 1.4;
                }
            }
            case LEAP_AIR -> {
                double progress = 1.0 - Math.max(0.0, stateTime) / 1.4;
                setHeightOffset(Math.sin(progress * Math.PI) * 380.0);
                if (progress < 0.75) {
                    double dx = target.getCenterx() - getCenterx();
                    double dy = target.getCentery() - getCentery();
                    double dist = Math.hypot(dx, dy);
                    if (dist > 0) {
                        setxVelocity((dx / dist) * getSpeed() * 1.15);
                        setyVelocity((dy / dist) * getSpeed() * 1.15);
                    } else {
                        setxVelocity(0);
                        setyVelocity(0);
                    }
                } else {
                    setxVelocity(0);
                    setyVelocity(0);
                }
                if (stateTime <= 0) {
                    setHeightOffset(0.0);
                    setxVelocity(0);
                    setyVelocity(0);
                    Slam();
                    state = State.LAND_SLAM;
                    stateTime = 0.40;
                }
            }
            case LAND_SLAM -> {
                setxVelocity(0);
                setyVelocity(0);
                setHeightOffset(0.0);
                if (stateTime <= 0) {
                    state = State.IDLE;
                    stateTime = 0.8 + random.nextDouble() * 0.5;
                }
            }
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
        int hOffset = (int) Math.round(getHeightOffset());

        // Dynamic boss floor shadow (shrinks as Hanafy leaps high into the air)
        double shadowScale = Math.max(0.45, 1.0 - hOffset / 600.0);
        int shadowW = (int) Math.round(w * 1.05 * shadowScale);
        int shadowH = (int) Math.round(24 * shadowScale);
        int shadowX = x + (w - shadowW) / 2;
        int shadowY = y + h - shadowH / 2;

        if (state == State.LEAP_AIR && stateTime < 0.45) {
            g.setColor(new Color(220, 45, 45, 150));
            g.setStroke(new BasicStroke(3f));
            g.drawOval(shadowX - 6, shadowY - 4, shadowW + 12, shadowH + 8);
            g.setStroke(new BasicStroke(1f));
        }

        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(shadowX, shadowY, shadowW, shadowH);

        if (frames != null) {
            int frameIdx;
            switch (state) {
                case IDLE -> frameIdx = ((int) (animTime * 3.0)) % 2;
                case HOP -> frameIdx = stateTime > 0.22 ? 4 : 6;
                case CHARGE_SPIT -> frameIdx = 2;
                case SPIT -> frameIdx = 3;
                case LEAP_CHARGE -> frameIdx = 5;
                case LEAP_AIR -> {
                    double progress = 1.0 - Math.max(0.0, stateTime) / 1.4;
                    if (progress < 0.20) {
                        frameIdx = 4;
                    } else if (progress < 0.45) {
                        frameIdx = 6;
                    } else if (progress < 0.78) {
                        frameIdx = 7;
                    } else {
                        frameIdx = 4;
                    }
                }
                case LAND_SLAM -> frameIdx = stateTime > 0.18 ? 5 : 8;
                default -> frameIdx = 0;
            }

            BufferedImage sprite = isFlashing() ? flashFrames[frameIdx] : frames[frameIdx];
            int drawX = x + (w - DRAW_SIZE) / 2;
            int feetOffset = (int) Math.round(90.0 * DRAW_SIZE / 96.0);
            int drawY = (y + h) - feetOffset - hOffset;

            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            if (facingLeft) {
                g.drawImage(sprite, drawX + DRAW_SIZE, drawY, -DRAW_SIZE, DRAW_SIZE, null);
            } else {
                g.drawImage(sprite, drawX, drawY, DRAW_SIZE, DRAW_SIZE, null);
            }
            return;
        }

        // Procedural fallback if Monstro_Sheet.png is missing
        g.setColor(isFlashing() ? Color.WHITE : new Color(185, 130, 115));
        g.fillOval(x, y - hOffset, w, h);
        g.setColor(Color.BLACK);
        g.drawOval(x, y - hOffset, w, h);
    }
    private void shotgunBurst(Player target) {
        double dx = target.getCenterx() - getCenterx();
        double dy = target.getCentery() - getCentery();
        double baseAngle = Math.atan2(dy, dx);
        for (int i= 0; i<10; i++){
            double angle = baseAngle + (random.nextDouble() - 0.5) * 0.9;
            double speed = SHOT_SPEED * (0.75 + random.nextDouble() * 0.5);
            double size  = 10.0 + random.nextDouble() * 8.0;

            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;

            addProjectile(new Projectile(getCenterx(), getCentery(), vx, vy, SHOT_DAMAGE, SHOT_RANGE, size, false));
        }
    }
    private void Slam() {
        double slamSpeed=SHOT_SPEED*0.85;
        double slamRange=SHOT_RANGE*0.85;
        for (int i= 0; i<12; i++){
        double angle = (2*Math.PI*i)/12.0 +(random.nextDouble() - 0.5) * 0.15;

        double vx = Math.cos(angle) * slamSpeed;
        double vy = Math.sin(angle) * slamSpeed;

            addProjectile(new Projectile(getCenterx(), getCentery(), vx, vy, SHOT_DAMAGE, slamRange, 14.0, false));
        }
    }
}
