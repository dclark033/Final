package project;

public class Projectile {
    public int targetId;
    public int damage;
    int speed;
    int gridX;
    int gridY;

    public void Projectile (int dmg, int id, int x, int y){
        damage = dmg;
        targetId = id;
        speed = 10;
        gridX = x;
        gridY = y;
    }
}