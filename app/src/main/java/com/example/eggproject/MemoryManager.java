package com.example.eggproject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MemoryManager {
    private Memory memory;
    private int[][] imageNums;
    public MemoryManager(Memory memory){
        this.memory = memory;
    }
    public int getImageIndex(int i, int j)
    {
        return imageNums[i][j];
    }
    public void shuffleBoard()
    {
        imageNums = new int[4][5];
        ArrayList<Integer> nums = new ArrayList<Integer>();
        for (int i = 0; i <= 9; i++) {
            nums.add(i);
            nums.add(i);
        }
        Random r = new Random();
        int index;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                index = r.nextInt(nums.size());
                imageNums[i][j] = nums.get(index);
                nums.remove(index);
            }
        }
    }
    public ArrayList<Integer> GridToArray(){
        ArrayList<Integer> res = new ArrayList<Integer>();
        for (int i = 0; i < imageNums.length; i++)
        {
            for (int j = 0; j < imageNums[i].length; j++)
            {
                res.add(imageNums[i][j]);
            }
        }
        return res;
    }
    public int[][] ArrayToGrid(List<Integer> board){
        if (board == null || board.size() < 20) {
            return new int[4][5];
        }
        int[][] res = new int[4][5];
        for (int i = 0; i < imageNums.length; i++)
        {
            for (int j = 0; j < imageNums[i].length; j++)
            {
                res[i][j] = board.get(i * 5 + j);
            }
        }
        return res;
    }
    public boolean checkFinish(int pairs)
    {
        return pairs == 10;
    }

    public void setBoard(int[][] ints) {
        this.imageNums = ints;
    }
}
