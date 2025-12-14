package com.example.apptest;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity implements ReseauListener{

    TextView tvUsername, tvUserPasswd;
    Button btnDelete, btnLogout, btnRetour;

    private ClientUDP clientUdp;
    private String login;
    private String password; // Variable pour stocker le mot de passe

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        tvUsername = findViewById(R.id.tvUsername);
        tvUserPasswd = findViewById(R.id.tvUserPasswd);
        btnDelete = findViewById(R.id.btnDelete);
        btnLogout = findViewById(R.id.btnLogout);
        btnRetour = findViewById(R.id.btnRetour);

        Intent intent = getIntent();
        login = intent.getStringExtra("login");

        if (login != null) {
            tvUsername.setText("Nom : " + login);
        }

        clientUdp = ((MonApp) getApplication()).getClientUdp();
        clientUdp.setListener(this);

        // **LA CORRECTION EST ICI**
        // On demande au serveur les informations du profil
        if (login != null) {
            clientUdp.recupererInfosProfil(login); // On utilise la nouvelle commande
        }

        btnRetour.setOnClickListener(v -> {
            finish();
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmationDialog();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Supprimer le profil")
                .setMessage("Êtes-vous sûr de vouloir supprimer votre profil ? Cette action est irréversible.")
                .setPositiveButton("Oui", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // On vérifie que le mot de passe a bien été récupéré avant d'envoyer la commande
                        if (login != null && password != null) {
                            clientUdp.supprimerCompte(login, password);
                        } else {
                            Toast.makeText(ProfileActivity.this, "Impossible de supprimer, mot de passe non disponible. Veuillez réessayer.", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void logout() {
        Toast.makeText(this, "Déconnexion...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) {
                Toast.makeText(ProfileActivity.this, "Réponse serveur invalide: " + message, Toast.LENGTH_SHORT).show();
                return;
            }

            String reponse = parts[1].trim();

            switch (reponse) {
                case "INFO_PROFIL":
                    // Réponse à notre demande d'infos
                    if (parts.length > 2) {
                        this.password = parts[2].trim(); // On stocke le mot de passe
                        tvUserPasswd.setText("Mot de passe : " + this.password);
                    }
                    break;

                case "COMPTE_SUPPRIME":
                    // Réponse à notre demande de suppression
                    Toast.makeText(ProfileActivity.this, "Le compte a été supprimé avec succès.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    break;

                case "ERREUR":
                    String errorMessage = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue.";
                    Toast.makeText(ProfileActivity.this, "Erreur serveur: " + errorMessage, Toast.LENGTH_LONG).show();
                    break;

                default:
                    // Gérer les autres messages que cette activité pourrait recevoir
                    Toast.makeText(ProfileActivity.this, "Reçu: " + message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
}
