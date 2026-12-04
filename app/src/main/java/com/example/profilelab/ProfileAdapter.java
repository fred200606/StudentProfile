package com.example.profilelab;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(int position);
    }

    public interface OnRowClickListener {
        void onRowClick(Profile profile);
    }

    private final List<Profile> items;
    private final OnDeleteClickListener deleteListener;
    private final OnRowClickListener rowListener;

    public ProfileAdapter(List<Profile> items, OnDeleteClickListener deleteListener,
                          OnRowClickListener rowListener) {
        this.items = items;
        this.deleteListener = deleteListener;
        this.rowListener = rowListener;
    }

    @NonNull
    @Override
    public ProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_profile, parent, false);
        return new ProfileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProfileViewHolder holder, int position) {
        Profile p = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(p.getName());
        holder.tvEmail.setText(p.getEmail());
        holder.tvDetails.setText(context.getString(R.string.item_details,
                p.getProgram(), p.getLevel(), p.getExperience(),
                context.getString(p.isNotifications()
                        ? R.string.state_on : R.string.state_off)));
        holder.tvInterests.setText(context.getString(R.string.item_interests, p.getInterests()));

        holder.itemView.setOnClickListener(v -> rowListener.onRowClick(p));
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                deleteListener.onDelete(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ProfileViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvEmail, tvDetails, tvInterests;
        final Button btnDelete;

        ProfileViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvEmail = itemView.findViewById(R.id.tvItemEmail);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvInterests = itemView.findViewById(R.id.tvItemInterests);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            UiUtils.pressEffect(btnDelete);
        }
    }
}
