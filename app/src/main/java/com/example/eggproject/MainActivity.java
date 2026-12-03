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

    public void updateGames(String name, String password, boolean isChecked) {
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
                         int games = p.getScore() + 1;
                         if(isChecked)
                            games += 1;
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
        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        txt_help = findViewById(R.id.txt_help);
        txt_help.setText(name + " help me!");
        em = new EggManager(this);
        c = false;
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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lb_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onClick(View v)
    {
        if(v == btn_egg)
        {
            if(!em.isItTime())
            {
                em.setCount(em.getCount()-1);
                txt_num.setText(Integer.toString(em.getCount()));
                if ((em.getCount() == 5 && !c) || (em.getCount() == 50 && c))
                {
                    btn_egg.setImageResource(R.drawable.cracked);
                }
            }
            else
            {
                txt_num.setVisibility(View.INVISIBLE);
                txt_help.setVisibility(View.INVISIBLE);
                btn_egg.setImageResource(R.drawable.bird);
                updateGames(name, password, c);
                btn_egg.setEnabled(false);
            }
        }
        if(v == btn_reset)
        {
            btn_egg.setImageResource(R.drawable.egg);
            if(c){
                em.setCount(100);
            }
            else{
                em.setCount(10);
            }
            txt_help.setVisibility(View.VISIBLE);
            txt_num.setText(Integer.toString(em.getCount()));
            txt_num.setVisibility(View.VISIBLE);
            btn_egg.setEnabled(true);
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
            em.setCount(100);
            txt_num.setText(Integer.toString(em.getCount()));
            txt_num.setVisibility(View.VISIBLE);
            btn_egg.setEnabled(true);
            btn_egg.setImageResource(R.drawable.egg);
        }
        else
        {
            c = false;
            em.setCount(10);
            txt_num.setText(Integer.toString(em.getCount()));
            txt_num.setVisibility(View.VISIBLE);
            btn_egg.setEnabled(true);
            btn_egg.setImageResource(R.drawable.egg);
        }
    }
}