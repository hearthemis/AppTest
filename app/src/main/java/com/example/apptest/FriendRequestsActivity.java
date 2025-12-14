package com.example.apptest;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FriendRequestsActivity extends AppCompatActivity implements ReseauListener, FriendRequestAdapter.OnRequestClickListener {

    private RecyclerView rvFriendRequests;
    private TextView tvNoRequests;
    private FriendRequestAdapter adapter;
    private Button btnBack; // Ajout du bouton

    private ClientUDP clientUdp;
    private String login;
    private List<String> requests = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_requests);

        login = getIntent().getStringExtra("login");
        setTitle("Demandes d'amis");

        rvFriendRequests = findViewById(R.id.rvFriendRequests);
        tvNoRequests = findViewById(R.id.tvNoRequests);
        btnBack = findViewById(R.id.btnBack); // Initialisation

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        rvFriendRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FriendRequestAdapter(requests, this);
        rvFriendRequests.setAdapter(adapter);

        // Logique du bouton retour
        btnBack.setOnClickListener(v -> finish());
    }

    // ... (le reste du fichier FriendRequestsActivity.java est inchangé)
    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        if (login != null) {
            clientUdp.listerDemandesAmi(login);
        }
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            switch (reponse) {
                case "LISTE_DEMANDES":
                    requests.clear();
                    if (parts.length > 2 && !parts[2].trim().equals("AUCUNE")) {
                        requests.addAll(Arrays.asList(parts[2].trim().split(";")));
                    }
                    updateUI();
                    break;

                case "DEMANDE_ACCEPTEE":
                    Toast.makeText(this, "Ami ajouté !", Toast.LENGTH_SHORT).show();
                    clientUdp.listerDemandesAmi(login);
                    break;

                case "DEMANDE_REFUSEE":
                    Toast.makeText(this, "Demande refusée.", Toast.LENGTH_SHORT).show();
                    clientUdp.listerDemandesAmi(login);
                    break;

                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                    Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void updateUI() {
        if (requests.isEmpty()) {
            rvFriendRequests.setVisibility(View.GONE);
            tvNoRequests.setVisibility(View.VISIBLE);
        } else {
            rvFriendRequests.setVisibility(View.VISIBLE);
            tvNoRequests.setVisibility(View.GONE);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onAcceptClick(String requesterName) {
        if (login != null) {
            clientUdp.accepterDemandeAmi(login, requesterName);
        }
    }

    @Override
    public void onRefuseClick(String requesterName) {
        if (login != null) {
            clientUdp.refuserDemandeAmi(login, requesterName);
        }
    }
}
