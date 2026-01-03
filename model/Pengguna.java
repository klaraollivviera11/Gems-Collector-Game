package model;

public class Pengguna{
    private String username;
    private int score;
    private int count;

    public Pengguna(){
        //konstruktor
    }

    public void setUsername(String username){
        //mengset username pengguna
        this.username = username;
    }

    public String getUsername(){
        //mengembalikan username pengguna
        return this.username;
    }

    public void setScore(int score){
        //mengeset score pengguna
        this.score = score;
    }

    public int getScore(){
        //mengembalikan score pengguna
        return this.score;
    }

    public void setCount(int count){
        //mengeset count pengguna
        this.count = count;
    }

    public int getCount(){
        //mengembalikan count pengguna
        return this.count;
    }
}