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
import androidx.appcompat.app.AppCompatActivity;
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
import java.util.Collections;

public class MemoryLeaderboard extends AppCompatActivity implements View.OnClickListener {
    TextView txt_name;
    TextView txt_score;
    private RecyclerView rv_players;
    Button btn_delete;
    Button btn_specific;
    EditText edit_player;
    ImageButton btn_back;
    private ArrayList<Player> players;
    private MemoryAdapter ma;

    public void deletePlayer(String name) {
        if (name == null || name.isEmpty())
        {
            return;
        }
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
        playerRef.removeValue();
    }

    public void deleteAll() {
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players");
        playerRef.removeValue();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memory_leaderboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        txt_name = findViewById(R.id.txt_name2);
        txt_score = findViewById(R.id.txt_score2);
        btn_delete = findViewById(R.id.btn_delete2);
        btn_specific = findViewById(R.id.btn_specific2);
        edit_player = findViewById(R.id.edit_player2);
        txt_name.setPaintFlags(txt_name.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        txt_score.setPaintFlags(txt_score.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        Intent intent = getIntent();
        rv_players = (RecyclerView) findViewById(R.id.rv_players);
        btn_back = findViewById(R.id.btn_back3);
        players = new ArrayList<>();
        ma = new MemoryAdapter(players);
        rv_players.setAdapter(ma);
        rv_players.setLayoutManager(new LinearLayoutManager(this));
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");
        playersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                players.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Player p = data.getValue(Player.class);
                    if (p != null && p.getCardScore() > 0)
                        players.add(p);
                }
                Collections.sort(players);
                ma.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        btn_back.setOnClickListener(this);
        btn_delete.setOnClickListener(this);
        btn_specific.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if(v == btn_back){
            finish();
        }
        if(v == btn_delete){
            deleteAll();
        }
        if(v == btn_specific){
            deletePlayer(edit_player.getText().toString().trim());
            edit_player.setText("");
        }
    }
}