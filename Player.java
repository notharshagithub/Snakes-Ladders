package com.snakeladder.model;

public class Player {
    private final String name;
    private int position;
    private boolean active;
    private int rank;

    public Player(String name) {
        this.name = name;
        this.position = 0;
        this.active = true;
        this.rank = 0;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    public int getRank() {
        return rank;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public void finish(int rank) {
        this.active = false;
        this.rank = rank;
    }

    @Override
    public String toString() {
        return name + "(pos=" + position + ")";
    }
}
