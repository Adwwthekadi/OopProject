import java.awt.*;

public class TamerDosny extends Montster{
    public static final double DEFAULT_WIDTH= 36.0;
    public static final double DEFAULT_HEIGHT= 44.0;
    public static final double DEFAULT_HP = 12.0;
    public static final double DEFAULT_SPEED = 110.0 ;
    public static final double DEFAULT_CONTACT_DAMAGE = 0.5;
    public static final double FLEE_DISTANCE =170.0;
    public static final double CHASE_DISTANCE = 320.0;
    public static final double FIRE_COOLDOWN = 1.6;
    public static final double FIRE_SPEED = 260.0;
    public static final double FIRE_DAMAGE = 0.5;
    public static final double FIRE_RANGE = 450.0;

    private double fireTime;
    private boolean facingLeft;

    public TamerDosny(double xCords, double yCords, Player target) {
        super(xCords, yCords, DEFAULT_WIDTH,DEFAULT_HEIGHT,DEFAULT_HP, target,DEFAULT_SPEED,DEFAULT_CONTACT_DAMAGE);
        this.fireTime=FIRE_COOLDOWN;
        this.facingLeft=true;
    }

    @Override
    protected void updateAI(double deltatime) {
        Player target = getTarget();
        if (target == null || !target.isAlive()) {
            setxVelocity(0);
            setyVelocity(0);
            return;
        }
        double dx = target.getCenterx() - getCenterx();
        double dy = target.getCentery() - getCentery();
        double distance = Math.hypot(dx, dy);
        facingLeft = dx<0;
        if ( distance == 0){
            setxVelocity(0);
            setyVelocity(0);
            return;
        }
        if (distance < FLEE_DISTANCE) {
            setxVelocity(-(dx / distance)*getSpeed());
            setyVelocity(-(dy / distance)*getSpeed());
        }
        else if (distance > CHASE_DISTANCE) {
            setxVelocity(+(dx / distance)*getSpeed());
            setyVelocity(+(dy / distance)*getSpeed());
        }
        else {
            setxVelocity(0);
            setyVelocity(0);
        }
        fireTime-=deltatime;
        if (fireTime <= 0 && distance <= FIRE_RANGE && distance >= FLEE_DISTANCE) {
        double shotVx = (dx / distance)*FIRE_SPEED;
        double shotVy = (dy / distance)*FIRE_SPEED;
        addProjectile(new Projectile(getCenterx(),getCentery(),shotVx,shotVy,FIRE_DAMAGE,FIRE_RANGE,false));
        fireTime=FIRE_COOLDOWN;
        }
    }

    @Override
    public void render(Graphics2D g) {

    }
}
