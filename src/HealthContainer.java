public interface HealthContainer {
    double getRedHearts();//oloobo ad eh dlw
    double getMaxRedHearts();//akbar 3adad health ywslo
    double getSoulHearts();//yshoof 3ndo temp hearts zyada ad eh
    double getTotalHearts();// total hearts temp w perm
    boolean isAlive();
    boolean takeDamage(double damageAmount);//khad damage? ad eh b2a
    void healRedHearts(double healAmount);//khad heal? ad eh b2a
    void addRedHeartContainer(double addAmount,boolean fillNewContainers);//zwd el max health? ad eh b2a
    void removeRedHeartContainer(double removeAmount);//momkn ytshal kman f deals aw items
    void addSoulHearts(double soulHeartAmount);//zwd ya basha temp hearts
}
