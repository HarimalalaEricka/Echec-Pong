package chesspong.model;

import java.io.Serializable;
public class Piece implements Serializable{
    private String type; 
    private int x, y;    
    private int vies;   
    private int taille = 20;

    public Piece(String type, int x, int y, int vies) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.vies = vies;
    }

    public String getType() { return type; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getVies() { return vies; }
    public int getTaille() { return taille; }

    public void perdreVie() { 
        if(vies > 0) vies--;
    }

    public boolean estMort() { return vies <= 0; }
}
