package chesspong.server;

import chesspong.model.Balle;
import chesspong.model.Piece;
import chesspong.model.Barriere;

public class Collision {

    public static boolean balleTouchePiece(Balle balle, Piece piece) {
        return balle.getX() >= piece.getX() && 
               balle.getX() <= piece.getX() + 50 &&
               balle.getY() >= piece.getY() && 
               balle.getY() <= piece.getY() + 50;
    }

   public static boolean balleToucheBarriere(Balle balle, Barriere barriere) {
        double balleX = balle.getX();
        double balleY = balle.getY();
        int balleRayon = 10; 
        
        int barriereX = barriere.getX();
        int barriereY = barriere.getY();
        int barriereLargeur = barriere.getLargeur();
        int barriereHauteur = 10;
        
        // Trouver le point le plus proche sur la barrière
        double closestX = clamp(balleX, barriereX, barriereX + barriereLargeur);
        double closestY = clamp(balleY, barriereY, barriereY + barriereHauteur);
        
        // Calculer la distance
        double distanceX = balleX - closestX;
        double distanceY = balleY - closestY;
        
        // Vérifier si la distance est inférieure au rayon
        return (distanceX * distanceX + distanceY * distanceY) <= (balleRayon * balleRayon);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}