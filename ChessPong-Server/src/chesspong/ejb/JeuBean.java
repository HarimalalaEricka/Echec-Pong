package chesspong.ejb;

import jakarta.ejb.Singleton;
import chesspong.model.*;

import java.util.List;

@Singleton
public class JeuBean {

    private Joueur joueur1;
    private Joueur joueur2;
    private Balle balle;

    public void initJeu(Joueur j1, Joueur j2, Balle balleInit) {
        this.joueur1 = j1;
        this.joueur2 = j2;
        this.balle = balleInit;
    }

    public EtatJeu getEtatJeu() {
        return new EtatJeu(joueur1, joueur2, balle);
    }

    public void deplacerBarriere(int joueurId, int x) {
        if (joueurId == 1) joueur1.getBarriere().setX(x);
        else joueur2.getBarriere().setX(x);
    }

    public void updateBalle() {
        balle.setX(balle.getX() + balle.getDx());
        balle.setY(balle.getY() + balle.getDy());

        // collisions avec les murs
        if (balle.getX() < 0 || balle.getX() > 400) balle.setDx(-balle.getDx());
        if (balle.getY() < 0 || balle.getY() > 400) balle.setDy(-balle.getDy());

        // collisions avec pièces et barrières → logique complète à ajouter
    }
}
