public abstract class Pickup extends Entity {
    public static final double SIZE = 22.0; //unchangable , one valu for all pickup

    protected Pickup(double xCords, double yCord) {
        super(xCords, yCord, SIZE, SIZE, false);
    }

    protected abstract boolean applyTo(Player player); //return if it collected or not

    public void update(double deltatime) {
        //empty cuase pickup dousnt change its location and we dont need implment it in childs
    }

    public void onCollision(Entity other) {
        if (isAlive() && other instanceof Player) {//is alive y3ny lw lessa mwgood w ely 5do player m4 ay haga tnya zy projectile
            Player p = (Player) other;
            boolean taken = applyTo(p);
            if (taken) {
                kill();//lw pickup eta5d byt3mlo kill 34an y5tfy
            }
        }

    }
}
