package com.example.eggproject;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

public class Leaderboard extends AppCompatActivity implements View.OnClickListener {
    TextView txt_name;
    TextView txt_score;
    private RecyclerView rv_players;
    Button btn_delete;
    Button btn_specific;
    EditText edit_player;
    ImageButton btn_back;
    private ArrayList<Player> players;
    private EggAdapter ea;

    public void deletePlayer(String name) {
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    
                }
                else
                {

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public void deleteAll() {
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players");
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {

                }
                else
                {

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);
        txt_name = findViewById(R.id.txt_name);
        txt_score = findViewById(R.id.txt_score);
        btn_delete = findViewById(R.id.btn_delete);
        btn_specific = findViewById(R.id.btn_specific);
        edit_player = findViewById(R.id.edit_player);
        txt_name.setPaintFlags(txt_name.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        txt_score.setPaintFlags(txt_score.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        Intent intent = getIntent();
        rv_players = (RecyclerView) findViewById(R.id.rv_players);
        btn_back = findViewById(R.id.btn_back2);
        players = new ArrayList<>();
        ea = new EggAdapter(players);
        rv_players.setAdapter(ea);
        rv_players.setLayoutManager(new LinearLayoutManager(this));
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");
        playersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                players.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Player p = data.getValue(Player.class);
                    if (p != null)
                        players.add(p);
                }
                Collections.sort(players);
                ea.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        btn_back.setOnClickListener(this);
        btn_delete.setOnClickListener(this);
        btn_specific.setOnClickListener(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lb_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public void onClick(View view) {
        if(view == btn_back){
            finish();
        }
        if(view == btn_delete){

        }
        if(view == btn_specific){

            edit_player.setText("");
        }
    }
}