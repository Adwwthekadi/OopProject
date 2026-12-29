import java.awt.*;//34an java t3rf graphis2d w color
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class TaemyaMahshyaPickup extends Pickup {
    private static BufferedImage sprite;
    private static boolean spriteLoaded = false;

    public TaemyaMahshyaPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh
        loadSpriteIfNeeded();
    }

    private static void loadSpriteIfNeeded() {
        if (spriteLoaded) {
            return;
        }
        spriteLoaded = true;
        try {
            sprite = ImageIO.read(new File("assets/taemya mahshya.png"));
        } catch (IOException e) {
            System.out.println("Could not load assets/taemya mahshya.png, using fallback drawing.");
            sprite = null;
        }
    }

    protected boolean applyTo(Player player) {
        player.addTaemyaMahshya(1);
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
            int drawSize = 28;
            int drawX = x + (size - drawSize) / 2;
            int drawY = y + (size - drawSize) / 2 - 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(sprite, drawX, drawY, drawSize, drawSize, null);
            return;
        }

        g.setColor(new Color(40,40,45));//black
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
