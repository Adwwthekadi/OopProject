import java.awt.*;//34an java t3rf graphis2d w color
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class KeyPickup extends Pickup {
    private static BufferedImage sprite;
    private static boolean spriteLoaded = false;

    public KeyPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el key
        loadSpriteIfNeeded();
    }

    private static void loadSpriteIfNeeded() {
        if (spriteLoaded) {
            return;
        }
        spriteLoaded = true;
        try {
            sprite = ImageIO.read(new File("assets/key.png"));
        } catch (IOException e) {
            System.out.println("Could not load assets/key.png, using fallback drawing.");
            sprite = null;
        }
    }

    protected boolean applyTo(Player player) {
        player.addKeys(1);//zwd mfta7 1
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
            int drawW = 22;
            int drawH = 28;
            int drawX = x + (size - drawW) / 2;
            int drawY = y + (size - drawH) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            return;
        }

        g.setColor(new Color(255, 255, 255));//color
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
