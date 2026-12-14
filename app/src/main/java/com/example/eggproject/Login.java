package com.example.eggproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Login extends AppCompatActivity implements View.OnClickListener {
    private String name;
    private String password;
    private Button btn_login;
    private EditText edit_name;
    private EditText edit_pass;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        btn_login = findViewById(R.id.btn_login);
        edit_name = findViewById(R.id.edit_name);
        edit_pass = findViewById(R.id.edit_pass);
        btn_login.setOnClickListener(this);
        Intent intent = getIntent();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lb_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onClick(View view) {
        if (view == btn_login) {
            name = edit_name.getText().toString().trim();
            password = edit_pass.getText().toString().trim();
            if (name.isEmpty() || password.isEmpty())
                Toast.makeText(this, "please enter your name and password!", Toast.LENGTH_LONG).show();
            else {
                DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
                playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists())
                        {
                            Player player = snapshot.getValue(Player.class);
                            if (player != null && player.getPassword().equals(password))
                            {
                                edit_name.setText("");
                                edit_pass.setText("");
                                Intent intent = new Intent(Login.this, Lobby.class);
                                intent.putExtra("name", name);
                                intent.putExtra("password", password);
                                startActivity(intent);
                            }
                            else
                            {
                                Toast.makeText(Login.this, "password is incorrect!", Toast.LENGTH_LONG).show();
                                edit_pass.setText("");
                            }
                        }
                        else
                        {
                            Player newPlayer = new Player(name, password, 0, 0);
                            playerRef.setValue(newPlayer);
                            edit_name.setText("");
                            edit_pass.setText("");
                            Intent intent = new Intent(Login.this, Lobby.class);
                            intent.putExtra("name", name);
                            intent.putExtra("password", password);
                            startActivity(intent);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Login.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }
}