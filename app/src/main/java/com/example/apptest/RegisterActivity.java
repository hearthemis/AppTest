package com.example.apptest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity implements ReseauListener {

    private EditText etRegisterUser, etRegisterPasswd;
    private Button btnRegister;
    private ClientUDP clientUdp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Récupérer le client UDP global et s'enregistrer comme listener
        clientUdp = ((MonApp) getApplication()).getClientUdp();
        // onResume de LoginActivity se chargera de remettre le listener
        // mais pour la réponse de l'inscription, on a besoin d'être le listener ici.
        clientUdp.setListener(this);

        etRegisterUser = findViewById(R.id.etRegisterUser);
        etRegisterPasswd = findViewById(R.id.etRegisterPasswd);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String username = etRegisterUser.getText().toString().trim();
            String password = etRegisterPasswd.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) { // Validation modifiée
                Toast.makeText(this, "Veuillez choisir un nom d'utilisateur et un mot de passe", Toast.LENGTH_SHORT).show();
                return;
            }
            // Appeler la méthode d'inscription du client UDP avec les deux paramètres
            clientUdp.inscription(username, password); // Correction ici
        });
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;

            String action = parts[1].trim();

            // Correction ici : le serveur répond "INSCRIPTION_OK"
            if ("INSCRIPTION_OK".equals(action)) {
                Toast.makeText(this, "Inscription réussie ! Vous pouvez maintenant vous connecter.", Toast.LENGTH_LONG).show();
                finish(); // Fermer l'activité d'inscription pour retourner au login
            } else if ("ERREUR".equals(action) || "INSCRIPTION_REFUS".equals(action)) {
                String raison = (parts.length > 2) ? parts[2].trim() : "Erreur lors de l'inscription";
                Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
            }
        });
    }
}
