package com.example.kozlovskiy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {
    private EditText LoginTextView;
    private EditText PasswordTextView;
    private EditText NewLoginTextView;
    private EditText NewPasswordTextView;
    private EditText NewAgeTextView;
    private EditText NewNameTextView;
    private EditText NewStateTextView;
    private FirebaseDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        new UserStaticInfo();

        if (!FirebaseConfig.initialize(this)) {
            Toast.makeText(this, "Не удалось подключить Firebase", Toast.LENGTH_LONG).show();
        } else {
            database = FirebaseDatabase.getInstance();
        }

        Init();
        CheckSignInInfo();
    }

    private void Init() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec = tabHost.newTabSpec("sign_in");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator(getString(R.string.signInTab));
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("sign_up");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator(getString(R.string.signUpTab));
        tabHost.addTab(tabSpec);
        tabHost.setCurrentTab(0);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void CheckSignInInfo() {
        SharedPreferences preferences = getSharedPreferences(
                UserStaticInfo.APP_PREFERENCES, Context.MODE_PRIVATE);
        LoginTextView.setText(preferences.getString(UserStaticInfo.LOGIN, ""));
        PasswordTextView.setText(preferences.getString(UserStaticInfo.PASSWORD, ""));
    }

    private String getLogin() {
        return LoginTextView.getText().toString().trim();
    }

    private String getPassword() {
        return PasswordTextView.getText().toString();
    }

    private String getNewLogin() {
        return NewLoginTextView.getText().toString().trim();
    }

    private String getNewPassword() {
        return NewPasswordTextView.getText().toString();
    }

    private int getNewAge() {
        return Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0);
    }

    private String getNewName() {
        return NewNameTextView.getText().toString().trim();
    }

    private String getNewState() {
        return NewStateTextView.getText().toString().trim();
    }

    private boolean EditTextNullWithAnimation(EditText editText) {
        boolean notNull = editText.getText().toString().trim().length() > 0;
        if (!notNull) {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
            editText.startAnimation(animation);
            editText.setError(getString(R.string.nullParametersMessage));
        } else {
            editText.setError(null);
        }
        return notNull;
    }

    private boolean checkFields(EditText... fields) {
        boolean valid = true;
        for (EditText field : fields) {
            if (!EditTextNullWithAnimation(field)) valid = false;
        }
        if (!valid) vibrate();
        return valid;
    }

    private void vibrate() {
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(180);
            }
        }
    }

    public void SignIn(View view) {
        SignIn();
    }

    private void SignIn() {
        if (!checkFields(LoginTextView, PasswordTextView)) return;
        if (database == null) {
            Toast.makeText(this, "Firebase не подключён", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference reference = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO);
        reference.child(getLogin()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Object value = snapshot.child(UserStaticInfo.PASSWORD).getValue();
                Object profile = snapshot.child(UserStaticInfo.PROFILE_ID).getValue();
                if (value != null && profile != null && value.toString().equals(getPassword())) {
                    goNext(profile.toString(), getLogin(), getPassword());
                } else {
                    CantSignIn();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SignActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    public void SignUp(View view) {
        if (!checkFields(NewLoginTextView, NewPasswordTextView, NewNameTextView,
                NewAgeTextView, NewStateTextView)) return;
        if (getNewAge() <= 0) {
            NewAgeTextView.setError("Введите корректный возраст");
            NewAgeTextView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.error_edit));
            vibrate();
            return;
        }
        if (database == null) {
            Toast.makeText(this, "Firebase не подключён", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference userReference = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO)
                .child(getNewLogin());
        userReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.child(UserStaticInfo.PASSWORD).exists()) {
                    Toast.makeText(SignActivity.this, R.string.userExistMessage, Toast.LENGTH_SHORT).show();
                    return;
                }

                String profileId = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();
                if (profileId == null) {
                    Toast.makeText(SignActivity.this, "Не удалось создать профиль", Toast.LENGTH_SHORT).show();
                    return;
                }

                String login = getNewLogin();
                userReference.child(UserStaticInfo.PASSWORD).setValue(getNewPassword());
                userReference.child(UserStaticInfo.PROFILE_ID).setValue(profileId);

                DatabaseReference profileReference = database.getReference(UserStaticInfo.USERS_PROFILE_INFO)
                        .child(profileId);
                profileReference.child(UserStaticInfo.AGE).setValue(getNewAge());
                profileReference.child(UserStaticInfo.NAME).setValue(getNewName());
                profileReference.child(UserStaticInfo.STATE).setValue(getNewState());

                goNext(profileId, login, getNewPassword());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SignActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goNext(String profileId, String login, String password) {
        UserStaticInfo.profileId = profileId;
        UserStaticInfo.currentLogin = login;
        Transform.SaveUser(getSharedPreferences(UserStaticInfo.APP_PREFERENCES, Context.MODE_PRIVATE),
                login, password);
        Intent intent = new Intent(this, LoadedUserDataActivity.class);
        intent.putExtra(UserStaticInfo.PROFILE_ID_EXTRA, profileId);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Toast.makeText(this, R.string.signInError, Toast.LENGTH_SHORT).show();
        vibrate();
    }
}
