import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Eye extends Montster{
public static final double DEFAULT_SIZE=34.0,DEFAULT_HP=7.0,DEFAULT_SPEED=115.0,DEFAULT_CONTACT_DAMAGE=0.5;
public static final double SPRITE_SCALE = 1.5;

private static final int FRAME_COUNT = 4;
private static final int[] FLAP_SEQUENCE = { 0, 1, 2, 3, 2, 1 };
private static final double FRAME_DURATION = 0.08;

private static BufferedImage[] frames;
private static BufferedImage[] flashFrames;
private static boolean spritesLoaded = false;

private double flapTime;

    public Eye(double xCords, double yCords, Player target) {
        super(xCords, yCords, DEFAULT_SIZE, DEFAULT_SIZE, DEFAULT_HP, target, DEFAULT_SPEED, DEFAULT_CONTACT_DAMAGE);
        this.flapTime = 0.0;
        loadSpritesIfNeeded();
    }

    private static void loadSpritesIfNeeded() {
        if (spritesLoaded) {
            return;
        }
        spritesLoaded = true;
        try {
            BufferedImage sheet = ImageIO.read(new File("assets/Eye_Sheet.png"));
            int frameW = sheet.getWidth() / FRAME_COUNT;
            int frameH = sheet.getHeight();
            frames = new BufferedImage[FRAME_COUNT];
            flashFrames = new BufferedImage[FRAME_COUNT];
            for (int i = 0; i < FRAME_COUNT; i++) {
                BufferedImage frame = sheet.getSubimage(i * frameW, 0, frameW, frameH);
                frames[i] = frame;
                flashFrames[i] = createWhiteFlashFrame(frame);
            }
        } catch (IOException e) {
            System.out.println("Could not load assets/Eye_Sheet.png, using fallback drawing.");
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
        flapTime += deltatime;
        Player target = getTarget();
        if(target==null || !target.isAlive()){
        setxVelocity(0);
        setyVelocity(0);
        return;
        }
        double dx = target.getCenterx()-getCenterx();
        double dy = target.getCentery()-getCentery();
        double distance = Math.hypot(dx,dy);
        if(distance==0){
            setxVelocity(0);
            setyVelocity(0);
        return;
        }
            double vx = (dx/distance)*getSpeed();
        double vy = (dy/distance)*getSpeed();
        vy += Math.sin(flapTime * 8) * 30;
        setxVelocity(vx);
        setyVelocity(vy);
    }

    @Override
    public void render(Graphics2D g) {
        if (!isAlive()) {
            return;
        }
        int x=(int) Math.round(getxCords());
        int y=(int) Math.round(getyCords());
        int w=(int) Math.round(getWidth());
        int h=(int) Math.round(getHeight());

        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(x + 3, y + h + 2, Math.max(6, w - 6), 8);

        if (frames != null) {
            int seqIndex = ((int) (flapTime / FRAME_DURATION)) % FLAP_SEQUENCE.length;
            int frameIdx = FLAP_SEQUENCE[seqIndex];
            BufferedImage sprite = isFlashing() ? flashFrames[frameIdx] : frames[frameIdx];
            int drawW = (int) Math.round(sprite.getWidth() * SPRITE_SCALE);
            int drawH = (int) Math.round(sprite.getHeight() * SPRITE_SCALE);
            int drawX = x + (w - drawW) / 2;
            int drawY = y + (h - drawH) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            drawHealthBar(g);
            return;
        }

        int wingFlap = (int) Math.round(Math.sin(flapTime * 35.0) * 3.0);
        int wingW = Math.max(8, w / 2);
        int wingH = Math.max(6, h / 3);
        int wingY = y + h / 4 + wingFlap;
        g.setColor(new Color(220, 235, 255, 170));
        g.fillOval(x - wingW / 2, wingY, wingW, wingH);
        g.fillOval(x + w - wingW / 2, wingY, wingW, wingH);
        g.setColor(new Color(90, 100, 120, 150));
        g.drawOval(x - wingW / 2, wingY, wingW, wingH);
        g.drawOval(x + w - wingW / 2, wingY, wingW, wingH);

        g.setColor(isFlashing() ? Color.WHITE : new Color(145, 35, 35));
        g.fillOval(x, y, w, h);
        g.setColor(Color.BLACK);
        g.drawOval(x, y, w, h);
        
        int eyeSize = 4;
        g.setColor(new Color(255, 230, 120));
        g.fillOval(x + w / 3 - eyeSize / 2, y + h / 2 - eyeSize / 2, eyeSize, eyeSize);
        g.fillOval(x + (2 * w) / 3 - eyeSize / 2, y + h / 2 - eyeSize / 2, eyeSize, eyeSize);

        drawHealthBar(g);
    }
}
