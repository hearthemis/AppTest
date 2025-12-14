package com.example.apptest;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FriendRequestAdapter extends RecyclerView.Adapter<FriendRequestAdapter.RequestViewHolder> {

    public interface OnRequestClickListener {
        void onAcceptClick(String requesterName);
        void onRefuseClick(String requesterName);
    }

    private List<String> requestList;
    private OnRequestClickListener clickListener;

    public FriendRequestAdapter(List<String> requestList, OnRequestClickListener listener) {
        this.requestList = requestList;
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_friend_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        String requesterName = requestList.get(position);
        holder.tvRequesterName.setText(requesterName);

        holder.btnAccept.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onAcceptClick(requesterName);
            }
        });

        holder.btnRefuse.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onRefuseClick(requesterName);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequesterName;
        Button btnAccept, btnRefuse;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequesterName = itemView.findViewById(R.id.tvRequesterName);
            btnAccept = itemView.findViewById(R.id.btnAcceptFriend);
            btnRefuse = itemView.findViewById(R.id.btnRefuseFriend);
        }
    }
}
