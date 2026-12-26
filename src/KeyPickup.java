import java.awt.*;//34an java t3rf graphis2d w color
public class KeyPickup extends Pickup {
    public KeyPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el key
    }

    protected boolean applyTo(Player player) {
        player.addKeys(1);//zwd mfta7 1
        return true;
    }
    public void render(Graphics2D g){
        int x = (int) getxCords();
        int y = (int) getyCords();
        int size = (int) SIZE;

        g.setColor(new Color(255, 255, 255));//color
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
