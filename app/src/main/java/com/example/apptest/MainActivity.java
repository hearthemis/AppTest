package com.example.apptest;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

// MainActivity devient l'écouteur principal APRES la connexion
public class MainActivity extends AppCompatActivity implements ReseauListener {

    private ClientUDP client;
    private TextView tvLog;

    private Handler handler = new Handler();
    private String monLogin; // Sera récupéré depuis l'Intent
    private boolean estConnecte = true; // On arrive ici déjà connecté

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- PARTIE 2 : DÉMARRAGE MOTEUR (MODIFIÉE) ---
        // Récupérer le client UDP global et le nom d'utilisateur
        client = ((MonApp) getApplication()).getClientUdp();
        monLogin = getIntent().getStringExtra("username");

        // Définir cette activité comme le nouvel écouteur
        client.setListener(this);

        // --- PARTIE 1 : INTERFACE MOCHE (POUR TESTER) ---
        // Ce code est pour les tests, vous le remplacerez par votre interface.
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        tvLog = new TextView(this);
        tvLog.setText("--- CONSOLE (" + monLogin + ") ---\nConnecté !");
        tvLog.setTextSize(12);

        // Boutons de test (s'assurent que 'monLogin' est bien utilisé)
        Button btnMsg = new Button(this);
        btnMsg.setText("3. TEST ENVOI MSG (à Bob)");
        btnMsg.setOnClickListener(v -> client.envoyerMessageSocial(monLogin, "bob", "SujetTest", "Salut Bob !"));

        Button btnAmi = new Button(this);
        btnAmi.setText("4. TEST AJOUT AMI (Bob)");
        btnAmi.setOnClickListener(v -> client.demanderAmi(monLogin, "bob"));

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(btnMsg);
        container.addView(btnAmi);
        container.addView(tvLog);
        scroll.addView(container);
        setContentView(scroll);
        // --- FIN PARTIE INTERFACE MOCHE ---

        // Démarrer le Polling (rafraîchissement périodique des messages)
        handler.postDelayed(tacheDeFond, 5000);
    }

    // --- PARTIE 3 : LE CERVEAU (MODIFIÉE) ---
    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> traiterMessage(message));
    }

    private void traiterMessage(String message) {
        try {
            String[] parts = message.split(",", 5);
            if (parts.length < 2) return;

            String action = parts[1].trim();

            switch (action) {
                // Les cas INSCRIPTION et CONNEXION sont gérés par LoginActivity
                // On garde seulement la logique post-connexion

                case "MESSAGES":
                    String contenu = message.substring(message.indexOf("MESSAGES") + 8).trim();
                    if (contenu.startsWith("[")) contenu = contenu.substring(1, contenu.length()-1);

                    if (!contenu.isEmpty() && !contenu.equals("Aucuns nouveaux messages")) {
                        log("📬 Nouveaux messages : " + contenu, false);
                    } else {
                        log("📭 Rien de neuf.", false);
                    }
                    break;

                case "MSG_ENVOYE":
                    log("📨 Message parti avec succès.", true);
                    break;

                case "DEMANDE_AMI":
                    String demandeur = parts[2].trim();
                    log("🤝 " + demandeur + " veut être ami !", true);
                    break;

                case "AMI_AJOUTE":
                    log("👫 Ami ajouté !", true);
                    break;

                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2] : "Erreur inconnue";
                    log("❌ " + raison, false);
                    break;

                default:
                    log("??? Réponse brute : " + message, false);
            }
        } catch (Exception e) {
            log("⚠️ Erreur parsing : " + message, false);
        }
    }

    // Le reste de la classe (log, tacheDeFond, onDestroy) reste identique...

    private void log(String msg, boolean important) {
        tvLog.append("\n" + msg);
        if (important) tvLog.setTextColor(ContextCompat.getColor(this, android.R.color.holo_blue_dark));
        else tvLog.setTextColor(ContextCompat.getColor(this, android.R.color.black));
    }

    private Runnable tacheDeFond = new Runnable() {
        @Override
        public void run() {
            if (estConnecte) client.rafraichirMessages(monLogin);
            handler.postDelayed(this, 10000);
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tacheDeFond);
        if (client != null) {
            client.setListener(null);
        }
    }
}
