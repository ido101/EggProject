package com.example.eggproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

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

public class MainActivity extends AppCompatActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private EggManager em;
    ImageButton btn_egg;
    Button btn_reset;
    Button btn_scores;
    ImageButton btn_back;
    TextView txt_num;
    TextView txt_help;
    Switch swt;
    String name;
    String password;
    boolean c;
    private String roomID;
    private int playerNum;
    private int addedGames;

    public void updateGames(String name, String password, int addedGames) {
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
             @Override
             public void onDataChange(@NonNull DataSnapshot snapshot) {
                 if (!snapshot.exists()) {
                     Player p = new Player(name, password, 1);
                     playerRef.setValue(p);
                 } else {
                     Player p = snapshot.getValue(Player.class);
                     if (p != null) {
                         int games = p.getScore() + addedGames;
                         playerRef.child("score").setValue(games);
                     }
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
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lb_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        playerNum = intent.getIntExtra("playerNum", 0);
        roomID = intent.getStringExtra("roomID");

        txt_help = findViewById(R.id.txt_help);
        btn_egg = findViewById(R.id.btn_egg);
        btn_reset = findViewById(R.id.btn_reset);
        btn_scores = findViewById(R.id.btn_scores);
        btn_back = findViewById(R.id.btn_back);
        txt_num = findViewById(R.id.txt_num);
        swt = findViewById(R.id.swt);

        btn_egg.setOnClickListener(this);
        btn_reset.setOnClickListener(this);
        btn_scores.setOnClickListener(this);
        btn_back.setOnClickListener(this);
        swt.setOnCheckedChangeListener(this);

        txt_help.setText(name + " help me!");
        em = new EggManager(this);
        txt_num.setText(String.valueOf(em.getCount()));
        c = false;
        addedGames = 1;

        DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(!snapshot.exists())
                {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if (r == null) return;
                if ("waiting".equals(r.getStatus()))
                {
                    txt_help.setText("Waiting for player 2...");
                    btn_egg.setEnabled(false);
                }
                else
                {
                    if ("ready".equals(r.getStatus()))
                    {
                        em.setCount(r.getEggCount());
                        if(r.getEggCount() <= 0)
                        {
                            btn_egg.setImageResource(R.drawable.bird);
                            txt_num.setVisibility(View.INVISIBLE);
                            txt_help.setVisibility(View.INVISIBLE);
                            btn_egg.setEnabled(false);
                        }
                        else
                        {
                            txt_help.setVisibility(View.VISIBLE);
                            txt_num.setText(Integer.toString(em.getCount()));
                            txt_num.setVisibility(View.VISIBLE);
                            if((em.getCount() >= 5 && !c) || (em.getCount() >= 50 && c))
                            {
                                btn_egg.setImageResource(R.drawable.egg);
                            }
                            if ((em.getCount() <= 5 && !c) || (em.getCount() <= 50 && c))
                            {
                                btn_egg.setImageResource(R.drawable.cracked);
                            }
                            txt_num.setText(String.valueOf(r.getEggCount()));
                            btn_egg.setEnabled(r.getTurn() == playerNum);
                            if (r.getTurn() == playerNum) {
                                txt_help.setText("Your turn!");
                            }
                            else
                            {
                                txt_help.setText("Opponent's turn...");
                            }
                        }
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onClick(View v)
    {
        if(v == btn_egg)
        {
            DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
            roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) {
                        finish();
                        return;
                    }
                    Room r = snapshot.getValue(Room.class);
                    if (r!= null && r.getTurn() == playerNum && r.getStatus().equals("ready"))
                    {
                        em.setCount(r.getEggCount() - 1);
                        roomRef.child("eggCount").setValue(em.getCount());
                        if (em.isItTime())
                        {
                            btn_egg.setImageResource(R.drawable.bird);
                            txt_num.setVisibility(View.INVISIBLE);
                            txt_help.setVisibility(View.INVISIBLE);
                            updateGames(name, password, addedGames);
                        }
                        else
                        {
                            txt_num.setText(String.valueOf(em.getCount()));
                            if ((em.getCount() == 5 && !c) || (em.getCount() == 50 && c))
                            {
                                btn_egg.setImageResource(R.drawable.cracked);
                            }
                            roomRef.child("turn").setValue((playerNum+1)%2);
                        }
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
        if(v == btn_reset)
        {
            DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
            roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) {
                        finish();
                        return;
                    }
                    Room r = snapshot.getValue(Room.class);
                    if (r!= null && r.getStatus().equals("ready"))
                    {
                        if(c){
                            em.setCount(100);
                            addedGames = 2;
                        }
                        else{
                            em.setCount(10);
                            addedGames = 1;
                        }
                        roomRef.child("eggCount").setValue(em.getCount());
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });

        }
        if(v == btn_back)
        {
            finish();
        }
        if(v == btn_scores)
        {
            Intent intent = new Intent(MainActivity.this, Leaderboard.class);
            startActivity(intent);
        }
    }

    @Override
    public void onCheckedChanged(@NonNull CompoundButton compoundButton, boolean b)
    {
        if(b)
        {
            c = true;
        }
        else
        {
            c = false;
        }
    }
}