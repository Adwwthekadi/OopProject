import java.awt.*;
import java.awt.geom.Rectangle2D;

public abstract class Entity {
    private double xCords,yCords; //cords of the entity to the map
    private double xVelocity,yVelocity; //el velocity of the entity
    private double width,height; //its pixels
    private boolean alive; //if it is alive
    private boolean isSolid; //lw byt3da mn fo2ha
    private double heightOffset; //will use for projectiles 3shan lma ywslo l akher el range ynzlo ykhbato el ard

    //constructor feeh el data w en el velocity as a base is 0 and the entity is always alive
    protected Entity(double xCords,double yCords, double width, double height, boolean isSolid) {
            if (width<= 0 || height <= 0){
                throw new IllegalArgumentException("width and height must be positive");
            }
            this.isSolid=isSolid;
            this.xCords=xCords;
            this.yCords=yCords;
            this.width=width;
            this.height=height;
            this.xVelocity=0.0;
            this.yVelocity=0.0;
            this.alive =true;
            this.heightOffset=0.0;
    }
    abstract public void update(double deltatime);//da el tick speed for every entity cause everyone of them have diff reaction times
    abstract public void render(Graphics2D g);// da lel shape of the entity
    public void onCollision(Entity other){}// what happens lma haga tkhbat f haga
    //da el velocity bta3t el entity cause kol wahada leeha its own speed
    protected  void applyVelocity(double deltatime){
        if (deltatime <= 0){
            return;
        }
        xCords = xCords+xVelocity *deltatime;
        yCords = yCords+yVelocity *deltatime;
    }
    //da el hitbox of the entity based 3la howa feen w hagmo ad eh
    public Rectangle2D.Double getHitbox(){
        return new Rectangle2D.Double(xCords,yCords,width,height);
    }
    //byshoof lma haga tkhbat f haga what to do
    public boolean intersects(Entity other){
        if (other == null || !this.alive || !other.alive){
            return false;
        }
        return this.getHitbox().intersects(other.getHitbox());

    }
    //center el entity feen
    public double getCenterx(){return xCords+width/2;}
    public double getCentery(){return yCords+height/2;}
    //if it dies it dies😀
    public void kill(){
        this.alive =false;
    }

    public double getxCords() {
        return xCords;
    }

    public void setxCords(double xCords) {
        this.xCords = xCords;
    }

    public double getyCords() {
        return yCords;
    }

    public void setyCords(double yCords) {
        this.yCords = yCords;
    }

    public double getxVelocity() {
        return xVelocity;
    }

    public void setxVelocity(double xVelocity) {
        this.xVelocity = xVelocity;
    }

    public double getyVelocity() {
        return yVelocity;
    }

    public void setyVelocity(double yVelocity) {
        this.yVelocity = yVelocity;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        if (width <= 0) {
            throw new IllegalArgumentException("width must be positive");
        }
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        if (height <= 0) {
            throw new IllegalArgumentException("height must be positive");
        }
        this.height = height;
    }

    public double getHeightOffset() {
        return heightOffset;
    }

    public void setHeightOffset(double heightOffset) {
        this.heightOffset = heightOffset;
    }

    public boolean isAlive() {
        return alive;
    }
    public void setAlive(boolean alive
    ) {
        this.alive = alive;
    }
    public boolean isSolid() {
        return isSolid;
    }
    public void setIsSolid(boolean isSolid) {
        this.isSolid = isSolid;
    }
}