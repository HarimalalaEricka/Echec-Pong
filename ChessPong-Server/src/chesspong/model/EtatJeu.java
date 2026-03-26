package chesspong.model;

import java.io.Serializable;

public class EtatJeu implements Serializable {
    private Joueur joueur1;
    private Joueur joueur2;
    private Balle balle;
    private static final long serialVersionUID = 1L;

    public EtatJeu(Joueur j1, Joueur j2, Balle balle) {
        this.joueur1 = j1;
        this.joueur2 = j2;
        this.balle = balle;
    }

    public Joueur getJoueur1() { return joueur1; }
    public Joueur getJoueur2() { return joueur2; }
    public Balle getBalle() { return balle; }
}
