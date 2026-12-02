package com.example.kozlovskiy;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoadedUserDataActivity extends AppCompatActivity {
    private MediaPlayer mPlayer;
    private boolean prepared;
    private String profileId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        profileId = getIntent().getStringExtra(UserStaticInfo.PROFILE_ID_EXTRA);
        if (profileId == null) profileId = UserStaticInfo.profileId;

        Init();
        loadProfile();
    }

    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            mPlayer.setVolume(0.12f, 0.12f);
            mPlayer.setLooping(true);
            prepared = true;
        }

        Button openUsers = findViewById(R.id.openUsers);
        openUsers.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));

        Button logout = findViewById(R.id.logout);
        logout.setOnClickListener(v -> {
            stopPlayer();
            Intent intent = new Intent(this, SignActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadProfile() {
        if (profileId == null) {
            Toast.makeText(this, "Профиль не найден", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference reference = FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO).child(profileId);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child(UserStaticInfo.NAME).getValue(String.class);
                Long age = snapshot.child(UserStaticInfo.AGE).getValue(Long.class);
                String state = snapshot.child(UserStaticInfo.STATE).getValue(String.class);

                UserStaticInfo.currentName = name == null ? "Пользователь" : name;
                UserStaticInfo.currentAge = age == null ? 0 : age.intValue();
                UserStaticInfo.currentState = state == null ? "" : state;

                TextView nameView = findViewById(R.id.profileName);
                TextView detailsView = findViewById(R.id.profileDetails);
                nameView.setText(UserStaticInfo.currentName);
                detailsView.setText("Возраст: " + UserStaticInfo.currentAge + "\n" +
                        UserStaticInfo.currentState + "\nЛогин: " + UserStaticInfo.currentLogin);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoadedUserDataActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mPlayer != null && prepared && !mPlayer.isPlaying()) mPlayer.start();
    }

    @Override
    protected void onPause() {
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        stopPlayer();
        super.onDestroy();
    }

    private void stopPlayer() {
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) mPlayer.stop();
            mPlayer.release();
            mPlayer = null;
        }
    }
}
