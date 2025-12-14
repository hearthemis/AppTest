package com.example.apptest;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

// --- MISE À JOUR DE L'IMPLÉMENTATION ---
public class FriendsActivity extends AppCompatActivity implements ReseauListener, FriendAdapter.OnFriendClickListener {

    private Button btnRetour;
    private RecyclerView rvFriendsList;
    private TextView tvNoFriends;

    private ClientUDP clientUdp;
    private String login;
    private FriendAdapter adapter;
    private List<String> friends = new ArrayList<>();
    private FloatingActionButton fabAddFriend;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends);

        login = getIntent().getStringExtra("login");

        btnRetour = findViewById(R.id.btnRetour);
        rvFriendsList = findViewById(R.id.rvFriendsList);
        tvNoFriends = findViewById(R.id.tvNoFriends);
        fabAddFriend = findViewById(R.id.fabAddFriend);

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        rvFriendsList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FriendAdapter(friends, this);
        rvFriendsList.setAdapter(adapter);

        btnRetour.setOnClickListener(v -> finish());
        tvNoFriends.setOnClickListener(v -> goToAddFriendActivity());
        fabAddFriend.setOnClickListener(v -> goToAddFriendActivity());
    }

    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        if (login != null) {
            clientUdp.recupererAmis(login);
        }
    }

    private void goToAddFriendActivity() {
        Intent intent = new Intent(this, AddFriendActivity.class);
        intent.putExtra("login", login);
        startActivity(intent);
    }

    // --- NOUVELLE MÉTHODE POUR LANCER LE CHAT ---
//    private void goToChatActivity(String friendName) {
//        // NOTE: ChatActivity n'existe pas encore, nous préparons le terrain.
//        // Intent intent = new Intent(this, ChatActivity.class);
//        // intent.putExtra("login", login);
//        // intent.putExtra("friendName", friendName);
//        // startActivity(intent);
//
//        // En attendant, on affiche un Toast pour vérifier que ça marche
//        Toast.makeText(this, "Ouvrir le chat avec " + friendName, Toast.LENGTH_SHORT).show();
//    }

    private void showDeleteConfirmationDialog(String friendName) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer un ami")
                .setMessage("Êtes-vous sûr de vouloir supprimer " + friendName + " de votre liste d'amis ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    if (login != null) {
                        clientUdp.supprimerAmi(login, friendName);
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }

    // Dans FriendsActivity.java

    private void goToChatActivity(String friendName) {
        // Le code est maintenant décommenté
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("login", login);
        intent.putExtra("friendName", friendName);
        startActivity(intent);
    }


    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            switch (reponse) {
                case "LISTE_AMIS":
                    friends.clear();
                    if (parts.length > 2 && !parts[2].trim().equals("AUCUN")) {
                        String[] friendArray = parts[2].trim().split(";");
                        friends.addAll(Arrays.asList(friendArray));
                    }
                    updateUI();
                    break;
                case "AMI_SUPPRIME":
                    Toast.makeText(this, "Ami supprimé.", Toast.LENGTH_SHORT).show();
                    clientUdp.recupererAmis(login);
                    break;
                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                    Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void updateUI() {
        if (friends.isEmpty()) {
            rvFriendsList.setVisibility(View.GONE);
            tvNoFriends.setVisibility(View.VISIBLE);
        } else {
            rvFriendsList.setVisibility(View.VISIBLE);
            tvNoFriends.setVisibility(View.GONE);
            adapter.notifyDataSetChanged();
        }
    }

    // --- IMPLÉMENTATION DES MÉTHODES DE L'INTERFACE ---
    @Override
    public void onDeleteClick(String friendName) {
        showDeleteConfirmationDialog(friendName);
    }

    @Override
    public void onMessageClick(String friendName) {
        goToChatActivity(friendName);
    }
}
