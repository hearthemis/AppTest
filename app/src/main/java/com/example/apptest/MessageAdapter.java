package com.example.apptest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private List<String> messageList;
    private String currentUserLogin;

    public MessageAdapter(List<String> messageList, String currentUserLogin) {
        this.messageList = messageList;
        this.currentUserLogin = currentUserLogin;
    }

    @Override
    public int getItemViewType(int position) {
        String message = messageList.get(position);
        // Le message est au format "expediteur: corps"
        String sender = message.split(":", 2)[0];
        if (sender.equals(currentUserLogin)) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else { // VIEW_TYPE_RECEIVED
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        String message = messageList.get(position);
        String[] parts = message.split(":", 2);
        String sender = parts[0];
        String body = parts.length > 1 ? parts[1].trim() : "";

        if (holder.getItemViewType() == VIEW_TYPE_SENT) {
            ((SentMessageViewHolder) holder).tvMessageBody.setText(body);
        } else {
            ((ReceivedMessageViewHolder) holder).tvMessageSender.setText(sender);
            ((ReceivedMessageViewHolder) holder).tvMessageBody.setText(body);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // ViewHolder pour les messages envoyés
    private static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessageBody;
        public SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessageBody = itemView.findViewById(R.id.tvMessageBody);
        }
    }

    // ViewHolder pour les messages reçus
    private static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessageSender, tvMessageBody;
        public ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessageSender = itemView.findViewById(R.id.tvMessageSender);
            tvMessageBody = itemView.findViewById(R.id.tvMessageBody);
        }
    }
}
