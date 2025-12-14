package com.example.apptest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    // Modèle simple pour contenir le nom du groupe et son propriétaire
    public static class Group {
        public String name;
        public String owner;

        public Group(String name, String owner) {
            this.name = name;
            this.owner = owner;
        }
    }

    public interface OnGroupClickListener {
        void onMembersClick(Group group);
        void onChatClick(Group group);
        void onLeaveOrDeleteClick(Group group);
    }

    private List<Group> groupList;
    private OnGroupClickListener clickListener;
    private String currentUserLogin;

    public GroupAdapter(List<Group> groupList, String currentUserLogin, OnGroupClickListener listener) {
        this.groupList = groupList;
        this.currentUserLogin = currentUserLogin;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_group, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        Group group = groupList.get(position);
        holder.tvGroupName.setText(group.name);

        // Changer le texte du bouton en fonction de si l'utilisateur est le propriétaire
        if (currentUserLogin.equals(group.owner)) {
            holder.btnLeaveOrDelete.setText("Supprimer");
        } else {
            holder.btnLeaveOrDelete.setText("Quitter");
        }

        holder.btnMembers.setOnClickListener(v -> clickListener.onMembersClick(group));
        holder.btnChat.setOnClickListener(v -> clickListener.onChatClick(group));
        holder.btnLeaveOrDelete.setOnClickListener(v -> clickListener.onLeaveOrDeleteClick(group));
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {
        TextView tvGroupName;
        Button btnMembers, btnChat, btnLeaveOrDelete;

        public GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGroupName = itemView.findViewById(R.id.tvGroupName);
            btnMembers = itemView.findViewById(R.id.btnGroupMembers);
            btnChat = itemView.findViewById(R.id.btnGroupChat);
            btnLeaveOrDelete = itemView.findViewById(R.id.btnLeaveOrDeleteGroup);
        }
    }
}
