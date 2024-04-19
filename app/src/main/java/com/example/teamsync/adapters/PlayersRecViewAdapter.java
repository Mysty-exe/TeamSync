package com.example.teamsync.adapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Team;

import org.bson.Document;

import java.util.ArrayList;

public class PlayersRecViewAdapter extends RecyclerView.Adapter<PlayersRecViewAdapter.ViewHolder> {
    private final ArrayList<String> players = new ArrayList<>();
    private AlertDialog.Builder builder;
    private final Context context;

    @SuppressLint("NotifyDataSetChanged")
    public void setPlayers(ArrayList<String> players) {
        this.players.clear();
        this.players.addAll(players);
        notifyDataSetChanged();
    }

    public PlayersRecViewAdapter(Context context) {
        this.context = context;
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

        if (Database.currentAcc.getType().equals("Coach")) {
            holder.imgMenu.setVisibility(View.VISIBLE);
        } else {
            holder.imgMenu.setVisibility(View.GONE);
        }

        holder.imgMenu.setOnClickListener(v -> {
            optionsListener(v, holder);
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

    private void confirmDialog() {
        builder = new AlertDialog.Builder(context, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Remove Player");
        builder.setMessage("Are you sure you want to remove this player?");
    }

    private void optionsListener(View v, PlayersRecViewAdapter.ViewHolder holder) {
        PopupMenu popup = new PopupMenu(context, v);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.delete) {
                confirmDialog();
                builder.setPositiveButton("Confirm",
                        (dialog, which) -> {
                            Team team = Database.getTeam(Database.getCurrentAcc().getActiveTeam());
                            assert team != null;

                            ArrayList<String> playerIds = team.getPlayers();
                            playerIds.remove(players.get(holder.getAdapterPosition()));
                            team.setPlayers(playerIds);
                            Database.updateTeam(team);

                            Account account = Database.getAccount(players.get(holder.getAdapterPosition()));
                            account.removeTeamId(team.getId());
                            Database.updateAccount(account);
                        });
                builder.setNegativeButton(android.R.string.cancel, (dialog, which) -> {
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.people_actions, popup.getMenu());
        popup.show();
    }
}
