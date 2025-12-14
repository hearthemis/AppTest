package com.example.apptest;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;import androidx.appcompat.app.AppCompatActivity;

public class AddFriendActivity extends AppCompatActivity implements ReseauListener {

    private EditText etFriendUsername;
    private Button btnAddFriend, btnBack; // Ajout du bouton retour
    private ClientUDP clientUdp;
    private String login;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_friend);

        etFriendUsername = findViewById(R.id.etFriendUsername);
        btnAddFriend = findViewById(R.id.btnAddFriend);
        btnBack = findViewById(R.id.btnBack); // Initialisation

        login = getIntent().getStringExtra("login");

        clientUdp = ((MonApp) getApplication()).getClientUdp();
        clientUdp.setListener(this);

        // Logique du bouton retour
        btnBack.setOnClickListener(v -> {
            finish(); // Ferme l'activité actuelle et retourne à la précédente
        });

        btnAddFriend.setOnClickListener(v -> {
            String friendUsername = etFriendUsername.getText().toString().trim();
            if (friendUsername.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer un nom d'utilisateur", Toast.LENGTH_SHORT).show();
                return;
            }
            if (login != null) {
                clientUdp.demanderAmi(login, friendUsername);
            }
        });
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            if ("DEMANDE_ENVOYEE".equals(reponse)) {
                Toast.makeText(this, "Demande d'ami envoyée !", Toast.LENGTH_SHORT).show();
                finish();
            } else if ("ERREUR".equals(reponse)) {
                String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (clientUdp != null) {
            clientUdp.setListener(this);
        }
    }
}
