package com.example.apptest;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Implémentez ReseauListener pour écouter les réponses du serveur
public class LoginActivity extends AppCompatActivity implements ReseauListener {

    Button btnLogin;
    EditText etLoginUser, etLoginPasswd;
    TextView tvRegister;

    private ClientUDP clientUdp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // On récupère simplement le client. MonApp s'assure qu'il est actif.
        clientUdp = ((MonApp) getApplication()).getClientUdp();
        clientUdp.setListener(this);

        etLoginUser = findViewById(R.id.etLoginUser);
        etLoginPasswd = findViewById(R.id.etLoginPasswd);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> {
            String username = etLoginUser.getText().toString().trim();
            String password = etLoginPasswd.getText().toString().trim(); // Mot de passe non utilisé par ClientUDP pour l'instant

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            // Utiliser le client UDP pour tenter la connexion
            clientUdp.connexion(username, password);
        });

        tvRegister.setOnClickListener(v -> {
            // On retire temporairement le listener pour ne pas intercepter la réponse de RegisterActivity
            clientUdp.setListener(null);
            startActivity(new Intent(this, RegisterActivity.class));
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (clientUdp != null) {
            clientUdp.setListener(this); // <-- LoginActivity redevient le listener.
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (clientUdp != null) {
            // Optionnel mais recommandé : libérer le listener quand l'activité passe en arrière-plan
            // clientUdp.setListener(null);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        clientUdp.setListener(null); // Nettoyer le listener pour éviter les fuites mémoire
    }

    @Override
    public void surReceptionMessage(String message) {
        // Cette méthode sera appelée quand le serveur répond
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;

            String action = parts[1].trim();

            if ("OK_CONNEXION".equals(action)) {
                Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();

                // Lancer l'activité d'accueil APRES la confirmation du serveur
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class); // On lance HomeActivity
                intent.putExtra("username", etLoginUser.getText().toString());
                startActivity(intent);
                finish(); // Fermer l'activité de login

            } else if ("ERREUR".equals(action) || "INSCRIPTION_REFUS".equals(action)) {
                String raison = (parts.length > 2) ? parts[2].trim() : "Erreur de connexion";
                Toast.makeText(this, "Erreur: " + raison, Toast.LENGTH_LONG).show();
            }
        });
    }

}
