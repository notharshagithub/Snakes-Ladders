package com.snakeladder.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Board {
    private final int size;
    private final int totalCells;

    private final Map<Integer, Snake> snakeMap;
    private final Map<Integer, Ladder> ladderMap;

    public Board(int n, List<Snake> snakes, List<Ladder> ladders) {
        this.size = n;
        this.totalCells = n * n;
        this.snakeMap = new HashMap<>();
        this.ladderMap = new HashMap<>();

        for (Snake s : snakes)
            snakeMap.put(s.getHead(), s);
        for (Ladder l : ladders)
            ladderMap.put(l.getStart(), l);
    }

    public int getSize() {
        return size;
    }

    public int getTotalCells() {
        return totalCells;
    }

    public Snake getSnakeAt(int pos) {
        return snakeMap.get(pos);
    }

    public Ladder getLadderAt(int pos) {
        return ladderMap.get(pos);
    }

    public Map<Integer, Snake> getSnakeMap() {
        return Collections.unmodifiableMap(snakeMap);
    }

    public Map<Integer, Ladder> getLadderMap() {
        return Collections.unmodifiableMap(ladderMap);
    }
}
