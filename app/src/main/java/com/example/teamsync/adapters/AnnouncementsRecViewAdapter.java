package com.example.teamsync.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Announcement;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class AnnouncementsRecViewAdapter extends RecyclerView.Adapter<AnnouncementsRecViewAdapter.ViewHolder> {
    private ArrayList<Announcement> announcements = new ArrayList<>();
    private AlertDialog.Builder builder;
    private final Context context;

    @SuppressLint("NotifyDataSetChanged")
    public void setAnnouncements(ArrayList<Announcement> announcements) {
        this.announcements = announcements;
        notifyDataSetChanged();
    }

    public AnnouncementsRecViewAdapter(Context context) {
        this.context = context;
    }

    /*
        Sets text in confirm dialog

        Returns:
            (void)
    */

    private void confirmDialog() {
        builder = new AlertDialog.Builder(context, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Delete Announcement");
        builder.setMessage("Are you sure you want to delete this announcement?");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_announcements, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (announcements.get(position).isSpecialAnnouncement().equals("False")) {
            Helpers.getCurrentProfilePicStorageRef(announcements.get(position).getSenderId()).getDownloadUrl()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Uri uri = task.getResult();
                            Helpers.setProfilePic(context, uri, holder.userAvatarImg);
                        }
                    });

            if (!announcements.get(position).getSenderId().equals(Database.currentAcc.getUserId())) {
                holder.imgMenu.setVisibility(View.INVISIBLE);
            } else {
                holder.imgMenu.setVisibility(View.VISIBLE);
            }
        } else {
            holder.userAvatarImg.setVisibility(View.GONE);
            holder.imgMenu.setVisibility(View.GONE);
            holder.personTxt.setTextColor(context.getResources().getColor(R.color.white));
            holder.announcementLayout.setBackgroundResource(R.drawable.announcement_gradient);
        }

        holder.personTxt.setText(announcements.get(position).getSenderName());
        holder.timeTxt.setText(announcements.get(position).getTime());
        holder.announcementTxt.setText(announcements.get(position).getMessage());
        if (announcements.get(holder.getAdapterPosition()).isEdited().equals("True")) {
            holder.editedTxt.setVisibility(View.VISIBLE);
        } else {
            holder.editedTxt.setVisibility(View.GONE);
        }

        holder.imgMenu.setOnClickListener(v -> {
            optionsListener(v, holder, position);
        });
    }

    @Override
    public int getItemCount() {
        return announcements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final RelativeLayout announcementLayout, updateAnnouncement;
        private final TextInputEditText announcementInputTxt;
        private final TextView personTxt, timeTxt, editedTxt, announcementTxt;
        private final MaterialButton cancelBtn, updateBtn;
        private final ImageView userAvatarImg, imgMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            announcementLayout = itemView.findViewById(R.id.announcementLayout);
            updateAnnouncement = itemView.findViewById(R.id.updateAnnouncement);
            announcementInputTxt = itemView.findViewById(R.id.announcementInputTxt);
            cancelBtn = itemView.findViewById(R.id.cancelBtn);
            updateBtn = itemView.findViewById(R.id.updateBtn);
            personTxt = itemView.findViewById(R.id.personTxt);
            timeTxt = itemView.findViewById(R.id.timeTxt);
            editedTxt = itemView.findViewById(R.id.editedTxt);
            announcementTxt = itemView.findViewById(R.id.announcementTxt);
            userAvatarImg = itemView.findViewById(R.id.userAvatar);
            imgMenu = itemView.findViewById(R.id.imgMenu);
        }
    }

    /*
        Opens up popup menu and allows user to edit or delete announcements

        Args:
            v (View Object)
            holder (ViewHolder Object)
            position (Integer)
        Returns:
            (void)
    */

    public void optionsListener(View v, ViewHolder holder, int position) {
        PopupMenu popup = new PopupMenu(context, v);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.edit) {
                holder.updateAnnouncement.setVisibility(View.VISIBLE);
                holder.announcementTxt.setVisibility(View.GONE);
                holder.announcementInputTxt.setText(announcements.get(position).getMessage());

                holder.cancelBtn.setOnClickListener(v1 -> {
                    holder.announcementInputTxt.setText("");
                    holder.updateAnnouncement.setVisibility(View.GONE);
                    holder.announcementTxt.setVisibility(View.VISIBLE);
                });
                holder.updateBtn.setOnClickListener(v12 -> {
                    String teamId = announcements.get(holder.getAdapterPosition()).getTeam();
                    String message = holder.announcementInputTxt.getText().toString();
                    if (message.trim().equals("")) {
                        return;
                    }
                    holder.announcementTxt.setVisibility(View.VISIBLE);
                    holder.announcementTxt.setText(message);
                    holder.announcementInputTxt.setText("");
                    holder.updateAnnouncement.setVisibility(View.GONE);
                    announcements.get(holder.getAdapterPosition()).setEdited("True");
                    announcements.get(holder.getAdapterPosition()).setMessage(message);

                    setAnnouncements(announcements);
                    Database.getTeam(teamId).setAnnouncements(announcements, true);
                    Helpers.hideKeyboardFrom(context.getApplicationContext(), v12);
                });
            } else if (item.getItemId() == R.id.delete) {
                confirmDialog();
                builder.setPositiveButton("Confirm",
                        (dialog, which) -> {
                            String teamId = announcements.get(holder.getAdapterPosition()).getTeam();
                            announcements.remove(position);
                            setAnnouncements(announcements);
                            Database.getTeam(teamId).setAnnouncements(announcements, true);
                        });
                builder.setNegativeButton(android.R.string.cancel, (dialog, which) -> {
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.actions, popup.getMenu());
        popup.show();
    }
}
