package com.example.apptest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class JoinGroupActivity extends AppCompatActivity implements ReseauListener {

    private EditText etJoinGroupName;
    private Button btnJoinGroup, btnBack;
    private ClientUDP clientUdp;
    private String login;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_group);

        etJoinGroupName = findViewById(R.id.etJoinGroupName);
        btnJoinGroup = findViewById(R.id.btnJoinGroup);
        btnBack = findViewById(R.id.btnBack);
        login = getIntent().getStringExtra("login");

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        btnBack.setOnClickListener(v -> finish());

        btnJoinGroup.setOnClickListener(v -> {
            String groupName = etJoinGroupName.getText().toString().trim();
            if (groupName.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer le nom d'un groupe", Toast.LENGTH_SHORT).show();
                return;
            }
            if (login != null) {
                clientUdp.rejoindreGroupe(login, groupName);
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

            if ("GROUPE_REJOINT".equals(reponse)) {
                Toast.makeText(this, "Groupe '" + etJoinGroupName.getText().toString().trim() + "' rejoint avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else if ("ERREUR".equals(reponse)) {
                String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
            }
        });
    }
}
