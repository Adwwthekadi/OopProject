import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.awt.*;

public abstract class Montster extends Entity{
private double maxHp;
private double Hp;
private double contactDamage;
private double speed;
private double damageFlashTimer;
private Player target;
private List<Projectile> spawnedProjectiles;

    protected Montster(double xCords, double yCords, double width, double height, double maxHp, Player target, double speed, double contactDamage) {
        super(xCords, yCords, width, height, true);
        if (maxHp <= 0 ||contactDamage < 0 ||speed<0){
            throw new IllegalArgumentException("Enemy Parameters are wrong");
        }
        this.maxHp = maxHp;
        this.target = target;
        this.speed = speed;
        this.contactDamage = contactDamage;
        this.Hp = this.maxHp;
        this.spawnedProjectiles = new ArrayList<>();
        this.damageFlashTimer = 0.0;
    }

    public void takeDamage(double damageAmount){
        if (!isAlive() || damageAmount <= 0){
            return;
        }
        Hp = Math.max(0, Hp-damageAmount);
        damageFlashTimer = 0.1;
        if (Hp <= 0){
            kill();
        }
    }

    @Override
    public void onCollision(Entity other) {
        super.onCollision(other);
        if (other == null || !isAlive()|| !other.isAlive()){
            return;
        }
        if (other instanceof Player && contactDamage > 0){
            Player p = (Player) other;
            p.takeDamage(contactDamage);
        }
    }

    protected abstract void updateAI(double deltatime);

    @Override
    public void update(double deltatime) {
        if (!isAlive()||deltatime < 0){
            return;
        }
        damageFlashTimer= Math.max(0,damageFlashTimer-deltatime);
        updateAI( deltatime );
        applyVelocity(deltatime);
    }

    protected void addProjectile(Projectile p){if (p != null){spawnedProjectiles.add(p);}}

    public List<Projectile> takeSpawnedProjectiles() {
        List<Projectile> copy = new ArrayList<>(spawnedProjectiles);
        spawnedProjectiles.clear();
        return copy;
    }
    protected void drawHealthBar(Graphics2D g){
            int x = (int) Math.round(getxCords());
            int y = (int) Math.round(getyCords());
            int barW = (int) Math.round(getWidth());
            int barH = 6;
            int barY = y - 12;

            g.setColor(new Color(30, 30, 30));
            g.fillRect(x, barY, barW, barH);
            
            int filledW = (int) Math.round(barW * (Hp / maxHp));
            g.setColor(new Color(230, 65, 65));
            g.fillRect(x, barY, filledW, barH);

            g.setColor(Color.BLACK);
            g.drawRect(x, barY, barW, barH);
    }

    public double getMaxHp() {
        return maxHp;
    }

    public double getHp() {
        return Hp;
    }

    public double getContactDamage() {
        return contactDamage;
    }

    public double getSpeed() {
        return speed;
    }

    public double getDamageFlashTimer() {
        return damageFlashTimer;
    }

    public Player getTarget() {
        return target;
    }

    public void setTarget(Player target) {
        this.target = target;
    }
    public boolean isFlashing(){
        return damageFlashTimer > 0;
    }
}
