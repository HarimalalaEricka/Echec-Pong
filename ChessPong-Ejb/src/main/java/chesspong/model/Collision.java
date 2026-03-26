package chesspong.model;

public class Collision {

    // Vérifie si la balle touche une pièce (simplifié)
    public static boolean balleTouchePiece(Balle balle, Piece piece) {
        double balleX = balle.getX();
        double balleY = balle.getY();
        int pieceX = piece.getX();
        int pieceY = piece.getY();
        int taille = piece.getTaille(); // supposons que Piece a getTaille()

        // Vérifie si le centre de la balle est dans le carré de la pièce
        return balleX >= pieceX && balleX <= pieceX + taille &&
               balleY >= pieceY && balleY <= pieceY + taille;
    }
}
