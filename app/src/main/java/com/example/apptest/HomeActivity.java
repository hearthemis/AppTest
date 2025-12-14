package com.example.apptest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apptest.ProfileActivity;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnGestionProfil, btnGestionAmis, btnGestionGroupe, btnFriendRequests;
    private String username; // Variable de classe pour stocker le nom d'utilisateur

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnGestionProfil = findViewById(R.id.btnGestionProfil);
        btnGestionAmis = findViewById(R.id.btnGestionAmis);
        btnGestionGroupe = findViewById(R.id.btnGestionGroupe);
        btnFriendRequests = findViewById(R.id.btnFriendRequests);

        // --- CORRECTION ---
        // 1. Récupérer l'intent qui a démarré cette activité
        Intent intent = getIntent();
        // 2. Extraire le nom d'utilisateur et le stocker dans notre variable de classe
        if (intent != null) {
            username = intent.getStringExtra("username");
        }
        // --- FIN CORRECTION ---

        tvWelcome.setText("Bienvenu, " + username);

        btnGestionProfil.setOnClickListener(v -> {
            // Créer un nouvel intent pour aller vers ProfileActivity
            Intent profileIntent = new Intent(HomeActivity.this, ProfileActivity.class);
            // 3. Utiliser la variable de classe (qui contient maintenant la bonne valeur)
            // et la passer avec la clé "login" que ProfileActivity attend.
            profileIntent.putExtra("login", username);
            startActivity(profileIntent);
        });
        btnGestionAmis.setOnClickListener(v -> {
            // Créer un nouvel intent pour aller vers ProfileActivity
            Intent profileIntent = new Intent(HomeActivity.this, FriendsActivity.class);
            // 3. Utiliser la variable de classe (qui contient maintenant la bonne valeur)
            // et la passer avec la clé "login" que ProfileActivity attend.
            profileIntent.putExtra("login", username);
            startActivity(profileIntent);
        });
        btnGestionGroupe.setOnClickListener(v -> {
            // Créer un nouvel intent pour aller vers ProfileActivity
            Intent profileIntent = new Intent(HomeActivity.this, GroupsActivity.class);
            // 3. Utiliser la variable de classe (qui contient maintenant la bonne valeur)
            // et la passer avec la clé "login" que ProfileActivity attend.
            profileIntent.putExtra("login", username);
            startActivity(profileIntent);
        });

        btnFriendRequests.setOnClickListener(v -> {
            Intent requestsIntent = new Intent(HomeActivity.this, FriendRequestsActivity.class);
            requestsIntent.putExtra("login", username);
            startActivity(requestsIntent);
        });
    }
}
