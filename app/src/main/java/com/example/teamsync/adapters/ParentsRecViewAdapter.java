package com.example.teamsync.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.HomePageActivity;

import java.util.ArrayList;

public class ParentsRecViewAdapter extends RecyclerView.Adapter<ParentsRecViewAdapter.ViewHolder> {
    private RecyclerView recyclerView;
    private ArrayList<String> parents = new ArrayList<>();
    private Context context;

    public ArrayList<String> getParents() {
        return parents;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setPlayers(ArrayList<String> players) {
        this.parents.clear();
        this.parents.addAll(players);
        notifyDataSetChanged();
    }

    public ParentsRecViewAdapter(Context context) {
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
        holder.personTxt.setText(Database.getAccount(parents.get(position)).getFullName());
    }

    @Override
    public int getItemCount() {
        return parents.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView personTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            recyclerView = itemView.findViewById(R.id.playersRecView);
            personTxt = itemView.findViewById(R.id.personTxt);
        }
    }
}
