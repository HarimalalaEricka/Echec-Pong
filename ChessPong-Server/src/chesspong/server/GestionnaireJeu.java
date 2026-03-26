package chesspong.server;

import chesspong.model.*;
import java.util.List;

public class GestionnaireJeu {
    private int nbColonnes;
    private int nbLignes;
    private int tailleCase;
    
    public GestionnaireJeu(int nbColonnes, int nbLignes, int tailleCase) {
        this.nbColonnes = nbColonnes;
        this.nbLignes = nbLignes;
        this.tailleCase = tailleCase;
    }
    
    /**
     * Gère toute la logique du jeu pour un tour
     */
    public void gererTour(Joueur joueur1, Joueur joueur2, Balle balle) {
        balle.move();
        gererCollisionsMurs(balle);
        gererCollisionsBarrieres(joueur1, joueur2, balle);
        gererCollisionsPieces(joueur1, joueur2, balle);
    }
    
    /**
     * Gère les collisions avec les murs du terrain
     */
    private void gererCollisionsMurs(Balle balle) {
        double centreX = balle.getX();
        double centreY = balle.getY();
        int rayon = 10; // correspond à ton dessin (diamètre 20)

        int limiteGauche = 0;
        int limiteDroite = nbColonnes * tailleCase;
        int limiteHaut = 0;
        int limiteBas = nbLignes * tailleCase;

        // Mur GAUCHE
        if (centreX - rayon < limiteGauche) {
            balle.bounceX();
            balle.setX(limiteGauche + rayon);
        }

        // Mur DROIT
        if (centreX + rayon > limiteDroite) {
            balle.bounceX();
            balle.setX(limiteDroite - rayon);
        }

        // Mur HAUT
        if (centreY - rayon < limiteHaut) {
            balle.bounceY();
            balle.setY(limiteHaut + rayon);
        }

        // Mur BAS
        if (centreY + rayon > limiteBas) {
            balle.bounceY();
            balle.setY(limiteBas - rayon);
        }
    }


        
    /**
     * Gère les collisions avec les barrières des joueurs
     */
    private void gererCollisionsBarrieres(Joueur joueur1, Joueur joueur2, Balle balle) {
        Barriere barriere1 = joueur1.getBarriere();
        Barriere barriere2 = joueur2.getBarriere();

        gererCollision(balle, barriere1);
        gererCollision(balle, barriere2);
    }

    private void gererCollision(Balle balle, Barriere barriere) {
        int balleRayon = 10;
        int barriereHauteur = 10;
        int barriereLargeur = barriere.getLargeur();
        
        if (!Collision.balleToucheBarriere(balle, barriere)) return;
        
        // Calculer le centre de la balle et de la barrière
        double balleX = balle.getX();
        double balleY = balle.getY();
        double barriereCentreY = barriere.getY() + barriereHauteur / 2.0;
        
        // Déterminer de quel côté la collision se produit
        double dy = balle.getDy();
        
        // Si la balle vient d'au-dessus
        if (balleY < barriere.getY() && dy > 0) {
            balle.bounceY();
            balle.setY(barriere.getY() - balleRayon - 1);
        }
        // Si la balle vient d'en-dessous
        else if (balleY > barriere.getY() + barriereHauteur && dy < 0) {
            balle.bounceY();
            balle.setY(barriere.getY() + barriereHauteur + balleRayon + 1);
        }
        // Si collision sur les côtés (au même niveau)
        else {
            // Rebond horizontal
            balle.bounceX();
            
            // Repositionner pour éviter de rester coincé
            if (balleX < barriere.getX()) {
                balle.setX(barriere.getX() - balleRayon - 1);
            } else {
                balle.setX(barriere.getX() + barriereLargeur + balleRayon + 1);
            }
        }
    }


    
    /**
     * Gère les collisions avec les pièces (à compléter)
     */
    private void gererCollisionsPieces(Joueur joueur1, Joueur joueur2, Balle balle) {
        // Pour le joueur 1
        for (Piece piece : joueur1.getPieces()) {
            if (!piece.estMort() && Collision.balleTouchePiece(balle, piece)) {
                System.out.println("Balle touche pièce J1: " + piece.getType());
                // Logique de collision avec pièce
                balle.bounceY();
                piece.perdreVie();
                // Ici vous pourriez marquer la pièce comme morte
                // piece.setMort(true);
            }
        }
        
        // Pour le joueur 2
        for (Piece piece : joueur2.getPieces()) {
            if (!piece.estMort() && Collision.balleTouchePiece(balle, piece)) {
                System.out.println("Balle touche pièce J2: " + piece.getType());
                // Logique de collision avec pièce
                balle.bounceY();
                piece.perdreVie();
                // Ici vous pourriez marquer la pièce comme morte
                // piece.setMort(true);
            }
        }
    }
    
    /**
     * Vérifie si un joueur a gagné (toutes ses pièces sont mortes)
     */
    public boolean verifierVictoire(Joueur joueur) {
        for (Piece piece : joueur.getPieces()) {
            if (!piece.estMort()) {
                return false; // Il reste au moins une pièce vivante
            }
        }
        return true; // Toutes les pièces sont mortes
    }
    
    /**
     * Réinitialise la balle au centre après un but
     */
    public void repositionnerBalle(Balle balle) {
        int centreX = (nbColonnes/2) * tailleCase - tailleCase/2;
        int centreY = (nbLignes/2) * tailleCase;
        balle.setX(centreX);
        balle.setY(centreY);
    }
}