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

import java.util.ArrayList;

public class ParentsRecViewAdapter extends RecyclerView.Adapter<ParentsRecViewAdapter.ViewHolder> {
    private final ArrayList<String> parents = new ArrayList<>();

    @SuppressLint("NotifyDataSetChanged")
    public void setParents(ArrayList<String> players) {
        this.parents.clear();
        this.parents.addAll(players);
        notifyDataSetChanged();
    }

    public ParentsRecViewAdapter(Context context) {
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

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView personTxt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            RecyclerView recyclerView = itemView.findViewById(R.id.playersRecView);
            personTxt = itemView.findViewById(R.id.personTxt);
        }
    }
}
