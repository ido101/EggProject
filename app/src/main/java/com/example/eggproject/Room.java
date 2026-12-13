package com.example.eggproject;

public class Room {
    private String roomId;
    private String player1;
    private String player2;
    private int eggCount;
    private String status;
    private int turn;

    public Room() { } // חובה עבור Firebase

    public Room(String roomId, String player1, String player2, int eggCount, String status) {
        this.roomId = roomId;
        this.player1 = player1;
        this.player2 = player2;
        this.eggCount = eggCount;
        this.status = status;
        this.turn = 0;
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
    public String getStatus(){
        return status;
    }
    public int getEggCount(){
        return eggCount;
    }
    public void setRoomId(String roomId){
        this.roomId = roomId;
    }
    public void setPlayer1(String player1){
        this.player1 = player1;
    }
    public void setPlayer2(String player2){
        this.player2 = player2;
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
