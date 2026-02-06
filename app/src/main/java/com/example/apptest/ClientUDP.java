// Contenu du fichier D:/but_2/AppTest/app/src/main/java/com/example/apptest/ClientUDP.java

package com.example.apptest;

import android.util.Log;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class ClientUDP implements Runnable {
    private static final String SERVER_IP = "10.194.23.83"; // Adresse du serveur
    private static final int PORT = 3333;

    private DatagramSocket socket;
    private ReseauListener listener;
    private boolean running = true;

    // Ce constructeur s'exécute immédiatement lors de la création de l'objet
    // et garantit que le socket est prêt avant toute autre opération.
    public ClientUDP() {
        try {
            // Initialisation du socket ici, une seule fois
            socket = new DatagramSocket();
        } catch (SocketException e) {
            // Si le socket ne peut pas être créé, renvoie erreur critique.
            // On logue l'erreur pour le débogage.
            Log.e("UDP", "CRITICAL: Failed to create DatagramSocket", e);
            e.printStackTrace();
        }
    }



    public void setListener(ReseauListener listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        // Le socket est déjà créé, donc on peut directement écouter.
        // On vérifie qu'il n'est pas null au cas où le constructeur aurait échoué.
        if (socket == null) {
            Log.e("UDP", "Socket is null, cannot start listening thread.");
            return;
        }

        try {
            byte[] buffer = new byte[4096];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (running) {
                socket.receive(packet);
                String msg = new String(packet.getData(), 0, packet.getLength());
                Log.d("UDP", "Reçu : " + msg);
                if (listener != null) listener.surReceptionMessage(msg);
            }
        } catch (Exception e) {
            // Si 'running' devient false, le socket.close() peut lancer une exception, c'est normal
            if (running) {
                e.printStackTrace();
            }
        }
    }

    // Ajout des cas de requête pour le serveur
    // 1. Inscription
    public void inscription(String login, String password) {
        envoyerMessage(login + ", INSCRIPTION, " + password);
    }

    // 2. Connexion
    public void connexion(String login, String password) {
        envoyerMessage(login + ", CONNEXION, " + password);
    }

    // 3. Envoyer un message (Chat)
    public void envoyerMessageSocial(String monLogin, String dest, String sujet, String corps) {
        envoyerMessage(monLogin + ", MESSAGE, " + dest + ", " + sujet + ", " + corps);
    }

    // 4. Ajouter un ami
    public void demanderAmi(String monLogin, String amiUsername) {
        envoyerMessage(monLogin + ", DEMANDE_AMI, " + amiUsername);
    }

    // 5. Polling (Rafraichir)
    public void rafraichirMessages(String monLogin) {
        envoyerMessage(monLogin + ", LECTURE");
    }

    // 6. Supprimer un compte
    public void supprimerCompte(String monLogin, String password) {
        envoyerMessage(monLogin + ", SUPPRESSION, " + password);
    }

    // 7. Récupération des infos du profil
    public void recupererInfosProfil(String monLogin) {
        envoyerMessage(monLogin + ", INFO_PROFIL");
    }

    // 8. Récupérer la liste d'amis
    public void recupererAmis(String monLogin) {
        envoyerMessage(monLogin + ", LISTE_AMIS");
    }

    // 9. Supprimer un ami
    public void supprimerAmi(String monLogin, String amiASupprimer) {
        envoyerMessage(monLogin + ", SUPPRIMER_AMI, " + amiASupprimer);
    }

    // Méthode envoyerMessageSocial modifiée
    public void envoyerMessageChat(String monLogin, String dest, String corps) {
        envoyerMessage(monLogin + ", MESSAGE," + dest + "," + corps);
    }

    // Méthode de récupération d'historique de chat
    public void recupererHistoriqueChat(String monLogin, String autreUtilisateur) {
        envoyerMessage(monLogin + ", HISTORIQUE_CHAT," + autreUtilisateur);
    }

    // Méthode pour lister les demandes d'ami
    public void listerDemandesAmi(String monLogin) {
        envoyerMessage(monLogin + ", LISTE_DEMANDES");
    }

    //Méthode pour accepter les demandes d'ami
    public void accepterDemandeAmi(String monLogin, String demandeur) {
        envoyerMessage(monLogin + ", ACCEPTER_AMI," + demandeur);
    }

    //Méthode de refus des demandes d'ami
    public void refuserDemandeAmi(String monLogin, String demandeur) {
        envoyerMessage(monLogin + ", REFUSER_AMI," + demandeur);
    }

    //Méthode pour rejoindre un groupe
    public void rejoindreGroupe(String login, String nomGroupe) {
        envoyerMessage(login + ",REJOINDRE_GROUPE," + nomGroupe);
    }

    //Méthode pour lister les groupes
    public void listerMesGroupes(String login) {
        envoyerMessage(login + ",LISTE_GROUPES");
    }

    //Méthode pour lister les membres d'un groupe
    public void listerMembresGroupe(String login, String nomGroupe) {
        envoyerMessage(login + ",LISTE_MEMBRES," + nomGroupe);
    }

    //Méthode pour quitter un groupe
    public void quitterGroupe(String login, String nomGroupe) {
        envoyerMessage(login + ",QUITTER_GROUPE," + nomGroupe);
    }

    //Méthode pour supprimer un groupe
    public void supprimerGroupe(String login, String nomGroupe) {
        envoyerMessage(login + ",SUPPRIMER_GROUPE," + nomGroupe);
    }

    //Méthode d'envoi de message à un groupe
    public void envoyerMessageGroupe(String login, String nomGroupe, String corps) {
        envoyerMessage(login + ",MESSAGE_GROUPE," + nomGroupe + "," + corps);
    }

    // Méthode pour créer un groupe
    public void creerGroupe(String login, String nomGroupe) {
        envoyerMessage(login + ",CREATION_GROUPE," + nomGroupe);
    }


    // Méthode interne d'envoi
    private void envoyerMessage(String msg) {
        new Thread(() -> {
            try {
                // Le socket est maintenant garanti d'être non-null ici (sauf erreur critique)
                if (socket != null && !socket.isClosed()) {
                    InetAddress address = InetAddress.getByName(SERVER_IP);
                    byte[] data = msg.getBytes();
                    DatagramPacket packet = new DatagramPacket(data, data.length, address, PORT);
                    socket.send(packet);
                    Log.d("UDP", "Envoyé : " + msg);
                } else {
                    Log.e("UDP", "Socket is null or closed, cannot send message: " + msg);
                }
            } catch (IOException e) { e.printStackTrace(); }
        }).start();
    }

    // Méthode pour nettoyer les ressources
    public void arreter() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
