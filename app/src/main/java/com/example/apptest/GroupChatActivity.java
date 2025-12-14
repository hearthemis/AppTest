package com.example.apptest;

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

public class GroupChatActivity extends AppCompatActivity implements ReseauListener {

    private RecyclerView rvMessages;
    private EditText etChatMessage;
    private Button btnSendMessage, btnBack;

    private ClientUDP clientUdp;
    private MessageAdapter adapter;
    private List<String> messages = new ArrayList<>();

    private String currentUserLogin;
    private String groupName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);

        currentUserLogin = getIntent().getStringExtra("login");
        groupName = getIntent().getStringExtra("groupName");

        setTitle("Chat du groupe '" + groupName + "'");

        rvMessages = findViewById(R.id.rvMessages);
        etChatMessage = findViewById(R.id.etChatMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnBack = findViewById(R.id.btnBack);

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        // On réutilise le même adaptateur que pour le chat privé
        adapter = new MessageAdapter(messages, currentUserLogin);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);

        btnSendMessage.setOnClickListener(v -> sendMessage());
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        if (currentUserLogin != null && groupName != null) {
            // L'ID de conversation pour un groupe est "group-NOM_DU_GROUPE"
            clientUdp.recupererHistoriqueChat(currentUserLogin, "group-" + groupName);
        }
    }

    private void sendMessage() {
        String messageBody = etChatMessage.getText().toString().trim();
        if (messageBody.isEmpty()) return;

        if (currentUserLogin != null && groupName != null) {
            clientUdp.envoyerMessageGroupe(currentUserLogin, groupName, messageBody);

            String formattedMessage = currentUserLogin + ": " + messageBody;
            messages.add(formattedMessage);
            adapter.notifyItemInserted(messages.size() - 1);
            rvMessages.scrollToPosition(messages.size() - 1);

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
                        // Le serveur renvoie les messages séparés par des points-virgules
                        String[] historyArray = parts[2].trim().split(";");
                        messages.addAll(Arrays.asList(historyArray));
                    }
                    // Notifier l'adaptateur que les données ont changé
                    adapter.notifyDataSetChanged();
                    // Faire défiler jusqu'au dernier message
                    if (!messages.isEmpty()) {
                        rvMessages.scrollToPosition(messages.size() - 1);
                    }
                    break;

                case "MSG_GROUPE_ENVOYE":
                    // Confirmation d'envoi. On pourrait l'utiliser pour un statut "envoyé".
                    // Pour l'instant, on ne fait rien car le message est déjà affiché localement.
                    break;

                case "MESSAGE":
                    // Ceci est pour la réception en temps réel.
                    // Si le serveur envoie un nouveau message, il faut le traiter ici.
                    if (parts.length > 2) {
                        String nouveauMessage = parts[2].trim();
                        // Vérifier que le message est pour ce groupe.
                        // Cela nécessite une modification côté serveur pour inclure le nom du groupe dans la réponse.
                        // Pour l'instant, on suppose qu'on est dans la bonne conversation.
                        messages.add(nouveauMessage);
                        adapter.notifyItemInserted(messages.size() - 1);
                        rvMessages.scrollToPosition(messages.size() - 1);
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
