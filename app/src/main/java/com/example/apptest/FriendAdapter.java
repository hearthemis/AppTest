package com.example.apptest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.FriendViewHolder> {

    // --- MISE À JOUR DE L'INTERFACE ---
    public interface OnFriendClickListener {
        void onDeleteClick(String friendName);
        void onMessageClick(String friendName); // Nouvelle méthode pour le chat
    }

    private List<String> friendList;
    private OnFriendClickListener clickListener; // Renommé pour plus de clarté

    public FriendAdapter(List<String> friendList, OnFriendClickListener listener) {
        this.friendList = friendList;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        String friendName = friendList.get(position);
        holder.tvFriendName.setText(friendName);

        // --- GESTION DES CLICS ---
        holder.btnDeleteFriend.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onDeleteClick(friendName);
            }
        });

        holder.btnMessageFriend.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onMessageClick(friendName); // Appel de la nouvelle méthode
            }
        });
    }

    @Override
    public int getItemCount() {
        return friendList.size();
    }

    // --- MISE À JOUR DU VIEWHOLDER ---
    static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView tvFriendName;
        Button btnDeleteFriend;
        Button btnMessageFriend; // Ajout du bouton message

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFriendName = itemView.findViewById(R.id.tvFriendName);
            btnDeleteFriend = itemView.findViewById(R.id.btnDeleteFriend);
            btnMessageFriend = itemView.findViewById(R.id.btnMessageFriend); // Initialisation
        }
    }
}
