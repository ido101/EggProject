package com.example.eggproject;

import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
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

import java.util.ArrayList;
import java.util.List;

public class Memory extends AppCompatActivity implements View.OnClickListener {
    private MemoryManager mm;
    private ImageView img_gameOver;
    private ImageButton btn_back;
    private ImageButton[][] cardButtons;
    private Button btn_reset;
    private Button btn_scores;
    private TextView txt_help;
    private TextView p1Score;
    private TextView p2Score;
    private TextView tv_player1;
    private TextView tv_player2;
    private String roomID;
    private String name1 = "";
    private String name2 = "";
    private String password;
    private int playerNum;
    private int clicks = 0;
    private int lastSeenResetCount = 0;
    private int imgIndex;
    private int currentIndex = -1;
    private int currentI = -1;
    private int currentJ = -1;
    private int popSoundId;
    private int[] cards;
    private boolean isBusy;
    private Handler handler = new Handler(Looper.getMainLooper());
    private SoundPool soundPool;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memory);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        name1 = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        playerNum = intent.getIntExtra("playerNum", 0);
        roomID = intent.getStringExtra("roomID");

        btn_back = findViewById(R.id.memory_back);
        btn_reset = findViewById(R.id.memory_reset);
        btn_scores = findViewById(R.id.memory_scores);
        txt_help = findViewById(R.id.tv_help);
        img_gameOver = findViewById(R.id.game_over);
        p1Score = findViewById(R.id.p1_score);
        p2Score = findViewById(R.id.p2_score);
        tv_player1 = findViewById(R.id.tv_player1);
        tv_player2 = findViewById(R.id.tv_player2);
        cardButtons = new ImageButton[4][5];
        for (int i = 0; i < cardButtons.length; i++)
        {
            for (int j = 0; j < cardButtons[i].length; j++)
            {
                String btnName = "btn" + i + j;
                int imgID = getResources().getIdentifier(btnName, "id", getPackageName());
                cardButtons[i][j] = findViewById(imgID);
                cardButtons[i][j].setOnClickListener(this);
            }
        }

        btn_reset.setOnClickListener(this);
        btn_scores.setOnClickListener(this);
        btn_back.setOnClickListener(this);

        cards = new int[]{R.drawable.card1, R.drawable.card2, R.drawable.card3, R.drawable.card4, R.drawable.card5, R.drawable.card6, R.drawable.card7, R.drawable.card8, R.drawable.card9, R.drawable.card10};
        if(playerNum == 0)
            tv_player1.setText(name1);
        else
            tv_player2.setText(name1);
        mm = new MemoryManager(this);
        isBusy = false;
        mm.shuffleBoard();
        AudioAttributes attrs = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();

        soundPool = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build();

        popSoundId = soundPool.load(this, R.raw.pop, 1);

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
                    if (playerNum == 0 && (r.getBoard() == null || r.getBoard().size() < 20)) {
                        roomRef.child("board").setValue(mm.GridToArray());
                    }
                    tv_player2.setText("");
                    txt_help.setText("Waiting for player 2...");
                    for (int i = 0; i < cardButtons.length; i++)
                    {
                        for (int j = 0; j < cardButtons[i].length; j++)
                        {
                            cardButtons[i][j].setClickable(false);
                        }
                    }
                }
                else
                {
                    if ("ready".equals(r.getStatus()))
                    {
                        if(r.getTurn() == 0){
                            tv_player1.setTextColor(Color.BLUE);
                            p1Score.setTextColor(Color.BLUE);
                            tv_player2.setTextColor(Color.BLACK);
                            p2Score.setTextColor(Color.BLACK);
                        }
                        else
                        {
                            tv_player1.setTextColor(Color.BLACK);
                            p1Score.setTextColor(Color.BLACK);
                            tv_player2.setTextColor(Color.BLUE);
                            p2Score.setTextColor(Color.BLUE);
                        }
                        if (r.getResetCount() != lastSeenResetCount) {
                            lastSeenResetCount = r.getResetCount();
                            resetLocalBoardUI();
                        }
                        List<Integer> firebaseBoard = r.getBoard();
                        if(firebaseBoard != null){
                            mm.setBoard(mm.ArrayToGrid(firebaseBoard));
                        }
                        List<Integer> matched = r.getMatchedCards();
                        List<Integer> revealed = r.getRevealedCards();
                        for (int i = 0; i < 4; i++) {
                            for (int j = 0; j < 5; j++) {
                                int test = i * 5 + j;
                                if (matched != null && matched.contains(test)) {
                                    cardButtons[i][j].setVisibility(View.INVISIBLE);
                                    cardButtons[i][j].setClickable(false);
                                }
                                else if(revealed != null && revealed.contains(test)){
                                    imgIndex = mm.getImageIndex(i, j);
                                    int imgID = cards[imgIndex];
                                    cardButtons[i][j].setImageResource(imgID);
                                    cardButtons[i][j].setClickable(false);
                                    popSound();
                                }
                                else
                                {
                                    cardButtons[i][j].setVisibility(View.VISIBLE);
                                    cardButtons[i][j].setImageResource(R.drawable.back);
                                    cardButtons[i][j].setClickable(r.getTurn() == playerNum);
                                }
                            }
                        }
                        if(mm.checkFinish((r.getP1Score() + r.getP2Score())))
                        {
                            p1Score.setText(String.valueOf(r.getP1Score()));
                            p2Score.setText(String.valueOf(r.getP2Score()));
                            tv_player1.setTextColor(Color.BLACK);
                            p1Score.setTextColor(Color.BLACK);
                            tv_player2.setTextColor(Color.BLACK);
                            p2Score.setTextColor(Color.BLACK);
                            img_gameOver.setVisibility(View.VISIBLE);
                            if(getWinner(r) == 2)
                                txt_help.setText("Tie!");
                            else if(getWinner(r) == 1)
                                txt_help.setText(r.getPlayer2() + " Won!");
                            else
                                txt_help.setText(r.getPlayer1() + " Won!");
                        }
                        else
                        {
                            if(playerNum == 0){
                                tv_player1.setText(name1);
                                name2 = r.getPlayer2();
                                tv_player2.setText(name2);
                            }
                            else
                            {
                                tv_player2.setText(name1);
                                name2 = r.getPlayer1();
                                tv_player1.setText(name2);
                            }
                            p1Score.setText(String.valueOf(r.getP1Score()));
                            p2Score.setText(String.valueOf(r.getP2Score()));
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

    private void popSound() {
        if (soundPool != null && popSoundId != 0) {
            soundPool.play(popSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    private Integer getWinner(Room r) {
        if(r.getP1Score() > r.getP2Score())
            return 0;
        else if(r.getP1Score() < r.getP2Score())
            return 1;
        return 2;
    }

    public void resetGame() {
        DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if (r!= null)
                {
                    int nextResetCount = r.getResetCount() + 1;
                    lastSeenResetCount = nextResetCount;

                    roomRef.child("p1Score").setValue(0);
                    roomRef.child("p2Score").setValue(0);
                    roomRef.child("turn").setValue(0);
                    mm.shuffleBoard();
                    roomRef.child("board").setValue(mm.GridToArray());
                    roomRef.child("resetCount").setValue(nextResetCount);
                    roomRef.child("matchedCards").setValue(new ArrayList<Integer>());
                    roomRef.child("revealedCards").setValue(new ArrayList<Integer>());

                    resetLocalBoardUI();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void resetLocalBoardUI() {
        handler.removeCallbacksAndMessages(null);
        clicks = 0;
        currentIndex = -1;
        currentI = -1;
        currentJ = -1;
        isBusy = false;

        img_gameOver.setVisibility(View.GONE);
        p1Score.setText("0");
        p2Score.setText("0");

        tv_player1.setTextColor(Color.BLUE);
        p1Score.setTextColor(Color.BLUE);
        tv_player2.setTextColor(Color.BLACK);
        p2Score.setTextColor(Color.BLACK);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                cardButtons[i][j].setImageResource(R.drawable.back);
                cardButtons[i][j].setVisibility(View.VISIBLE);
                cardButtons[i][j].setClickable(true);
            }
        }
    }

    @Override
    public void onClick(View v) {
        if(v == btn_back){
            finish();
        }
        else if(v == btn_reset){
            resetGame();
        }
        else if(v == btn_scores){
            Intent intent = new Intent(Memory.this, MemoryLeaderboard.class);
            startActivity(intent);
        }
        else
        {
            if (isBusy)
                return;
            for (int i = 0; i < 4; i++)
            {
                for (int j = 0; j < 5; j++)
                {
                    if (v == cardButtons[i][j])
                    {
                        clicks++;
                        imgIndex = flipImage(i, j);
                        if (clicks == 1)
                        {
                            currentIndex = imgIndex;
                            currentI = i;
                            currentJ = j;
                        }
                        if (clicks == 2)
                        {
                            clicks = 0;
                            isBusy = true;
                            boolean b = (imgIndex == currentIndex);
                            currentIndex = -1;
                            if (b)
                                sameImage(i, j);
                            else
                                differentImage(i, j);
                        }
                    }
                }
            }
        }
    }

    public void sameImage(int i, int j)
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
                if (r!= null)
                {
                    r.getMatchedCards().add(currentI * 5 + currentJ);
                    r.getMatchedCards().add(i * 5 + j);
                    roomRef.child("matchedCards").setValue(r.getMatchedCards());

                    int newP1Score = r.getP1Score();
                    int newP2Score = r.getP2Score();

                    if (r.getTurn() == 0) {
                        newP1Score++;
                        roomRef.child("p1Score").setValue(newP1Score);
                    } else {
                        newP2Score++;
                        roomRef.child("p2Score").setValue(newP2Score);
                    }

                    p1Score.setText(String.valueOf(newP1Score));
                    p2Score.setText(String.valueOf(newP2Score));

                    int tmpi = i;
                    int tmpj = j;
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            cardButtons[tmpi][tmpj].setVisibility(View.INVISIBLE);
                            cardButtons[currentI][currentJ].setVisibility(View.INVISIBLE);
                            isBusy = false;
                        }
                    }, 500);
                    finishGame(newP1Score, newP2Score);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    public int flipImage(int i, int j)
    {
        imgIndex = mm.getImageIndex(i, j);
        int imgID = cards[imgIndex];
        cardButtons[i][j].setImageResource(imgID);
        cardButtons[i][j].setClickable(false);
        popSound();
        DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addListenerForSingleValueEvent(new ValueEventListener()
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                if (!snapshot.exists()) {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if(r != null)
                {
                    r.getRevealedCards().add(i * 5 + j);
                    roomRef.child("revealedCards").setValue(r.getRevealedCards());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        return imgIndex;
    }

    public void differentImage(int i, int j)
    {
        DatabaseReference roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addListenerForSingleValueEvent(new ValueEventListener()
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                if (!snapshot.exists()) {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if(r != null)
                {
                    int tmpi = i;
                    int tmpj = j;
                    handler.postDelayed(new Runnable(){
                        @Override
                        public void run() {
                            cardButtons[tmpi][tmpj].setImageResource(R.drawable.back);
                            cardButtons[tmpi][tmpj].setClickable(true);
                            cardButtons[currentI][currentJ].setImageResource(R.drawable.back);
                            cardButtons[currentI][currentJ].setClickable(true);
                            roomRef.child("revealedCards").setValue(new ArrayList<Integer>());
                            switchColors();
                            if(r.getTurn() == 0)
                                roomRef.child("turn").setValue(1);
                            else
                                roomRef.child("turn").setValue(0);
                            isBusy = false;
                        }
                    },1000);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

    }

    public void switchColors(){
        if (tv_player1.getCurrentTextColor() == Color.BLUE)
        {
            tv_player1.setTextColor(Color.BLACK);
            p1Score.setTextColor(Color.BLACK);
            tv_player2.setTextColor(Color.BLUE);
            p2Score.setTextColor(Color.BLUE);
        }
        else
        {
            tv_player1.setTextColor(Color.BLUE);
            p1Score.setTextColor(Color.BLUE);
            tv_player2.setTextColor(Color.BLACK);
            p2Score.setTextColor(Color.BLACK);
        }
    }
    public void finishGame(int finalP1Score, int finalP2Score)
    {
        if (mm.checkFinish(finalP1Score + finalP2Score))
        {
            handler.postDelayed(new Runnable()
            {
                @Override
                public void run() {
                    img_gameOver.setVisibility(View.VISIBLE);
                }
            },500);

            int winner;
            if (finalP1Score > finalP2Score) {
                winner = 0;
            } else if (finalP1Score < finalP2Score) {
                winner = 1;
            } else {
                winner = 2;
            }

            if (winner == playerNum) {
                updateWin(name1);
            }
        }
    }
    public void updateWin(String name)
    {
        DatabaseReference LeaderRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
        LeaderRef.addListenerForSingleValueEvent(new ValueEventListener()
         {
             @Override
             public void onDataChange(@NonNull DataSnapshot snapshot)
             {
                 if (snapshot.exists())
                 {
                     Player p = snapshot.getValue(Player.class);
                     if(p != null)
                     {
                         int newScore = p.getCardScore() + 1;
                         LeaderRef.child("cardScore").setValue(newScore);
                     }
                 }
             }
             @Override
             public void onCancelled(@NonNull DatabaseError error) {
             }
         });
    }
}