package chesspong.ejb;

import jakarta.ejb.Stateless;

@Stateless
public class HistoriqueBean {

    public void enregistrerEvenement(String evenement) {
        // Code pour persister l'événement dans la base
        System.out.println("Événement: " + evenement);
    }
}
