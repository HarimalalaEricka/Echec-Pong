package chesspong.model;

import java.io.Serializable;

public class Barriere implements Serializable {
    private int x, y;  
    private int largeur;
    private static final long serialVersionUID = 1L;

    public Barriere(int x, int y, int largeur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public int getLargeur() { return largeur; }
}
