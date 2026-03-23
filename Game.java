package com.snakeladder.model;

import com.snakeladder.enums.DifficultyLevel;
import com.snakeladder.enums.GameStatus;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Game {
    private final Board board;
    private final Dice dice;
    private final List<Player> allPlayers;
    private final Queue<Player> turnQueue;
    private final DifficultyLevel difficultyLevel;
    private GameStatus status;
    private int finishRank;

    public Game(Board board, Dice dice, List<Player> players, DifficultyLevel level) {
        this.board = board;
        this.dice = dice;
        this.allPlayers = players;
        this.turnQueue = new LinkedList<>(players);
        this.difficultyLevel = level;
        this.status = GameStatus.NOT_STARTED;
        this.finishRank = 1;
    }

    public Board getBoard() {
        return board;
    }

    public Dice getDice() {
        return dice;
    }

    public List<Player> getAllPlayers() {
        return allPlayers;
    }

    public Queue<Player> getTurnQueue() {
        return turnQueue;
    }

    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus s) {
        this.status = s;
    }

    public int nextRank() {
        return finishRank++;
    }
}
