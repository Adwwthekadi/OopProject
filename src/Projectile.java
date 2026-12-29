import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Projectile extends Entity {
    public static final double DEFAULT_SIZE = 14.0;
    public static final double DEFAULT_HEIGHT= 18.0;
    public static final double DROP_START_RATIO =0.75;

    private static BufferedImage ta3myaSprite;
    private static boolean spriteLoaded = false;

    private double damage;
    private double maxRange;
    private double distanceTraveled=0.0;
    private boolean fromPlayer;
private boolean piercing=false,poison=false,homing=false;

    public Projectile(double centerX,double centerY,double vx,double vy,double damage,double maxRange,boolean fromPlayer) {
        this(centerX,centerY,vx,vy,damage,maxRange,DEFAULT_SIZE,fromPlayer);
    }
    public Projectile(double centerX,double centerY,double vx,double vy,double damage,double maxRange,double size,boolean fromPlayer) {
        super(centerX -size/2.0,centerY-size/2.0,size,size,false);
        if ( damage <=0 ||maxRange <=0) {
            throw new IllegalArgumentException("Invalid damage or max range");
        }
        setxVelocity(vx);
        setyVelocity(vy);
        setHeightOffset(DEFAULT_HEIGHT);
        this.damage=damage;
        this.maxRange=maxRange;
        this.fromPlayer=fromPlayer;
        this.distanceTraveled=0.0;
        this.piercing=false;
        this.poison=false;
        this.homing=false;
        loadSpriteIfNeeded();
    }

    private static void loadSpriteIfNeeded() {
        if (spriteLoaded) {
            return;
        }
        spriteLoaded = true;
        try {
            ta3myaSprite = ImageIO.read(new File("assets/ta3mya tears.png"));
        } catch (IOException e) {
            System.out.println("Could not load assets/ta3mya tears.png, using fallback drawing.");
            ta3myaSprite = null;
        }
    }

    @Override
    public void update(double deltatime) {
        if (!isAlive()|| deltatime <= 0) {
            return;
        }
        double oldX =getxCords();
        double oldY =getyCords();
applyVelocity(deltatime);
double dx=getxCords()-oldX;
double dy=getyCords()-oldY;
distanceTraveled+=Math.hypot(dx,dy);
double progress =distanceTraveled/maxRange;
        if (progress >= DROP_START_RATIO) {
            double dropProgress = (progress - DROP_START_RATIO) / (1.0 - DROP_START_RATIO);
            setHeightOffset(Math.max(0.0, DEFAULT_HEIGHT * (1.0 - dropProgress)));
        }
        if (distanceTraveled >= maxRange) {
            kill();
        }
    }

    @Override
    public void onCollision(Entity other) {
        super.onCollision(other);
        if ( other == null || !isAlive() || !other.isAlive()) {
return;
        }
        if (!fromPlayer && other instanceof Player) {
            Player player = (Player) other;
            player.takeDamage(damage);
            kill();
        } else if (fromPlayer && other instanceof Montster) {
            Montster monster = (Montster) other;
            monster.takeDamage(damage);
            if (!piercing) {
                kill();
            }
        }
    }

    @Override
    public void render(Graphics2D g) {
        if ( !isAlive()) {return;}
        int x = (int) Math.round(getxCords());
        int y = (int) Math.round(getyCords());
        int w = (int) Math.round(getWidth());
        int h = (int) Math.round(getHeight());
        int hOffset = (int) Math.round(getHeightOffset());
        g.setColor(new Color(0, 0, 0, 90)); // semi-transparent black
        g.fillOval(x + 2, y + h / 2, Math.max(4, w - 4), Math.max(4, h / 2));

        int drawY = y - hOffset;
        if (fromPlayer && !homing && !poison && ta3myaSprite != null) {
            int drawSize = Math.max(20, (int) Math.round(w * 1.5));
            int drawX = x + (w - drawSize) / 2;
            int spriteY = drawY + (h - drawSize) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(ta3myaSprite, drawX, spriteY, drawSize, drawSize, null);
            return;
        }

        // 2. Pick tear color based on owner & modifiers
        if (!fromPlayer) {
            g.setColor(new Color(210, 45, 45));    // red enemy shot
        } else if (homing) {
            g.setColor(new Color(155, 75, 220));   // purple Spoon Bender
        } else if (poison) {
            g.setColor(new Color(75, 190, 75));    // green poison
        } else {
            g.setColor(new Color(110, 200, 255));  // light blue tear (or new Color(165, 115, 55) for ta3mya!)
        }
        // 3. Tear body shifted upward by hOffset (drops onto shadow as hOffset -> 0)
        g.fillOval(x, drawY, w, h);
        // Subtle dark outline so it stands out on the basement floor
        g.setColor(new Color(40, 40, 40, 160));
        g.drawOval(x, drawY, w, h);
    }

    public double getDamage() {
        return damage;
    }

    public double getMaxRange() {
        return maxRange;
    }

    public double getDistanceTraveled() {
        return distanceTraveled;
    }

    public boolean isFromPlayer() {
        return fromPlayer;
    }

    public boolean isPiercing() {
        return piercing;
    }

    public void setPiercing(boolean piercing) {
        this.piercing = piercing;
    }

    public boolean isPoison() {
        return poison;
    }

    public void setPoison(boolean poison) {
        this.poison = poison;
    }

    public boolean isHoming() {
        return homing;
    }

    public void setHoming(boolean homing) {
        this.homing = homing;
    }
}
