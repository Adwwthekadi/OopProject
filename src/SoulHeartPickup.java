import java.awt.*;//34an java t3rf graphis2d w color
public class SoulHeartPickup extends Pickup {
    public SoulHeartPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el 2lb
    }

    protected boolean applyTo(Player player) {
        if (player.getMaxRedHearts() + player.getSoulHearts() >= Player.DEFAULT_MAX_HEARTS) {
            return false;

        }
        player.addSoulHearts(1.0);
        return true;
    }
    public void render(Graphics2D g){
        int x = (int) getxCords();
        int y = (int) getyCords();
        int size = (int) SIZE;
        g.setColor(new Color(85,165,245));//loon azra2
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
