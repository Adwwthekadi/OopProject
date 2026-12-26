import java.awt.*;//34an java t3rf graphis2d w color
public class RedHeartPickup extends Pickup {
    public RedHeartPickup(double xCords, double yCords) {
        super(xCords, yCords);//mkan ely hy respawn feh el 2lb
    }

    protected boolean applyTo(Player player) {
        if (player.getRedHearts() >= player.getMaxRedHearts()){//lw el 2lob akber aw 2d el max
           return false;
        }
        player.healRedHearts(1.0);//el RedHearts tzed 1.0
        return true;
    }
    public void render(Graphics2D g){
        int x = (int) getxCords();
        int y = (int) getyCords();
        int size = (int) SIZE;
    g.setColor(new Color(220,45,45));//loon a7mer
    g.fillOval(x,y,size,size);//dayra 34an x=y
    }
}
