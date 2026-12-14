package com.example.eggproject;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String roomId;
    private String player1;
    private String player2;
    private int eggCount;
    private int p1Score;
    private int p2Score;
    private String status;
    private String game;
    private int turn;
    private ArrayList<Integer> board;
    private ArrayList<Integer> matchedCards;
    private ArrayList<Integer> revealedCards;
    private int resetCount = 0;

    public Room() {
        this.board = new ArrayList<>();
        this.matchedCards = new ArrayList<>();
        this.revealedCards = new ArrayList<>();
    }

    public Room(String roomId, String player1, String player2, int eggCount, String status, String game) {
        this.roomId = roomId;
        this.player1 = player1;
        this.player2 = player2;
        this.eggCount = eggCount;
        this.status = status;
        this.game = game;
        this.turn = 0;
        this.p1Score = 0;
        this.p2Score = 0;
        this.matchedCards  = new ArrayList<>();
        this.revealedCards = new ArrayList<>();
    }
    public int getResetCount() {
        return resetCount;
    }
    public ArrayList<Integer> getBoard(){
        return board;
    }
    public ArrayList<Integer> getMatchedCards(){
        if (matchedCards == null) {
            matchedCards = new ArrayList<>();
        }
        return matchedCards;
    }
    public ArrayList<Integer> getRevealedCards(){
        if (revealedCards == null) {
            revealedCards = new ArrayList<>();
        }
        return revealedCards;
    }
    public  int getTurn()
    {
        return turn;
    }
    public String getRoomId()
    {
        return roomId;
    }
    public String getPlayer1(){
        return player1;
    }
    public String getPlayer2(){
        return player2;
    }
    public int getP1Score(){
        return p1Score;
    }
    public int getP2Score(){
        return p2Score;
    }
    public String getGame(){
        return game;
    }
    public String getStatus(){
        return status;
    }
    public int getEggCount(){
        return eggCount;
    }
    public void setRoomId(String roomId){
        this.roomId = roomId;
    }
    public void setResetCount(int resetCount) {
        this.resetCount = resetCount;
    }
    public void setBoard(ArrayList<Integer> board){
        this.board = board;
    }
    public void setMatchedCards(ArrayList<Integer> matchedCards){
        this.matchedCards = matchedCards;
    }
    public void setRevealedCards(ArrayList<Integer> revealedCards){
        this.revealedCards = revealedCards;
    }
    public void setGame(String game){
        this.game = game;
    }
    public void setPlayer1(String player1){
        this.player1 = player1;
    }
    public void setPlayer2(String player2){
        this.player2 = player2;
    }
    public void setP1Score(int p1Score){
        this.p1Score = p1Score;
    }
    public void setP2Score(int p2Score){
        this.p2Score = p2Score;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public void setEggCount(int eggCount){
        this.eggCount = eggCount;
    }
    public  void setTurn(int turn){
        this.turn = turn;
    }
}
