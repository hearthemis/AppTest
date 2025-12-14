package com.example.apptest;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChatActivity extends AppCompatActivity implements ReseauListener {

    private RecyclerView rvMessages;
    private EditText etChatMessage;
    private Button btnSendMessage, btnBack; // Ajout du bouton retour

    private ClientUDP clientUdp;
    private MessageAdapter adapter;
    private List<String> messages = new ArrayList<>();

    private String currentUserLogin;
    private String friendName;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Récupérer les informations passées par FriendsActivity
        currentUserLogin = getIntent().getStringExtra("login");
        friendName = getIntent().getStringExtra("friendName");

        // Changer le titre de l'activité
        setTitle("Chat avec " + friendName);

        rvMessages = findViewById(R.id.rvMessages);
        etChatMessage = findViewById(R.id.etChatMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnBack = findViewById(R.id.btnBack); // Initialisation

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        // Configurer le RecyclerView
        adapter = new MessageAdapter(messages, currentUserLogin);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);

        btnSendMessage.setOnClickListener(v -> sendMessage());

        // --- GESTION DU BOUTON RETOUR ---
        btnBack.setOnClickListener(v -> {
            finish(); // Ferme l'activité de chat et retourne à la page des amis
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        // Demander l'historique du chat au serveur
        if (currentUserLogin != null && friendName != null) {
            clientUdp.recupererHistoriqueChat(currentUserLogin, friendName);
        }
    }

    private void sendMessage() {
        String messageBody = etChatMessage.getText().toString().trim();
        if (messageBody.isEmpty()) {
            return;
        }

        if (currentUserLogin != null && friendName != null) {
            // Envoyer le message au serveur
            clientUdp.envoyerMessageChat(currentUserLogin, friendName, messageBody);

            // Ajouter le message à la liste localement pour un affichage instantané
            String formattedMessage = currentUserLogin + ": " + messageBody;
            messages.add(formattedMessage);
            adapter.notifyItemInserted(messages.size() - 1);
            rvMessages.scrollToPosition(messages.size() - 1);

            // Vider le champ de saisie
            etChatMessage.setText("");
        }
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            switch (reponse) {
                case "HISTORIQUE_CHAT":
                    messages.clear();
                    if (parts.length > 2 && !parts[2].trim().equals("AUCUN")) {
                        String[] historyArray = parts[2].trim().split(";");
                        messages.addAll(Arrays.asList(historyArray));
                    }
                    adapter.notifyDataSetChanged();
                    rvMessages.scrollToPosition(messages.size() - 1);
                    break;

                case "MSG_ENVOYE":
                    // Confirmation d'envoi, on pourrait l'utiliser pour afficher un "vu"
                    // Pour l'instant, on ne fait rien car le message est déjà affiché localement.
                    break;

                // Si on reçoit un nouveau message en temps réel
                case "MESSAGE": // Le serveur envoie "serveur,MESSAGE,expediteur: corps"
                    if(parts.length > 2){
                        String nouveauMessage = parts[2].trim();
                        // On vérifie que le message vient bien de l'ami avec qui on discute
                        if(nouveauMessage.startsWith(friendName + ":")){
                            messages.add(nouveauMessage);
                            adapter.notifyItemInserted(messages.size() - 1);
                            rvMessages.scrollToPosition(messages.size() - 1);
                        }
                    }
                    break;

                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                    Toast.makeText(this, "Erreur: " + raison, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }
}
