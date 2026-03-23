package com.snakeladder.service;

import com.snakeladder.enums.GameStatus;
import com.snakeladder.model.*;

import java.util.Queue;

public class GameService {

    public void startGame(Game game) {
        game.setStatus(GameStatus.IN_PROGRESS);
        Board board = game.getBoard();
        Dice dice = game.getDice();
        Queue<Player> queue = game.getTurnQueue();
        int total = board.getTotalCells();

        System.out.println("=".repeat(60));
        System.out.println("  SNAKES & LADDERS  —  " + board.getSize() + "x" + board.getSize()
                + " board  |  " + game.getDifficultyLevel() + " mode");
        System.out.println("=".repeat(60));
        printBoardSummary(board);
        System.out.println();

        while (activeCount(game) >= 2) {
            Player current = queue.poll();

            if (current == null || !current.isActive())
                continue;

            int roll = dice.roll();
            int oldPos = current.getPosition();
            int newPos = oldPos + roll;

            System.out.printf("%-10s rolls %d  |  %d", current.getName(), roll, oldPos);

            if (newPos > total) {
                System.out.printf(" → stays at %d (roll would exceed %d)%n", oldPos, total);
                queue.offer(current);
                continue;
            }

            current.setPosition(newPos);
            System.out.printf(" → %d", newPos);

            Snake snake = board.getSnakeAt(newPos);
            if (snake != null) {
                current.setPosition(snake.getTail());
                System.out.printf(" 🐍 SNAKE! slides to %d", snake.getTail());
            }

            Ladder ladder = board.getLadderAt(newPos);
            if (ladder != null) {
                current.setPosition(ladder.getEnd());
                System.out.printf(" 🪜 LADDER! climbs to %d", ladder.getEnd());
            }

            System.out.println();

            if (current.getPosition() == total) {
                int rank = game.nextRank();
                current.finish(rank);
                System.out.printf("  ★ %s finished! Rank #%d%n%n", current.getName(), rank);
                continue;
            }

            queue.offer(current);
        }

        for (Player p : game.getAllPlayers()) {
            if (p.isActive()) {
                p.finish(game.nextRank());
            }
        }

        game.setStatus(GameStatus.FINISHED);
        printResults(game);
    }

    private long activeCount(Game game) {
        return game.getAllPlayers().stream().filter(Player::isActive).count();
    }

    private void printBoardSummary(Board board) {
        System.out.println("Snakes  (" + board.getSnakeMap().size() + "): ");
        board.getSnakeMap().values().stream()
                .sorted((a, b) -> b.getHead() - a.getHead())
                .forEach(s -> System.out.println("  " + s));

        System.out.println("Ladders (" + board.getLadderMap().size() + "): ");
        board.getLadderMap().values().stream()
                .sorted((a, b) -> a.getStart() - b.getStart())
                .forEach(l -> System.out.println("  " + l));
    }

    private void printResults(Game game) {
        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("  GAME OVER — Final Rankings");
        System.out.println("=".repeat(60));
        game.getAllPlayers().stream()
                .sorted((a, b) -> a.getRank() - b.getRank())
                .forEach(p -> System.out.printf("  #%d  %s%n", p.getRank(), p.getName()));
        System.out.println("=".repeat(60));
    }
}
