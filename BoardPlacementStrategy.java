package com.snakeladder.strategy;

import com.snakeladder.model.Ladder;
import com.snakeladder.model.Snake;

import java.util.List;

public interface BoardPlacementStrategy {
    List<Snake> placeSnakes(int n);

    List<Ladder> placeLadders(int n);
}
