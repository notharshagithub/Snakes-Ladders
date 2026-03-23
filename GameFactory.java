package com.snakeladder.factory;

import com.snakeladder.enums.DifficultyLevel;
import com.snakeladder.model.*;
import com.snakeladder.strategy.BoardPlacementStrategy;
import com.snakeladder.strategy.EasyPlacementStrategy;
import com.snakeladder.strategy.HardPlacementStrategy;

import java.util.ArrayList;
import java.util.List;

public class GameFactory {

    public Game createGame(int n, int numPlayers, DifficultyLevel level) {
        BoardPlacementStrategy strategy = selectStrategy(level);

        List<Snake> snakes = strategy.placeSnakes(n);
        List<Ladder> ladders = strategy.placeLadders(n);

        Board board = new Board(n, snakes, ladders);

        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= numPlayers; i++) {
            players.add(new Player("Player-" + i));
        }

        Dice dice = new Dice();

        return new Game(board, dice, players, level);
    }

    private BoardPlacementStrategy selectStrategy(DifficultyLevel level) {
        return switch (level) {
            case EASY -> new EasyPlacementStrategy();
            case HARD -> new HardPlacementStrategy();
        };
    }
}
