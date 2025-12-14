// Contenu du fichier D:/but_2/AppTest/app/src/main/java/com/example/apptest/MonApp.java

package com.example.apptest;

import android.app.Application;

public class MonApp extends Application {

    private ClientUDP clientUdp;
    private Thread clientThread; // Garder une référence au thread

    @Override
    public void onCreate() {
        super.onCreate();
        // Le client est créé une seule fois pour toute l'application
        clientUdp = new ClientUDP();
        // On démarre le thread d'écoute ici
        clientThread = new Thread(clientUdp);
        clientThread.start();
    }

    public ClientUDP getClientUdp() {
        // Si le thread est mort, on tente de le relancer
        if (clientThread == null || !clientThread.isAlive()) {
            clientUdp = new ClientUDP(); // Créer une nouvelle instance est plus sûr
            clientThread = new Thread(clientUdp);
            clientThread.start();
        }
        return clientUdp;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        // Nettoyer les ressources quand l'application se termine
        if (clientUdp != null) {
            clientUdp.arreter();
        }
    }
}
