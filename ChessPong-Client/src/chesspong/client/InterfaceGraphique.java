package chesspong.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import chesspong.model.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class InterfaceGraphique extends JPanel implements KeyListener {

    private Joueur joueur1, joueur2;
    private Balle balle;
    private int tailleCase = 50;
    private int nbColonnes = 8;
    private int nbLignes = 8;
    private Map<String, Image> imagesPieces;
    private int joueurId;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Map<String, Integer> pieceHPFromServer;
    private Map<String, String> confFromServer;
    private String messageFin = null;

    public InterfaceGraphique() {
        setFocusable(true);
        addKeyListener(this);

        imagesPieces = new HashMap<>();
        imagesPieces.put("Roi", new ImageIcon(getClass().getResource("/chesspong/client/images/roi.jpg")).getImage());
        imagesPieces.put("Reine", new ImageIcon(getClass().getResource("/chesspong/client/images/reine.jpg")).getImage());
        imagesPieces.put("Pion", new ImageIcon(getClass().getResource("/chesspong/client/images/pion.jpg")).getImage());
        imagesPieces.put("Fou", new ImageIcon(getClass().getResource("/chesspong/client/images/fou.jpg")).getImage());
        imagesPieces.put("Cavalier", new ImageIcon(getClass().getResource("/chesspong/client/images/cavalier.jpg")).getImage());
        imagesPieces.put("Tour", new ImageIcon(getClass().getResource("/chesspong/client/images/tour.jpg")).getImage());
    }

    public void setInput(ObjectInputStream in) {
        this.in = in;
    }

    public void recevoirPointsDeVie(Map<String, Integer> pieceHP) {
        this.pieceHPFromServer = pieceHP;
        System.out.println("Points de vie configurés: " + pieceHPFromServer);
    }

    public void setJoueurId(int id){ this.joueurId = id; }
    public void setOutput(ObjectOutputStream out){ this.out = out; }
    public int getNbColonnes(){ return nbColonnes; }
    public int getNbLignes(){ return nbLignes; }
    public void setNbColonnes(int nbColonnes) { 
        this.nbColonnes = nbColonnes; 
        setPreferredSize(new Dimension(nbColonnes * tailleCase, nbLignes * tailleCase));
    }
    public int getTailleCase(){ return tailleCase; }

    public void setEtatDuJeu(Joueur j1, Joueur j2, Balle balle){
        this.joueur1 = j1;
        this.joueur2 = j2;
        this.balle = balle;
        
        // Mettre à jour les HP si configurés
        if (pieceHPFromServer != null && j1 != null && j2 != null) {
            mettreAJourHP(j1);
            mettreAJourHP(j2);
        }
        
        repaint();
    }
    
    private void mettreAJourHP(Joueur joueur) {
        for (Piece piece : joueur.getPieces()) {
            Integer hp = pieceHPFromServer.get(piece.getType());
            if (hp != null && hp != piece.getVies()) {
                piece.setVies(hp);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        // plateau
        for(int ligne=0; ligne<nbLignes; ligne++){
            for(int col=0; col<nbColonnes; col++){
                if((ligne+col)%2==0) g.setColor(new Color(240,217,181));
                else g.setColor(Color.WHITE);
                g.fillRect(col*tailleCase, ligne*tailleCase, tailleCase, tailleCase);
            }
        }

        // pièces joueur 1
        if(joueur1 != null){
            for(Piece p : joueur1.getPieces()){
                if(!p.estMort()) {
                    drawPiece(g, p);
                    drawPieceHP(g, p); // Nouvelle méthode pour afficher les HP
                }
            }
        }

        if(joueur2 != null){
            for(Piece p : joueur2.getPieces()){
                if(!p.estMort()) {
                    drawPiece(g, p);
                    drawPieceHP(g, p);
                }
            }
        }

        // barrières
        if(joueur1!=null){
            g.setColor(Color.BLACK);
            g.fillRect(joueur1.getBarriere().getX(), joueur1.getBarriere().getY(),
                    joueur1.getBarriere().getLargeur(), 10);
        }
        if(joueur2!=null){
            g.setColor(Color.BLACK);
            g.fillRect(joueur2.getBarriere().getX(), joueur2.getBarriere().getY(),
                    joueur2.getBarriere().getLargeur(), 10);
        }

        // balle
        if(balle != null){
            g.setColor(new Color(181, 136, 99));
            int rayon = 10;
            int xBalle = (int)balle.getX() - rayon;
            int yBalle = (int)balle.getY() - rayon;
            g.fillOval(xBalle, yBalle, 20, 20);
        }

        if (messageFin != null) {
            drawVictoryMessage(g);
        }
    }

    private void drawPiece(Graphics g, Piece p){
        Image img = imagesPieces.get(p.getType());
        if(img != null){
            g.drawImage(img, p.getX(), p.getY(), tailleCase, tailleCase, this);
        } else {
            g.setColor(Color.BLACK);
            g.fillOval(p.getX(), p.getY(), tailleCase, tailleCase);
        }
    }

    @Override
    public void keyPressed(KeyEvent e){
        try{
            if(joueur1 == null || joueur2 == null) {
                System.out.println("État du jeu non encore reçu du serveur");
                return;
            }

            Joueur moi;
            if(joueurId == 1) {
                moi = joueur1;
            } else if(joueurId == 2) {
                moi = joueur2;
            } else {
                System.out.println("ID joueur invalide: " + joueurId);
                return;
            }
            
            if(moi == null) {
                System.out.println("Joueur " + joueurId + " non trouvé");
                return;
            }
            
            if(moi.getBarriere() == null) {
                System.out.println("Barrière non initialisée pour joueur " + joueurId);
                return;
            }
            
            if(out == null) {
                System.out.println("Connexion non établie (out est null)");
                return;
            }
            
            // Calculer la nouvelle position
            int x = moi.getBarriere().getX();
            int step = 20; // Augmenté pour un déplacement plus visible
            
            if(e.getKeyCode() == KeyEvent.VK_LEFT) x -= step;
            if(e.getKeyCode() == KeyEvent.VK_RIGHT) x += step;
            
            // Limites
            if(x < 0) x = 0;
            int maxX = nbColonnes * tailleCase - moi.getBarriere().getLargeur();
            if(x > maxX) x = maxX;
            
            // Mettre à jour localement
            moi.getBarriere().setX(x);
            
            // Envoyer au serveur 
            System.out.println("Joueur " + joueurId + " envoie x=" + x);
            out.writeInt(x);
            out.flush(); 
            
            repaint();
            
        } catch(IOException ioEx) {
            System.err.println("Erreur d'envoi réseau: " + ioEx.getMessage());
            ioEx.printStackTrace();
        } catch(Exception ex){ 
            System.err.println("Erreur dans keyPressed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void drawPieceHP(Graphics g, Piece piece) {
        int x = piece.getX();
        int y = piece.getY();
        int hp = piece.getVies();
        
        // Position du texte (juste en dessous de la pièce)
        int textX = x;
        int textY = y + tailleCase; 
        
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.setColor(new Color(255, 255, 255, 200)); 
        g.fillRect(textX - 5, textY - 12, 20, 15);
        g.setColor(Color.BLACK);
        g.drawString("" + hp, textX, textY);
    }

    public void afficherMessageFin(String message) {
        this.messageFin = message;
        repaint(); // Redessine pour afficher le message
        
        // Option: Désactiver les inputs
        setEnabled(false);
        
        // Option: Fermer après 20 secondes
        Timer timer = new Timer(20000, e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
    private void drawVictoryMessage(Graphics g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        int cadreW = 400;
        int cadreH = 200;
        int cadreX = (getWidth() - cadreW) / 2;
        int cadreY = (getHeight() - cadreH) / 2;
        
        g.setColor(new Color(255, 215, 0, 220)); // Or transparent
        g.fillRoundRect(cadreX, cadreY, cadreW, cadreH, 20, 20);
        g.setColor(Color.BLACK);
        g.drawRoundRect(cadreX, cadreY, cadreW, cadreH, 20, 20);
        
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(Color.BLACK);
        String titre = "PARTIE TERMINÉE";
        int titreWidth = g.getFontMetrics().stringWidth(titre);
        g.drawString(titre, cadreX + (cadreW - titreWidth)/2, cadreY + 40);
        
        // Message
        g.setFont(new Font("Arial", Font.BOLD, 18));
        String[] lignes = messageFin.split("\n");
        int y = cadreY + 80;
        
        for (String ligne : lignes) {
            int ligneWidth = g.getFontMetrics().stringWidth(ligne);
            g.drawString(ligne, cadreX + (cadreW - ligneWidth)/2, y);
            y += 30;
        }
        
        // Instruction fermeture
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(Color.DARK_GRAY);
        String fermer = "Fermeture automatique dans 20 secondes...";
        int fermerWidth = g.getFontMetrics().stringWidth(fermer);
        g.drawString(fermer, cadreX + (cadreW - fermerWidth)/2, cadreY + cadreH - 20);
    }


    @Override public void keyReleased(KeyEvent e){}
    @Override public void keyTyped(KeyEvent e){}
}