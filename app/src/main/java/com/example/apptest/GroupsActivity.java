package com.example.apptest;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class GroupsActivity extends AppCompatActivity implements ReseauListener, GroupAdapter.OnGroupClickListener {

    private RecyclerView rvGroupsList;
    private TextView tvNoGroups;
    private Button btnRetour, btnGoToCreateGroup, btnGoToJoinGroup;

    private ClientUDP clientUdp;
    private String login;
    private GroupAdapter adapter;
    private List<GroupAdapter.Group> groupList = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_groups);

        login = getIntent().getStringExtra("login");

        rvGroupsList = findViewById(R.id.rvGroupsList);
        tvNoGroups = findViewById(R.id.tvNoGroups);
        btnRetour = findViewById(R.id.btnRetour);
        btnGoToCreateGroup = findViewById(R.id.btnGoToCreateGroup);
        btnGoToJoinGroup = findViewById(R.id.btnGoToJoinGroup);

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        // Configurer le RecyclerView
        adapter = new GroupAdapter(groupList, login, this);
        rvGroupsList.setLayoutManager(new LinearLayoutManager(this));
        rvGroupsList.setAdapter(adapter);

        // Listeners
        btnRetour.setOnClickListener(v -> finish());
        btnGoToCreateGroup.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateGroupActivity.class);
            intent.putExtra("login", login);
            startActivity(intent);
        });
        btnGoToJoinGroup.setOnClickListener(v -> {
            Intent intent = new Intent(this, JoinGroupActivity.class);
            intent.putExtra("login", login);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        if (login != null) {
            clientUdp.listerMesGroupes(login);
        }
    }

    private void updateUI() {
        if (groupList.isEmpty()) {
            // Affiche seulement le message texte, les boutons en bas sont toujours visibles
            tvNoGroups.setVisibility(View.VISIBLE);
            rvGroupsList.setVisibility(View.GONE);
        } else {
            tvNoGroups.setVisibility(View.GONE);
            rvGroupsList.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            switch (reponse) {
                case "LISTE_GROUPES":
                    groupList.clear();
                    if (parts.length > 2 && !parts[2].trim().equals("AUCUN")) {
                        // Format: groupe1,proprio1;groupe2,proprio2
                        String[] groupesData = parts[2].trim().split(";");
                        for (String data : groupesData) {
                            String[] groupInfo = data.split(",", 2);
                            if (groupInfo.length == 2) {
                                groupList.add(new GroupAdapter.Group(groupInfo[0], groupInfo[1]));
                            }
                        }
                    }
                    updateUI();
                    break;
                case "GROUPE_SUPPRIME":
                case "GROUPE_QUITTE":
                    Toast.makeText(this, "Opération réussie.", Toast.LENGTH_SHORT).show();
                    clientUdp.listerMesGroupes(login); // Rafraîchir la liste
                    break;
                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                    Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    // --- Implémentation des clics de l'adaptateur ---

    @Override
    public void onMembersClick(GroupAdapter.Group group) {
        // Décommenter et implémenter pour lancer GroupMembersActivity
        Intent intent = new Intent(this, GroupMembersActivity.class);
        intent.putExtra("login", login);
        intent.putExtra("groupName", group.name);
        startActivity(intent);
    }

    @Override
    public void onChatClick(GroupAdapter.Group group) {
        // Décommenter et implémenter
        Intent intent = new Intent(this, GroupChatActivity.class);
        intent.putExtra("login", login);
        intent.putExtra("groupName", group.name);
        startActivity(intent);
    }

    @Override
    public void onLeaveOrDeleteClick(GroupAdapter.Group group) {
        boolean isOwner = login.equals(group.owner);
        String title = isOwner ? "Supprimer le groupe" : "Quitter le groupe";
        String confirmationMessage = isOwner ?
                "Êtes-vous sûr de vouloir supprimer définitivement le groupe '" + group.name + "' ?" :
                "Êtes-vous sûr de vouloir quitter le groupe '" + group.name + "' ?";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(confirmationMessage)
                .setPositiveButton("Oui", (dialog, which) -> {
                    if (isOwner) {
                        clientUdp.supprimerGroupe(login, group.name);
                    } else {
                        clientUdp.quitterGroupe(login, group.name);
                    }
                })
                .setNegativeButton("Non", null)
                .show();
    }
}
