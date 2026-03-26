package chesspong.model;

import java.util.List;
import java.io.Serializable;

public class Joueur implements Serializable {
    private String nom;
    private List<Piece> pieces;
    private Barriere barriere;
    private static final long serialVersionUID = 1L;

    public Joueur(String nom, List<Piece> pieces, Barriere barriere) {
        this.nom = nom;
        this.pieces = pieces;
        this.barriere = barriere;
    }

    public String getNom() { return nom; }
    public List<Piece> getPieces() { return pieces; }
    public Barriere getBarriere() { return barriere; }

    public boolean roiMort() {
        // Vérifie si le roi de ce joueur est mort
        for (Piece p : pieces) {
            if (p.getType().equals("Roi")) {
                return p.estMort();
            }
        }
        return true; // Pas de roi trouvé = mort
    }
}
