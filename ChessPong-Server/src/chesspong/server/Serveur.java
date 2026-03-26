package chesspong.server;

import java.net.*;
import java.io.*;
import java.util.*;
import chesspong.model.*;

public class Serveur {

    public static int BALL_SPEED;
    public static int GAME_SPEED;
    public static int BOARD_HEIGHT;
    public static int BOARD_WIDTH;
    public static int CELL_SIZE;
    public static int MAX_PLAYERS;
    public static int PADDLE_SPEED;
    public static int PADDLE_WIDTH;
    public static String SERVER_ADDRESS;
    public static int SERVER_PORT;
    public static int WINNING_SCORE;

   public static void main(String[] args) throws Exception {
        EJBConfigManager configManager = new EJBConfigManager();
        configManager.afficherConfig();
        // Récupérer les paramètres de l'EJB
        int nbColonnesEJB = configManager.getBoardWidth();
        int nbLignesEJB = configManager.getBoardHeight();
        int tailleCase = configManager.getCellSize();
        
        // Charger la configuration HP actuelle depuis la base
        Map<String, Integer> pieceHP = configManager.getPieceHP();
        
        System.out.println("Configuration EJB: " + nbColonnesEJB + "x" + nbLignesEJB);
        System.out.println("HP actuels depuis base: " + pieceHP);
        
        // 2. Démarrer le serveur socket
        ServerSocket serveur = new ServerSocket(5000);
        System.out.println("Serveur lancé sur le port 5000");
        System.out.println("En attente de 2 joueurs...");

        // Attente des 2 joueurs
        Socket client1 = serveur.accept();
        System.out.println("✅ Joueur 1 connecté: " + client1.getInetAddress());
        
        Socket client2 = serveur.accept();
        System.out.println("✅ Joueur 2 connecté: " + client2.getInetAddress());

        // Initialiser les streams
        ObjectOutputStream out1 = new ObjectOutputStream(client1.getOutputStream());
        ObjectInputStream in1 = new ObjectInputStream(client1.getInputStream());
        ObjectOutputStream out2 = new ObjectOutputStream(client2.getOutputStream());
        ObjectInputStream in2 = new ObjectInputStream(client2.getInputStream());

        // Envoyer les IDs aux joueurs
        out1.writeInt(1); out1.flush();
        out2.writeInt(2); out2.flush();
        System.out.println("IDs envoyés aux joueurs");
        
        // 3. Attendre la configuration du joueur 1
        System.out.println("Attente configuration du joueur 1...");
        
        // 3a. Lire le nombre de colonnes
        // int nbColonnesClient = in1.readInt();
        // String valueColonne = String.valueOf(nbColonnesClient);
        // configManager.saveConf("nbrColonne", valueColonne);
        // System.out.println("Configuration reçue du client: " + nbColonnesClient + " colonnes");

        // 3c. Lire la configuration générale du jeu (comme pour les HP)
        System.out.println("Attente configuration jeu du joueur 1...");
        Map<String, String> gameConfig = null;

        try {
            Object configObj = in1.readObject();
            if (configObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, String> clientGameConfig = (Map<String, String>) configObj;
                System.out.println("Configuration jeu reçue du client: " + clientGameConfig.size() + " paramètres");
                
                // Charger la configuration par défaut
                Map<String, String> defaultGameConfig = loadDefaultGameConfig();
                
                // Fusionner avec les valeurs par défaut (le client peut ne pas envoyer tous les paramètres)
                Map<String, String> finalConfig = new HashMap<>(defaultGameConfig);
                finalConfig.putAll(clientGameConfig); // Les valeurs du client écrasent les valeurs par défaut
                
                // Valider les paramètres
                if (validateGameConfig(finalConfig)) {
                    gameConfig = finalConfig;
                    System.out.println("Configuration jeu appliquée:");
                    for (Map.Entry<String, String> entry : gameConfig.entrySet()) {
                        System.out.println("  " + entry.getKey() + " = " + entry.getValue());
                    }
                    
                    // Sauvegarder dans la base si nécessaire
                    configManager.saveGameConfiguration(gameConfig);
                    tailleCase = CELL_SIZE;
                } else {
                    System.out.println("Configuration jeu invalide, utilisation des valeurs par défaut");
                    gameConfig = defaultGameConfig;
                }
            } else {
                System.out.println("Aucune configuration jeu valide reçue, utilisation des valeurs par défaut");
                gameConfig = loadDefaultGameConfig();
            }
        } catch (Exception e) {
            System.out.println("Erreur lors de la lecture de la configuration jeu: " + e.getMessage());
            System.out.println("Utilisation des valeurs par défaut");
            gameConfig = loadDefaultGameConfig();
        }
        
        // 3b. Lire la configuration HP du joueur 1 (AJOUT IMPORTANT)
            System.out.println("Attente configuration HP du joueur 1...");
            boolean nouvelleConfigHP = false;
            Map<String, Integer> clientPieceHP = new HashMap<>();
            
            try {
                Object hpObj = in1.readObject();
                if (hpObj instanceof Map) {
                    clientPieceHP = (Map<String, Integer>) hpObj;
                    System.out.println("Configuration HP reçue du client: " + clientPieceHP.size() + " entrées");
                    
                    // Vérifier si la configuration est différente de celle en base
                    if (!clientPieceHP.equals(pieceHP) && !clientPieceHP.isEmpty()) {
                        // Demander confirmation
                        nouvelleConfigHP = demanderUtilisationConfigHP(clientPieceHP, pieceHP);
                        
                        if (nouvelleConfigHP) {
                            // Sauvegarder la nouvelle configuration dans la base
                            System.out.println("Sauvegarde de la nouvelle configuration HP dans la base...");
                            configManager.savePieceHPConfiguration(clientPieceHP);
                            
                            // Mettre à jour les HP pour cette partie
                            pieceHP = clientPieceHP;
                            System.out.println("Nouvelle configuration HP appliquée: " + pieceHP.size() + " types");
                        } else {
                            System.out.println("Configuration HP client ignorée");
                        }
                    } else {
                        System.out.println("Configuration HP identique à celle en base, pas de changement nécessaire");
                    }
                } else {
                    System.out.println("Aucune configuration HP valide reçue du client");
                }
            } catch (Exception e) {
                System.out.println("Erreur lors de la lecture de la configuration HP: " + e.getMessage());
                System.out.println("Utilisation de la configuration HP existante");
            }
            
            // 4. Décision : utiliser la configuration du client ou de l'EJB ?
            int nbColonnesFinal = BOARD_WIDTH; // Tu peux choisir l'EJB si tu veux
            int nbLignesFinal = 8;   // Garder le plateau carré
            
            System.out.println("\n=== CONFIGURATION FINALE ===");
            System.out.println("Plateau: " + nbColonnesFinal + "x" + nbLignesFinal);
            System.out.println("Points de vie: " + pieceHP.size() + " types");
            
            // 5. Envoyer la configuration aux deux joueurs
            out1.writeInt(nbColonnesFinal); out1.flush();
            out2.writeInt(nbColonnesFinal); out2.flush();
            System.out.println("Configuration envoyée aux joueurs");
            
            // 6. Envoyer les points de vie aux deux joueurs
            out1.writeObject(pieceHP); out1.flush();
            out2.writeObject(pieceHP); out2.flush();
            System.out.println("Points de vie envoyés: " + pieceHP.size() + " types");

            // 7. Initialiser les joueurs AVEC LES HP DE LA CONFIGURATION
            // Note: Vous devrez adapter les méthodes initialiserJoueur1 et initialiserJoueur2
            // pour accepter Map<String, Integer> au lieu d'une structure différente
            Joueur joueur1 = initialiserJoueur1(nbColonnesFinal, nbLignesFinal, tailleCase, pieceHP);
            Joueur joueur2 = initialiserJoueur2(nbColonnesFinal, nbLignesFinal, tailleCase, pieceHP);
            Balle balle = initialiserBalle(nbColonnesFinal, nbLignesFinal, tailleCase);
        
        System.out.println("\nJoueurs initialisés avec configuration HP");
        
        // 8. Créer le gestionnaire de jeu
        GestionnaireJeu gestionnaire = new GestionnaireJeu(nbColonnesFinal, nbLignesFinal, tailleCase);
        
        System.out.println("\n🎲 PARTIE COMMENCÉE !");
        System.out.println("Plateau: " + nbColonnesFinal + "x" + nbLignesFinal);
        System.out.println("HP utilisés: " + pieceHP.size() + " types\n");

        // 9. Boucle principale du jeu
        boolean jeuEnCours = true;
        int tour = 0;
        
        while(jeuEnCours) {
            tour++;
            
            // 1. Lire les positions des barrières (non-bloquant)
            lirePositionsBarrieres(in1, in2, joueur1, joueur2);
            
            // 2. Gérer la logique du jeu
            gestionnaire.gererTour(joueur1, joueur2, balle);
            
            // 3. Envoyer l'état aux clients
            out1.reset(); 
            out1.writeObject(new EtatJeu(joueur1, joueur2, balle));
            out1.flush();
            
            out2.reset(); 
            out2.writeObject(new EtatJeu(joueur1, joueur2, balle));
            out2.flush();
            
            // 4. Vérifier conditions de fin
            if(joueur1.roiMort()) {
                System.out.println("\n🎉 FIN DE LA PARTIE !");
                System.out.println("🏆 VAINQUEUR: Joueur 2");
                System.out.println("💀 Le roi du Joueur 1 a été vaincu !");
                jeuEnCours = false;
                
                // Envoyer message de fin
                out1.writeObject("FIN_PARTIE:J2_GAGNE");
                out2.writeObject("FIN_PARTIE:J2_GAGNE");
                
            } else if(joueur2.roiMort()) {
                System.out.println("\n🎉 FIN DE LA PARTIE !");
                System.out.println("🏆 VAINQUEUR: Joueur 1");
                System.out.println("💀 Le roi du Joueur 2 a été vaincu !");
                jeuEnCours = false;
                
                    // Envoyer message de fin
                    out1.writeObject("FIN_PARTIE:J1_GAGNE");
                    out2.writeObject("FIN_PARTIE:J1_GAGNE");
            }
            
            // 5. Afficher statistiques occasionnellement
            if (tour % 100 == 0) {
                afficherStatistiques(joueur1, joueur2, tour);
            }
            
            // 6. Pause pour contrôler la vitesse
            Thread.sleep(30); // ~33 FPS
            
        } // fin while
        
        System.out.println("\nServeur arrêté.");
        serveur.close();
    }

/**
 * Demande au serveur s'il veut utiliser la configuration HP du client
 */
private static boolean demanderUtilisationConfigHP(Map<String, Integer> clientConfig, Map<String, Integer> baseConfig) {
    // Créer un message décrivant les changements
    StringBuilder message = new StringBuilder();
    message.append("Le joueur 1 a proposé une nouvelle configuration des points de vie:\n\n");
    
    boolean differences = false;
    
    // Vérifier les changements
    for (Map.Entry<String, Integer> entry : clientConfig.entrySet()) {
        String pieceKey = entry.getKey();
        int newHP = entry.getValue();
        Integer oldHP = baseConfig.get(pieceKey);
        
        if (oldHP == null) {
            message.append(String.format("• %s: NOUVEAU = %d\n", pieceKey, newHP));
            differences = true;
        } else if (oldHP != newHP) {
            message.append(String.format("• %s: %d → %d\n", pieceKey, oldHP, newHP));
            differences = true;
        }
    }
    
    // Vérifier les pièces supprimées
    for (String pieceKey : baseConfig.keySet()) {
        if (!clientConfig.containsKey(pieceKey)) {
            message.append(String.format("• %s: SUPPRIMÉ (était %d)\n", pieceKey, baseConfig.get(pieceKey)));
            differences = true;
        }
    }
    
    if (!differences) {
        message.append("(Aucun changement détecté)");
    }
    
    message.append("\nVoulez-vous utiliser cette configuration pour cette partie ?");
    message.append("\n(Elle sera aussi sauvegardée dans la base de données)");
    
    // Si pas de différences, utiliser directement
    if (!differences) {
        System.out.println("Configuration identique, pas de changement nécessaire");
        return false;
    }
    
    // Afficher la question dans la console du serveur
    System.out.println("\n" + message.toString());
    System.out.print("Utiliser la nouvelle configuration ? (O/N): ");
    
    // Version console simple
    try {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String response = reader.readLine().trim().toUpperCase();
        return response.equals("O") || response.equals("OUI") || response.equals("Y") || response.equals("YES");
    } catch (IOException e) {
        System.out.println("Erreur de lecture, utilisation de la configuration existante");
        return false;
    }
}
    
    /**
     * Lit les positions des barrières de façon non-bloquante
     */
    private static void lirePositionsBarrieres(ObjectInputStream in1, ObjectInputStream in2,
                                              Joueur joueur1, Joueur joueur2) {
        try {
            // Joueur 1
            if (in1.available() > 0) {
                int x = in1.readInt();
                joueur1.getBarriere().setX(x);
            }
            
            // Joueur 2
            if (in2.available() > 0) {
                int x = in2.readInt();
                joueur2.getBarriere().setX(x);
            }
        } catch (IOException e) {
            System.err.println("Erreur lecture barrières: " + e.getMessage());
        }
    }
    
    /**
     * Affiche les statistiques du jeu
     */
    private static void afficherStatistiques(Joueur joueur1, Joueur joueur2, int tour) {
        int piecesVivantes1 = compterPiecesVivantes(joueur1);
        int piecesVivantes2 = compterPiecesVivantes(joueur2);
        
        System.out.println("\n📊 Tour " + tour + ":");
        System.out.println("Joueur 1: " + piecesVivantes1 + " pièces vivantes");
        System.out.println("Joueur 2: " + piecesVivantes2 + " pièces vivantes");
    }
    
    private static int compterPiecesVivantes(Joueur joueur) {
        int count = 0;
        for (Piece piece : joueur.getPieces()) {
            if (!piece.estMort()) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Méthode d'initialisation du joueur 1 AVEC HP DE LA BDD
     */
    private static Joueur initialiserJoueur1(int nbColonnes, int nbLignes, int tailleCase, Map<String, Integer> pieceHP) {
        List<Piece> pieces = new ArrayList<>();
        int centreX = (nbColonnes/2) * tailleCase - tailleCase/2;
        
        // DEBUG: Afficher la configuration reçue
        System.out.println("\n=== DEBUG initialiserJoueur1 ===");
        System.out.println("Configuration HP reçue: " + pieceHP);
        
        // Pions - utiliser HP de la BDD (clés anglaises)
        for (int i = 0; i < nbColonnes; i++) {
            int hp = pieceHP.getOrDefault("PAWN", 1); // "PAWN" au lieu de "Pion"
            pieces.add(new Piece("Pion", i * tailleCase, tailleCase, hp));
            System.out.println("Pion créé avec HP = " + hp + " (clé: PAWN)");
        }
        
        // Pièces spéciales selon le nombre de colonnes
        if (nbColonnes == 2) {
            int roiHP = pieceHP.getOrDefault("KING", 1); // "KING" au lieu de "Roi"
            int reineHP = pieceHP.getOrDefault("QUEEN", 9); // "QUEEN" au lieu de "Reine"
            pieces.add(new Piece("Roi", 0, 0, roiHP));
            pieces.add(new Piece("Reine", tailleCase, 0, reineHP));
            System.out.println("Roi HP = " + roiHP + " (clé: KING)");
            System.out.println("Reine HP = " + reineHP + " (clé: QUEEN)");
            
        } else if (nbColonnes == 4) {
            int fouHP = pieceHP.getOrDefault("BISHOP", 3); // "BISHOP" au lieu de "Fou"
            int roiHP = pieceHP.getOrDefault("KING", 1);
            int reineHP = pieceHP.getOrDefault("QUEEN", 9);
            
            pieces.add(new Piece("Fou", 0, 0, fouHP));
            pieces.add(new Piece("Roi", tailleCase, 0, roiHP));
            pieces.add(new Piece("Reine", 2 * tailleCase, 0, reineHP));
            pieces.add(new Piece("Fou", 3 * tailleCase, 0, fouHP));
            
            System.out.println("Fou HP = " + fouHP + " (clé: BISHOP)");
            System.out.println("Roi HP = " + roiHP + " (clé: KING)");
            System.out.println("Reine HP = " + reineHP + " (clé: QUEEN)");
            
        } else if (nbColonnes == 6) {
            int cavalierHP = pieceHP.getOrDefault("KNIGHT", 3); // "KNIGHT" au lieu de "Cavalier"
            int fouHP = pieceHP.getOrDefault("BISHOP", 3);
            int roiHP = pieceHP.getOrDefault("KING", 1);
            int reineHP = pieceHP.getOrDefault("QUEEN", 9);
            
            pieces.add(new Piece("Cavalier", 0, 0, cavalierHP));
            pieces.add(new Piece("Fou", tailleCase, 0, fouHP));
            pieces.add(new Piece("Roi", 2 * tailleCase, 0, roiHP));
            pieces.add(new Piece("Reine", 3 * tailleCase, 0, reineHP));
            pieces.add(new Piece("Fou", 4 * tailleCase, 0, fouHP));
            pieces.add(new Piece("Cavalier", 5 * tailleCase, 0, cavalierHP));
            
            System.out.println("Cavalier HP = " + cavalierHP + " (clé: KNIGHT)");
            System.out.println("Fou HP = " + fouHP + " (clé: BISHOP)");
            System.out.println("Roi HP = " + roiHP + " (clé: KING)");
            System.out.println("Reine HP = " + reineHP + " (clé: QUEEN)");
            
        } else if (nbColonnes == 8) {
            int tourHP = pieceHP.getOrDefault("ROOK", 5); // "ROOK" au lieu de "Tour"
            int cavalierHP = pieceHP.getOrDefault("KNIGHT", 3);
            int fouHP = pieceHP.getOrDefault("BISHOP", 3);
            int roiHP = pieceHP.getOrDefault("KING", 1);
            int reineHP = pieceHP.getOrDefault("QUEEN", 9);
            
            pieces.add(new Piece("Tour", 0, 0, tourHP));
            pieces.add(new Piece("Cavalier", tailleCase, 0, cavalierHP));
            pieces.add(new Piece("Fou", 2 * tailleCase, 0, fouHP));
            pieces.add(new Piece("Roi", 3 * tailleCase, 0, roiHP));
            pieces.add(new Piece("Reine", 4 * tailleCase, 0, reineHP));
            pieces.add(new Piece("Fou", 5 * tailleCase, 0, fouHP));
            pieces.add(new Piece("Cavalier", 6 * tailleCase, 0, cavalierHP));
            pieces.add(new Piece("Tour", 7 * tailleCase, 0, tourHP));
            
            System.out.println("Tour HP = " + tourHP + " (clé: ROOK)");
            System.out.println("Cavalier HP = " + cavalierHP + " (clé: KNIGHT)");
            System.out.println("Fou HP = " + fouHP + " (clé: BISHOP)");
            System.out.println("Roi HP = " + roiHP + " (clé: KING)");
            System.out.println("Reine HP = " + reineHP + " (clé: QUEEN)");
            
        } else {
            // Fallback
            int roiHP = pieceHP.getOrDefault("KING", 1);
            int reineHP = pieceHP.getOrDefault("QUEEN", 9);
            pieces.add(new Piece("Roi", 0, 0, roiHP));
            pieces.add(new Piece("Reine", tailleCase, 0, reineHP));
        }
        
        System.out.println("=== FIN DEBUG ===\n");
        
        Barriere barriere = new Barriere(centreX, (tailleCase * 3 ), tailleCase);
        return new Joueur("Joueur 1", pieces, barriere);
    }
        
    /**
     * Méthode d'initialisation du joueur 2 AVEC HP DE LA BDD
     */
private static Joueur initialiserJoueur2(int nbColonnes, int nbLignes, int tailleCase, Map<String, Integer> pieceHP) {
    List<Piece> pieces = new ArrayList<>();
    int centreX = (nbColonnes/2) * tailleCase - tailleCase/2;
    
    System.out.println("\n=== DEBUG initialiserJoueur2 (NOIR) ===");
    
    // Pions NOIRS - dernière ligne
    int yPions = (nbLignes-2) * tailleCase;
    for (int i = 0; i < nbColonnes; i++) {
        int hp = pieceHP.getOrDefault("PAWN_B", 1);
        pieces.add(new Piece("Pion", i * tailleCase, yPions, hp));
        System.out.println("Pion Noir à (" + i * tailleCase + ", " + yPions + ") HP = " + hp);
    }
    
    // Pièces spéciales - avant-dernière ligne
    int yPieces = (nbLignes-1) * tailleCase;
    
    if (nbColonnes == 2) {
        int roiHP = pieceHP.getOrDefault("KING_B", 1);
        int reineHP = pieceHP.getOrDefault("QUEEN_B", 9);
        pieces.add(new Piece("Roi", 0, yPieces, roiHP));
        pieces.add(new Piece("Reine", tailleCase, yPieces, reineHP));
        System.out.println("Roi Noir à (0, " + yPieces + ") HP = " + roiHP);
        System.out.println("Reine Noir à (" + tailleCase + ", " + yPieces + ") HP = " + reineHP);
        
    } else if (nbColonnes == 4) {
        int fouHP = pieceHP.getOrDefault("BISHOP_B", 3);
        int roiHP = pieceHP.getOrDefault("KING_B", 1);
        int reineHP = pieceHP.getOrDefault("QUEEN_B", 9);
        
        pieces.add(new Piece("Fou", 0, yPieces, fouHP));
        pieces.add(new Piece("Roi", tailleCase, yPieces, roiHP));
        pieces.add(new Piece("Reine", 2 * tailleCase, yPieces, reineHP));
        pieces.add(new Piece("Fou", 3 * tailleCase, yPieces, fouHP));
        
        System.out.println("Fou Noir à (0, " + yPieces + ") HP = " + fouHP);
        System.out.println("Roi Noir à (" + tailleCase + ", " + yPieces + ") HP = " + roiHP);
        System.out.println("Reine Noir à (" + 2*tailleCase + ", " + yPieces + ") HP = " + reineHP);
        System.out.println("Fou Noir à (" + 3*tailleCase + ", " + yPieces + ") HP = " + fouHP);
        
    } else if (nbColonnes == 6) {
        int cavalierHP = pieceHP.getOrDefault("KNIGHT_B", 3);
        int fouHP = pieceHP.getOrDefault("BISHOP_B", 3);
        int roiHP = pieceHP.getOrDefault("KING_B", 1);
        int reineHP = pieceHP.getOrDefault("QUEEN_B", 9);  // Corrigé: QUEEN_B (pas QUEEN)
        
        pieces.add(new Piece("Cavalier", 0, yPieces, cavalierHP));
        pieces.add(new Piece("Fou", tailleCase, yPieces, fouHP));
        pieces.add(new Piece("Roi", 2 * tailleCase, yPieces, roiHP));
        pieces.add(new Piece("Reine", 3 * tailleCase, yPieces, reineHP));
        pieces.add(new Piece("Fou", 4 * tailleCase, yPieces, fouHP));
        pieces.add(new Piece("Cavalier", 5 * tailleCase, yPieces, cavalierHP));
        
        System.out.println("Cavalier Noir à (0, " + yPieces + ") HP = " + cavalierHP);
        System.out.println("Fou Noir à (" + tailleCase + ", " + yPieces + ") HP = " + fouHP);
        System.out.println("Roi Noir à (" + 2*tailleCase + ", " + yPieces + ") HP = " + roiHP);
        System.out.println("Reine Noir à (" + 3*tailleCase + ", " + yPieces + ") HP = " + reineHP);
        System.out.println("Fou Noir à (" + 4*tailleCase + ", " + yPieces + ") HP = " + fouHP);
        System.out.println("Cavalier Noir à (" + 5*tailleCase + ", " + yPieces + ") HP = " + cavalierHP);
        
    } else if (nbColonnes == 8) {
        int tourHP = pieceHP.getOrDefault("ROOK_B", 5);
        int cavalierHP = pieceHP.getOrDefault("KNIGHT_B", 3);
        int fouHP = pieceHP.getOrDefault("BISHOP_B", 3);
        int roiHP = pieceHP.getOrDefault("KING_B", 1);
        int reineHP = pieceHP.getOrDefault("QUEEN_B", 9);
        
        pieces.add(new Piece("Tour", 0, yPieces, tourHP));
        pieces.add(new Piece("Cavalier", tailleCase, yPieces, cavalierHP));
        pieces.add(new Piece("Fou", 2 * tailleCase, yPieces, fouHP));
        pieces.add(new Piece("Roi", 3 * tailleCase, yPieces, roiHP));
        pieces.add(new Piece("Reine", 4 * tailleCase, yPieces, reineHP));
        pieces.add(new Piece("Fou", 5 * tailleCase, yPieces, fouHP));
        pieces.add(new Piece("Cavalier", 6 * tailleCase, yPieces, cavalierHP));
        pieces.add(new Piece("Tour", 7 * tailleCase, yPieces, tourHP));
        
        System.out.println("Tour Noir à (0, " + yPieces + ") HP = " + tourHP);
        System.out.println("Cavalier Noir à (" + tailleCase + ", " + yPieces + ") HP = " + cavalierHP);
        System.out.println("Fou Noir à (" + 2*tailleCase + ", " + yPieces + ") HP = " + fouHP);
        System.out.println("Roi Noir à (" + 3*tailleCase + ", " + yPieces + ") HP = " + roiHP);
        System.out.println("Reine Noir à (" + 4*tailleCase + ", " + yPieces + ") HP = " + reineHP);
        System.out.println("Fou Noir à (" + 5*tailleCase + ", " + yPieces + ") HP = " + fouHP);
        System.out.println("Cavalier Noir à (" + 6*tailleCase + ", " + yPieces + ") HP = " + cavalierHP);
        System.out.println("Tour Noir à (" + 7*tailleCase + ", " + yPieces + ") HP = " + tourHP);
        
    } else {
        // Fallback
        int roiHP = pieceHP.getOrDefault("KING_B", 1);
        int reineHP = pieceHP.getOrDefault("QUEEN_B", 9);
        pieces.add(new Piece("Roi", 0, yPieces, roiHP));
        pieces.add(new Piece("Reine", tailleCase, yPieces, reineHP));
    }
    
    System.out.println("=== FIN DEBUG ===\n");
    
    // Barrière du joueur 2 (noir) - position ajustée
    int barriereY = (nbLignes-3) * tailleCase;
    Barriere barriere = new Barriere(centreX, barriereY, tailleCase);
    System.out.println("Barrière Joueur 2 à Y = " + barriereY);
    
    return new Joueur("Joueur 2", pieces, barriere);
}
    
    /**
     * Méthode d'initialisation de la balle
     */
    private static Balle initialiserBalle(int nbColonnes, int nbLignes, int tailleCase) {
        int centreX = (nbColonnes/2) * tailleCase - tailleCase/2;
        int centreY = (nbLignes/2) * tailleCase;
        return new Balle(centreX, centreY, BALL_SPEED, BALL_SPEED);
    }
    private static Map<String, String> loadDefaultGameConfig() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("BOARD_WIDTH", "8");
        defaults.put("BOARD_HEIGHT", "8");
        defaults.put("CELL_SIZE", "50");
        defaults.put("BALL_SPEED", "5");
        defaults.put("PADDLE_WIDTH", "100");
        defaults.put("PADDLE_SPEED", "20");
        defaults.put("WINNING_SCORE", "10");
        defaults.put("SERVER_PORT", "5000");
        defaults.put("GAME_SPEED", "60");
        defaults.put("MAX_PLAYERS", "2");
        return defaults;
    }

    private static boolean validateGameConfig(Map<String, String> config) {
        try {
            // Valider que les valeurs numériques sont correctes
            int boardWidth = Integer.parseInt(config.get("BOARD_WIDTH"));
            int boardHeight = Integer.parseInt(config.get("BOARD_HEIGHT"));
            int cellSize = Integer.parseInt(config.get("CELL_SIZE"));
            int maxPlayers = Integer.parseInt(config.get("MAX_PLAYERS"));
            
            // Validations simples
            if (boardHeight < 4 || boardHeight > 20) return false;
            if (cellSize < 20 || cellSize > 100) return false;
            if (maxPlayers < 1 || maxPlayers > 4) return false;
            recupererGameConfig(config);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
}
    private static boolean recupererGameConfig(Map<String, String> config)
    {
        try{
            BALL_SPEED = Integer.parseInt(config.get("BALL_SPEED"));
            BOARD_HEIGHT = Integer.parseInt(config.get("BOARD_HEIGHT"));
            BOARD_WIDTH = Integer.parseInt(config.get("BOARD_WIDTH"));
            CELL_SIZE = Integer.parseInt(config.get("CELL_SIZE"));
            GAME_SPEED = Integer.parseInt(config.get("GAME_SPEED"));
            MAX_PLAYERS = Integer.parseInt(config.get("MAX_PLAYERS"));
            PADDLE_SPEED = Integer.parseInt(config.get("PADDLE_SPEED"));
            PADDLE_WIDTH = Integer.parseInt(config.get("PADDLE_WIDTH"));
            SERVER_ADDRESS = String.valueOf(config.get("SERVER_ADDRESS"));
            SERVER_PORT = Integer.parseInt(config.get("SERVER_PORT"));
            WINNING_SCORE = Integer.parseInt(config.get("WINNING_SCORE"));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }
}