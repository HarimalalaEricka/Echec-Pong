package chesspong.client;

import java.net.*;
import java.io.*;
import chesspong.model.*;
import javax.swing.*;
import java.util.*;
import java.awt.*;

public class Client {

    public static void main(String[] args) throws Exception{
        Map<String, String> gameConfig = new HashMap<>();
        gameConfig = demanderConfigurationJeu();
        String SERVER_ADDRESS = String.valueOf(gameConfig.get("SERVER_ADDRESS"));
        int SERVER_PORT = Integer.parseInt(gameConfig.get("SERVER_PORT"));
        Socket socket = new Socket(SERVER_ADDRESS,SERVER_PORT);

        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        int joueurId = in.readInt();
        System.out.println("Étape 1: joueurId = " + joueurId);

        Map<String, Integer> pieceHPConfig = new HashMap<>();
        
        if (joueurId == 1) {
            // int nbColonnes = demanderNbColonnes();
            // out.writeInt(nbColonnes);
            // out.flush();
            // System.out.println("Configuration envoyée = " + nbColonnes);
            
            pieceHPConfig = demanderConfigurationHP();
            
            // DEBUG: Vérifier le format des clés
            System.out.println("DEBUG - Format des clés dans pieceHPConfig:");
            for (String key : pieceHPConfig.keySet()) {
                System.out.println("  Clé: '" + key + "' -> Valeur: " + pieceHPConfig.get(key));
                // Vérifier si la clé correspond au format PIECE_ID attendu
                if (!key.matches("^(PAWN|ROOK|KNIGHT|BISHOP|QUEEN|KING)(_B)?$")) {
                    System.out.println("  ATTENTION: Clé au mauvais format! Devrait être PAWN, PAWN_B, etc.");
                }
            }
            
            // out.writeObject(pieceHPConfig);
            out.writeObject(gameConfig);
            out.flush();
            out.writeObject(pieceHPConfig);
            out.flush();
            System.out.println("Étape 3b: Configuration HP envoyée (" + pieceHPConfig.size() + " pièces)");
        }
        
        System.out.println("Étape 4: Attente nbColonnesJeu...");
        int nbColonnesJeu = in.readInt();
        System.out.println("Étape 5: nbColonnesJeu reçu = " + nbColonnesJeu);
        
        //points de vie du serveur
        System.out.println("Étape 6: Attente points de vie...");
        try {
            Object hpObj = in.readObject();
            if (hpObj instanceof Map) {
                Map<String, Integer> pieceHP = (Map<String, Integer>) hpObj;
                System.out.println("Points de vie reçus: " + pieceHP);
            } else {
                System.out.println("Pas de points de vie reçus");
            }
        } catch (Exception e) {
            System.out.println("Erreur lecture points de vie: " + e.getMessage());
        }

        InterfaceGraphique panel = new InterfaceGraphique();
        panel.setJoueurId(joueurId);
        panel.setOutput(out);
        panel.setNbColonnes(nbColonnesJeu);  

        JFrame frame = new JFrame("ChessPong Joueur " + joueurId);
        frame.add(panel);
        int nbLignesAffichage = 8;
        int largeur = panel.getNbColonnes() * panel.getTailleCase() + 15;
        int hauteur = nbLignesAffichage * panel.getTailleCase() + 50;
        frame.setSize(largeur, hauteur);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // Thread pour recevoir état du jeu depuis serveur
        new Thread(()->{
            try{
                while(true){
                    Object obj = in.readObject();
                    System.out.println("DEBUG - Type reçu: " + obj.getClass().getName());
                    
                    if (obj instanceof EtatJeu) {
                        EtatJeu etat = (EtatJeu) obj;
                        panel.setEtatDuJeu(etat.getJoueur1(), etat.getJoueur2(), etat.getBalle());
                    } else if (obj instanceof String) {
                        String message = (String) obj;
                        System.out.println("Message serveur: " + message);
                        
                        if (message.startsWith("FIN_PARTIE")) {
                            System.out.println("Partie terminée !");
                            
                            // Déterminer le gagnant
                            String messageVictoire;
                            if (message.contains("J1_GAGNE")) {
                                messageVictoire = "🏆 Joueur 1 a gagné !\nLe roi du Joueur 2 est tombé !";
                            } else if (message.contains("J2_GAGNE")) {
                                messageVictoire = "🏆 Joueur 2 a gagné !\nLe roi du Joueur 1 est tombé !";
                            } else {
                                messageVictoire = "Partie terminée !";
                            }
                            
                            panel.afficherMessageFin(messageVictoire);
                            Thread.sleep(20000);
                            SwingUtilities.invokeLater(() -> {
                                JFrame frame2 = (JFrame) SwingUtilities.getWindowAncestor(panel);
                                if (frame2 != null) {
                                    frame2.dispose();
                                }
                            });
                            break;
                        }
                    } else {
                        System.out.println("Type inattendu: " + obj.getClass());
                    }
                }
            } catch (EOFException e) {
                System.out.println("Serveur déconnecté");
            } catch (SocketException e) {
                System.out.println("Connexion perdue");
            } catch(Exception e){ 
                System.out.println("Erreur réception: " + e.getMessage());
                e.printStackTrace(); 
            }
        }).start();
    }
    
    private static int demanderNbColonnes() {
        String[] options = {"2", "4", "6", "8"};
        
        // Créer une fenêtre parent invisible mais au premier plan
        JFrame parentFrame = new JFrame();
        parentFrame.setAlwaysOnTop(true); // Toujours au premier plan
        parentFrame.setUndecorated(true); // Pas de bordure
        parentFrame.setSize(1, 1); // Taille minimale
        parentFrame.setLocationRelativeTo(null); // Centré
        parentFrame.setVisible(true);
        
        String choix = (String) JOptionPane.showInputDialog(
            parentFrame, // Utiliser notre fenêtre parent
            "Choisissez le nombre de colonnes:",
            "Configuration du jeu",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            "8"
        );
        
        parentFrame.dispose(); // Fermer la fenêtre parent
        return choix != null ? Integer.parseInt(choix) : 8;
    }
    
    protected static Map<String, Integer> demanderConfigurationHP() {
        Map<String, Integer> hpConfig = new HashMap<>();
        
        // Configuration par défaut au format PIECE_ID (pour piece_hp)
        Map<String, Integer> defaults = new HashMap<>();
        defaults.put("PAWN", 1);        // Pion blanc
        defaults.put("PAWN_B", 1);      // Pion noir
        defaults.put("ROOK", 5);        // Tour blanc
        defaults.put("ROOK_B", 5);      // Tour noir
        defaults.put("KNIGHT", 3);      // Cavalier blanc
        defaults.put("KNIGHT_B", 3);    // Cavalier noir
        defaults.put("BISHOP", 3);      // Fou blanc
        defaults.put("BISHOP_B", 3);    // Fou noir
        defaults.put("QUEEN", 9);       // Reine blanc
        defaults.put("QUEEN_B", 9);     // Reine noir
        defaults.put("KING", 1);        // Roi blanc
        defaults.put("KING_B", 1);      // Roi noir
        
        // Mappage pour l'affichage français
        Map<String, String> displayNames = new HashMap<>();
        displayNames.put("PAWN", "Pion (Blanc)");
        displayNames.put("PAWN_B", "Pion (Noir)");
        displayNames.put("ROOK", "Tour (Blanc)");
        displayNames.put("ROOK_B", "Tour (Noir)");
        displayNames.put("KNIGHT", "Cavalier (Blanc)");
        displayNames.put("KNIGHT_B", "Cavalier (Noir)");
        displayNames.put("BISHOP", "Fou (Blanc)");
        displayNames.put("BISHOP_B", "Fou (Noir)");
        displayNames.put("QUEEN", "Reine (Blanc)");
        displayNames.put("QUEEN_B", "Reine (Noir)");
        displayNames.put("KING", "Roi (Blanc)");
        displayNames.put("KING_B", "Roi (Noir)");
        
        // Mappage inverse pour retrouver la clé PIECE_ID depuis l'affichage
        Map<String, String> displayToKey = new HashMap<>();
        for (Map.Entry<String, String> entry : displayNames.entrySet()) {
            displayToKey.put(entry.getValue(), entry.getKey());
        }
        
        // Ordre d'affichage
        String[] displayOrder = {
            "Pion (Blanc)", "Pion (Noir)",
            "Tour (Blanc)", "Tour (Noir)",
            "Cavalier (Blanc)", "Cavalier (Noir)",
            "Fou (Blanc)", "Fou (Noir)",
            "Reine (Blanc)", "Reine (Noir)",
            "Roi (Blanc)", "Roi (Noir)"
        };
        
        // Créer une fenêtre de configuration
        JFrame configFrame = new JFrame("Configuration des Points de Vie");
        configFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        configFrame.setLayout(new BorderLayout());
        configFrame.setSize(600, 700);
        configFrame.setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new GridLayout(13, 3, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        Map<String, JSpinner> spinners = new HashMap<>();
        
        mainPanel.add(new JLabel("Pièce"));
        mainPanel.add(new JLabel("Points de Vie", SwingConstants.CENTER));
        mainPanel.add(new JLabel("Couleur", SwingConstants.CENTER));
        
        for (String displayName : displayOrder) {
            String pieceKey = displayToKey.get(displayName);
            
            // Extraire le nom et la couleur pour l'affichage
            String displayText = displayName;
            String colorText = displayName.contains("(Noir)") ? "NOIR" : "BLANC";
            
            JLabel label = new JLabel(displayText);
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(
                defaults.get(pieceKey).intValue(), // value
                1,     // minimum
                20,    // maximum
                1      // stepSize
            ));
            
            JLabel colorLabel = new JLabel(colorText, SwingConstants.CENTER);
            colorLabel.setOpaque(true);
            colorLabel.setBackground(colorText.equals("NOIR") ? Color.BLACK : Color.WHITE);
            colorLabel.setForeground(colorText.equals("NOIR") ? Color.WHITE : Color.BLACK);
            colorLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            
            mainPanel.add(label);
            mainPanel.add(spinner);
            mainPanel.add(colorLabel);
            spinners.put(pieceKey, spinner);  // Stocker avec la clé PIECE_ID
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Annuler (par défaut)");
        
        okButton.addActionListener(e -> {
            // Récupérer toutes les valeurs avec les clés PIECE_ID
            for (Map.Entry<String, JSpinner> entry : spinners.entrySet()) {
                String pieceKey = entry.getKey();  // PAWN, PAWN_B, etc.
                hpConfig.put(pieceKey, (Integer) entry.getValue().getValue());
            }
            configFrame.dispose();
        });
        
        cancelButton.addActionListener(e -> {
            // Utiliser les valeurs par défaut avec les clés PIECE_ID
            hpConfig.putAll(defaults);
            configFrame.dispose();
        });
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        configFrame.add(new JScrollPane(mainPanel), BorderLayout.CENTER);
        configFrame.add(buttonPanel, BorderLayout.SOUTH);
        
        // Demander à l'utilisateur s'il veut configurer
        int response = JOptionPane.showConfirmDialog(
            null,
            "Voulez-vous configurer les points de vie des pièces?",
            "Configuration HP",
            JOptionPane.YES_NO_OPTION
        );
        
        if (response == JOptionPane.YES_OPTION) {
            configFrame.setVisible(true);
            
            // Attendre que la fenêtre soit fermée
            while (configFrame.isVisible()) {
                try { Thread.sleep(100); } catch (InterruptedException e) {}
            }
        } else {
            hpConfig.putAll(defaults);
        }
        
        // Si aucune configuration n'a été faite, utiliser les valeurs par défaut
        if (hpConfig.isEmpty()) {
            hpConfig.putAll(defaults);
        }
        
        // DEBUG: Afficher ce qui va être envoyé
        System.out.println("\n=== CONFIGURATION HP À ENVOYER (format PIECE_ID) ===");
        for (Map.Entry<String, Integer> entry : hpConfig.entrySet()) {
            System.out.println("  " + entry.getKey() + " = " + entry.getValue());
        }
        System.out.println("=====================================================\n");
        
        return hpConfig;
    }

protected static Map<String, String> demanderConfigurationJeu() {
    Map<String, String> config = new HashMap<>();
    
    // Configuration par défaut complète
    Map<String, String> defaults = new HashMap<>();
    defaults.put("BOARD_WIDTH", "8");
    defaults.put("BOARD_HEIGHT", "8");
    defaults.put("CELL_SIZE", "50");
    defaults.put("BALL_SPEED", "3");
    defaults.put("PADDLE_WIDTH", "100");
    defaults.put("PADDLE_SPEED", "20");
    defaults.put("WINNING_SCORE", "10");
    defaults.put("SERVER_ADDRESS", "127.0.0.1");
    defaults.put("SERVER_PORT", "5000");
    defaults.put("GAME_SPEED", "60");
    defaults.put("MAX_PLAYERS", "2");
    
    // Liste des paramètres à configurer (les 5 spécifiés)
    Map<String, String> paramsAConfigurer = new LinkedHashMap<>();
    paramsAConfigurer.put("BOARD_WIDTH", "Largeur du plateau");
    paramsAConfigurer.put("BALL_SPEED", "Vitesse de la balle");
    paramsAConfigurer.put("SERVER_ADDRESS", "Adresse du serveur");
    paramsAConfigurer.put("SERVER_PORT", "Port du serveur");
    
    // Demander si l'utilisateur veut configurer
    JOptionPane optionPane = new JOptionPane(
        "Voulez-vous configurer les paramètres du jeu?\n" +
        "Configurable: Largeur plateau, Taille cellules, Vitesse balle, Adresse/Port serveur\n" +
        "(Si non, toutes les valeurs par défaut seront utilisées)",
        JOptionPane.QUESTION_MESSAGE,
        JOptionPane.YES_NO_OPTION
    );
    
    JDialog dialog = optionPane.createDialog("Configuration du Jeu");
    dialog.setAlwaysOnTop(true);
    dialog.setVisible(true);
    
    Object value = optionPane.getValue();
    if (value == null || (value instanceof Integer && (Integer)value != JOptionPane.YES_OPTION)) {
        System.out.println("Configuration jeu par défaut: " + defaults);
        return defaults;
    }
    
    // Créer le panel de configuration seulement pour les 5 paramètres
    JPanel panel = new JPanel(new GridLayout(paramsAConfigurer.size() + 1, 2, 5, 5));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
    Map<String, JTextField> textFields = new HashMap<>();
    
    // Ajouter les champs
    panel.add(new JLabel("Paramètre"));
    panel.add(new JLabel("Valeur"));
    
    for (Map.Entry<String, String> entry : paramsAConfigurer.entrySet()) {
        String key = entry.getKey();
        String label = entry.getValue();
        
        panel.add(new JLabel(label));
        JTextField field = new JTextField(10);
        field.setText(defaults.get(key)); // Valeur par défaut
        panel.add(field);
        textFields.put(key, field);
    }
    
    // Créer le dialog de configuration
    optionPane = new JOptionPane(
        panel,
        JOptionPane.PLAIN_MESSAGE,
        JOptionPane.OK_CANCEL_OPTION
    );
    
    dialog = optionPane.createDialog("Configuration des Paramètres du Jeu");
    dialog.setAlwaysOnTop(true);
    dialog.setVisible(true);
    
    value = optionPane.getValue();
    if (value != null && value instanceof Integer && (Integer)value == JOptionPane.OK_OPTION) {
        // 1. D'abord copier toutes les valeurs par défaut
        config.putAll(defaults);
        
        // 2. Mettre à jour seulement les 5 paramètres configurés
        for (Map.Entry<String, JTextField> entry : textFields.entrySet()) {
            String key = entry.getKey();
            String valueStr = entry.getValue().getText().trim();
            
            if (!valueStr.isEmpty()) {
                config.put(key, valueStr);
            }
            // Si vide, on garde la valeur par défaut déjà copiée
        }
        
        System.out.println("Configuration jeu saisie: " + config);
        return config;
    } else {
        // Annulé, retourner les valeurs par défaut
        System.out.println("Configuration annulée, utilisation des valeurs par défaut");
        return defaults;
    }
}
}