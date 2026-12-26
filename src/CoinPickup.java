import java.awt.*;//34an java t3rf graphis2d w color
public class CoinPickup extends Pickup {
    public CoinPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh
    }

    protected boolean applyTo(Player player) {
        player.addCoins(1);
        return true;
    }
    public void render(Graphics2D g){
        int x = (int) getxCords();
        int y = (int) getyCords();
        int size = (int) SIZE;

        g.setColor(new Color(245,200,60));//yellow
        g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
