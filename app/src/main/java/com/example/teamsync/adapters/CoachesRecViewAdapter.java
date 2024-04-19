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
import com.example.teamsync.activities.HomePageActivity;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Team;

import java.util.ArrayList;

public class CoachesRecViewAdapter extends RecyclerView.Adapter<CoachesRecViewAdapter.ViewHolder> {
    private RecyclerView recyclerView;
    private ArrayList<String> coaches = new ArrayList<>();
    private AlertDialog.Builder builder;
    private Context context;

    public ArrayList<String> getCoaches() {
        return coaches;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setCoaches(ArrayList<String> coaches) {
        this.coaches.clear();
        this.coaches.addAll(coaches);
        notifyDataSetChanged();
    }

    public CoachesRecViewAdapter(Context context) {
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
        holder.personTxt.setText(Database.getAccount(coaches.get(position)).getFullName());

        Team team = Database.getTeam(Database.getCurrentAcc().getActiveTeam());
        assert team != null;
        if (coaches.get(holder.getAdapterPosition()).equals(team.getCoach())) {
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
        return coaches.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView imgMenu;
        private TextView personTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            recyclerView = itemView.findViewById(R.id.coachesRecView);
            personTxt = itemView.findViewById(R.id.personTxt);
        }
    }

    private void confirmDialog() {
        builder = new AlertDialog.Builder(context, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Remove Coach");
        builder.setMessage("Are you sure you want to remove this coach?");
    }

    private void optionsListener(View v, CoachesRecViewAdapter.ViewHolder holder) {
        PopupMenu popup = new PopupMenu(context, v);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.delete) {
                confirmDialog();
                builder.setPositiveButton("Confirm",
                        (dialog, which) -> {
                            Team team = Database.getTeam(Database.getCurrentAcc().getActiveTeam());
                            assert team != null;

                            ArrayList<String> coachesId = team.getCoaches();
                            coachesId.remove(coaches.get(holder.getAdapterPosition()));
                            team.setPlayers(coachesId);
                            Database.updateTeam(team);

                            Account account = Database.getAccount(coaches.get(holder.getAdapterPosition()));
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
