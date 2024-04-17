package com.example.teamsync.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.HomePageActivity;

import java.util.ArrayList;

public class PlayersRecViewAdapter extends RecyclerView.Adapter<PlayersRecViewAdapter.ViewHolder> {
    private final ArrayList<String> players = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void setPlayers(ArrayList<String> players) {
        this.players.clear();
        this.players.addAll(players);
        notifyDataSetChanged();
    }

    public PlayersRecViewAdapter(Context context) {
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_people, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.personTxt.setText(Database.getAccount(players.get(position)).getFullName());
        holder.imgMenu.setOnClickListener(v -> {
            
        });
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgMenu;
        private final TextView personTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            RecyclerView recyclerView = itemView.findViewById(R.id.playersRecView);
            personTxt = itemView.findViewById(R.id.personTxt);
        }
    }
}
