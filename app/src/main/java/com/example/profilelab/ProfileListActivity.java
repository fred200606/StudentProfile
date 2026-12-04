package com.example.profilelab;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProfileListActivity extends AppCompatActivity {
    private ProfileAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_list);
        ProfileStore.init(this);
        UiUtils.applyInsets(findViewById(R.id.root));

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvProfiles);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProfileAdapter(ProfileStore.getAll(), position -> {
            ProfileStore.remove(position);
            adapter.notifyItemRemoved(position);
            updateEmptyState();
        }, this::showProfile);
        rv.setAdapter(adapter);

        // Rows slide in one after another when the list opens
        rv.setLayoutAnimation(
                AnimationUtils.loadLayoutAnimation(this, R.anim.layout_anim_list));

        View back = findViewById(R.id.btnBack);
        back.setOnClickListener(v -> finish());
        UiUtils.pressEffect(back);
        updateEmptyState();
    }

    private void showProfile(Profile p) {
        String notify = getString(p.isNotifications() ? R.string.state_on : R.string.state_off);
        String text = getString(R.string.toast_profile, p.getName(), p.getEmail(),
                p.getProgram(), p.getLevel(), p.getExperience(), notify, p.getInterests());
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void updateEmptyState() {
        tvEmpty.setVisibility(ProfileStore.getAll().isEmpty() ? View.VISIBLE : View.GONE);
    }
}
