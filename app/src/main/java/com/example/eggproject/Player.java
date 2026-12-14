package com.example.eggproject;

public class Player implements Comparable<Player> {
    private String name;
    private String password;
    private Integer score;
    private Integer cardScore;

    public Player() {}

    public Player(String name, String password, Integer score, Integer cardsScore){
        this.name = name;
        this.password = password;
        this.score = score;
        this.cardScore = cardsScore;
    }

    public String getName(){
        return this.name;
    }

    public String getPassword(){
        return this.password;
    }

    public int getScore(){
        if(this.score == null)
            this.score = 0;
        return this.score;
    }

    public int getCardScore(){
        if(this.cardScore == null)
            this.cardScore = 0;
        return this.cardScore;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public void setScore(Integer score){
        this.score = score;
    }

    public void setCardScore(Integer cardScore){
        this.cardScore = cardScore;
    }
    
    @Override
    public int compareTo(Player other) {
        return (other.score - this.score);
    }
}
