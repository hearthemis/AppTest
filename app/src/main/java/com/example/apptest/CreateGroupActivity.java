package com.example.apptest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CreateGroupActivity extends AppCompatActivity implements ReseauListener {

    private EditText etGroupName;
    private Button btnCreateGroup, btnBack;
    private ClientUDP clientUdp;
    private String login;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        etGroupName = findViewById(R.id.etGroupName);
        btnCreateGroup = findViewById(R.id.btnCreateGroup);
        btnBack = findViewById(R.id.btnBack); // Initialisation

        login = getIntent().getStringExtra("login");

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        btnBack.setOnClickListener(v -> finish());

        btnCreateGroup.setOnClickListener(v -> {
            String groupName = etGroupName.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Veuillez donner un nom au groupe", Toast.LENGTH_SHORT).show();
                return;
            }
            if (login != null) {
                clientUdp.creerGroupe(login, groupName);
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

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            if ("GROUPE_CREE".equals(reponse)) {
                Toast.makeText(this, "Groupe '" + etGroupName.getText().toString().trim() + "' créé avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else if ("ERREUR".equals(reponse)) {
                String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
            }
        });
    }
}
