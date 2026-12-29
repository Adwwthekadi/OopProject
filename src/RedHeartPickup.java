import java.awt.*;//34an java t3rf graphis2d w color
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class RedHeartPickup extends Pickup {
    private static BufferedImage sprite;
    private static boolean spriteLoaded = false;

    public RedHeartPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el 2lb
        loadSpriteIfNeeded();
    }

    private static void loadSpriteIfNeeded() {
        if (spriteLoaded) {
            return;
        }
        spriteLoaded = true;
        try {
            sprite = ImageIO.read(new File("assets/issac heart.png"));
        } catch (IOException e) {
            System.out.println("Could not load assets/issac heart.png, using fallback drawing.");
            sprite = null;
        }
    }

    protected boolean applyTo(Player player) {
        if (player.getRedHearts() >= player.getMaxRedHearts()){//lw el 2lob akber aw 2d el max
           return false;
        }
        player.healRedHearts(1.0);//el RedHearts tzed 1.0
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

        g.setColor(new Color(220,45,45));//loon a7mer
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
