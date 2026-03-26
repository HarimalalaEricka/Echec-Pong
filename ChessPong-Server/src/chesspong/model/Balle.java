package chesspong.model;

import java.io.Serializable;

public class Balle implements Serializable {
    private double x, y;    
    private double dx, dy;  
    private static final long serialVersionUID = 1L;

    public Balle(double x, double y, double dx, double dy) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getDx() { return dx; }
    public double getDy() { return dy; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setDx(double dx) { this.dx = dx; }
    public void setDy(double dy) { this.dy = dy; }

    public void move() {
        x += dx;
        y += dy;
    }

    public void bounceX() { dx = -dx; }
    public void bounceY() { dy = -dy; }
}
