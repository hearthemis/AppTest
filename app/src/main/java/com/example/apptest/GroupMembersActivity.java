package com.example.apptest;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GroupMembersActivity extends AppCompatActivity implements ReseauListener {

    private RecyclerView rvMembers;
    private Button btnBack;
    private MemberAdapter adapter;

    private ClientUDP clientUdp;

    private String login;
    private String groupName;
    private List<MemberAdapter.Member> memberList = new ArrayList<>();
    private Set<String> friendSet = new HashSet<>(); // Pour vérifier rapidement qui est ami

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_members);

        login = getIntent().getStringExtra("login");
        groupName = getIntent().getStringExtra("groupName");
        setTitle("Membres de '" + groupName + "'");

        rvMembers = findViewById(R.id.rvMembers);
        btnBack = findViewById(R.id.btnBack);

        clientUdp = ((MonApp) getApplication()).getClientUdp();

        // Configurer le RecyclerView
        adapter = new MemberAdapter(memberList);
        rvMembers.setLayoutManager(new LinearLayoutManager(this));
        rvMembers.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        clientUdp.setListener(this);
        // On lance deux requêtes : une pour la liste d'amis, puis une pour les membres du groupe
        if (login != null && groupName != null) {
            clientUdp.recupererAmis(login);
        }
    }

    @Override
    public void surReceptionMessage(String message) {
        runOnUiThread(() -> {
            String[] parts = message.split(",", 3);
            if (parts.length < 2) return;
            String reponse = parts[1].trim();

            switch (reponse) {
                case "LISTE_AMIS":
                    friendSet.clear();
                    if (parts.length > 2 && !parts[2].trim().equals("AUCUN")) {
                        friendSet.addAll(Arrays.asList(parts[2].trim().split(";")));
                    }
                    // Maintenant qu'on a les amis, on demande les membres
                    clientUdp.listerMembresGroupe(login, groupName);
                    break;

                case "LISTE_MEMBRES":
                    memberList.clear();
                    if (parts.length > 2) {
                        String[] members = parts[2].trim().split(";");
                        for (String memberName : members) {
                            // On vérifie si le membre est dans notre liste d'amis
                            boolean isFriend = friendSet.contains(memberName);
                            memberList.add(new MemberAdapter.Member(memberName, isFriend));
                        }
                    }
                    adapter.notifyDataSetChanged();
                    break;

                case "ERREUR":
                    String raison = (parts.length > 2) ? parts[2].trim() : "Erreur inconnue";
                    Toast.makeText(this, "Erreur : " + raison, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }
}
