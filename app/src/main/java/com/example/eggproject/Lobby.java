package com.example.eggproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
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

public class Lobby extends AppCompatActivity implements View.OnClickListener {
    private TextView txt_title;
    private EditText et_code;
    private Button btn_create;
    private Button btn_join;
    private Button btn_close;
    private ImageButton btn_egg;
    private ImageButton btn_cards;
    private  ImageView img_back;
    private String name;
    private String password;
    private String roomID;
    private String game;
    private boolean isCreator = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lobby);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txt_title = findViewById(R.id.txt_title3);
        et_code = findViewById(R.id.et_code);
        btn_create = findViewById(R.id.btn_create);
        btn_join = findViewById(R.id.btn_join);
        btn_close = findViewById(R.id.btn_close);
        btn_egg = findViewById(R.id.btn_egg_game);
        btn_cards = findViewById(R.id.btn_cards);
        img_back = findViewById(R.id.lobby_back);

        btn_create.setOnClickListener(this);
        btn_join.setOnClickListener(this);
        btn_close.setOnClickListener(this);
        btn_egg.setOnClickListener(this);
        btn_cards.setOnClickListener(this);
        img_back.setOnClickListener(this);

        btn_close.setVisibility(View.INVISIBLE);
        game = "egg";
        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        txt_title.setText("Welcome " + name);
    }

    @Override
    public void onClick(View v) {
        if (v == btn_create) {
            roomID = et_code.getText().toString().trim();
            if (roomID.isEmpty())
                Toast.makeText(this, "please enter room id", Toast.LENGTH_LONG).show();
            else {
                DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
                roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Toast.makeText(Lobby.this, "room id already exists", Toast.LENGTH_LONG).show();
                        }
                        else
                        {
                            isCreator = true;
                            btn_close.setText("Close Room");
                            btn_close.setVisibility(View.VISIBLE);
                            Room newRoom = new Room(roomID, name, "", 10, "waiting", game);
                            roomRef.setValue(newRoom);
                            Intent intent = new Intent(Lobby.this, MainActivity.class);
                            if(game.equals("cards"))
                                intent = new Intent(Lobby.this, Memory.class);
                            intent.putExtra("name", name);
                            intent.putExtra("password", password);
                            intent.putExtra("playerNum", 0);
                            intent.putExtra("roomID", roomID);
                            startActivity(intent);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Lobby.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
        if (v == btn_join) {
            roomID = et_code.getText().toString().trim();
            if (roomID.isEmpty())
                Toast.makeText(this, "please enter room id", Toast.LENGTH_LONG).show();
            else {
                DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
                roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(Lobby.this, "room id does not exists", Toast.LENGTH_LONG).show();
                        }
                        else
                        {
                            Room r = snapshot.getValue(Room.class);
                            if(r != null && !game.equals(r.getGame())){
                                Toast.makeText(Lobby.this ,"Game doesn't match the room!", Toast.LENGTH_LONG).show();
                                return;
                            }
                            if (r != null && r.getPlayer2().isEmpty()) {
                                roomRef.child("status").setValue("ready");
                                isCreator = false;
                                btn_close.setText("Leave Room");
                                btn_close.setVisibility(View.VISIBLE);
                                roomRef.child("player2").setValue(name);

                                Intent intent = new Intent(Lobby.this, MainActivity.class);
                                if(game.equals("cards"))
                                    intent = new Intent(Lobby.this, Memory.class);
                                intent.putExtra("name", name);
                                intent.putExtra("password", password);
                                intent.putExtra("roomID", roomID);
                                intent.putExtra("playerNum", 1);
                                startActivity(intent);
                            }
                            else if(r != null && (name.equals(r.getPlayer2()) || name.equals(r.getPlayer1())))
                            {
                                int rejoinPlayerNum = name.equals(r.getPlayer1()) ? 0 : 1;
                                btn_close.setVisibility(View.VISIBLE);
                                Intent intent = new Intent(Lobby.this, MainActivity.class);
                                if(game.equals("cards"))
                                    intent = new Intent(Lobby.this, Memory.class);
                                intent.putExtra("name", name);
                                intent.putExtra("password", password);
                                intent.putExtra("playerNum", rejoinPlayerNum);
                                intent.putExtra("roomID", roomID);
                                startActivity(intent);
                            }
                            else
                            {
                                Toast.makeText(Lobby.this, "room is full", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Lobby.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        }
        if (v == img_back) {
            finish();
        }
        if (v == btn_close)
        {
            btn_close.setVisibility(View.INVISIBLE);
            CloseRoom();
        }
        if(v == btn_egg){
            game = "egg";
        }
        if(v == btn_cards){
            game = "cards";
        }
    }
    public void CloseRoom()
    {
        if (roomID != null)
        {
            DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
            roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if(snapshot.exists()){
                        if (isCreator) {
                            roomRef.removeValue();
                        }
                        else
                        {
                            roomRef.child("player2").setValue("");
                            roomRef.child("status").setValue("waiting");
                        }
                        roomID = null;
                    }
                    else{
                        return;
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });

        }
    }
}