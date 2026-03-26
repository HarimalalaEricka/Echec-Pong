package chesspong.model;

import java.util.List;

public class Plateau {
    private int largeur, hauteur;
    private List<Piece> pieces;
    private static final long serialVersionUID = 1L;

    public Plateau(int largeur, int hauteur, List<Piece> pieces) {
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.pieces = pieces;
    }

    public List<Piece> getPieces() { return pieces; }
    public int getLargeur() { return largeur; }
    public int getHauteur() { return hauteur; }
}
