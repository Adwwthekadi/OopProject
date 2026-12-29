import java.awt.*;//34an java t3rf graphis2d w color
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class SoulHeartPickup extends Pickup {
    private static BufferedImage sprite;
    private static boolean spriteLoaded = false;

    public SoulHeartPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el 2lb
        loadSpriteIfNeeded();
    }

    private static void loadSpriteIfNeeded() {
        if (spriteLoaded) {
            return;
        }
        spriteLoaded = true;
        try {
            sprite = ImageIO.read(new File("assets/soul heart.png"));
        } catch (IOException e) {
            System.out.println("Could not load assets/soul heart.png, using fallback drawing.");
            sprite = null;
        }
    }

    protected boolean applyTo(Player player) {
        if (player.getMaxRedHearts() + player.getSoulHearts() >= Player.DEFAULT_MAX_HEARTS) {
            return false;

        }
        player.addSoulHearts(1.0);
        return true;
    }

    public void render(Graphics2D g){
        if (!isAlive()) {
            return;
        }
        int x = (int) getxCords();
        int y = (int) getyCords();
        int size = (int) SIZE;

        // Floor shadow
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval(x + 2, y + size - 6, size - 4, 8);

        if (sprite != null) {
            int drawSize = 24;
            int drawX = x + (size - drawSize) / 2;
            int drawY = y + (size - drawSize) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawSize, drawSize, null);
            return;
        }

        g.setColor(new Color(85,165,245));//loon azra2
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
