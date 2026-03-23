package com.snakeladder;

import com.snakeladder.enums.DifficultyLevel;
import com.snakeladder.factory.GameFactory;
import com.snakeladder.model.Game;
import com.snakeladder.service.GameService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════╗");
        System.out.println("║   SNAKES & LADDERS SETUP     ║");
        System.out.println("╚══════════════════════════════╝");

        int n = 0;
        while (n < 2) {
            System.out.print("Enter board size n (board will be n×n, min 2): ");
            try {
                n = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
            }
            if (n < 2)
                System.out.println("  ✗ n must be at least 2.");
        }

        int numPlayers = 0;
        while (numPlayers < 2) {
            System.out.print("Enter number of players (min 2): ");
            try {
                numPlayers = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
            }
            if (numPlayers < 2)
                System.out.println("  ✗ Need at least 2 players.");
        }

        DifficultyLevel level = null;
        while (level == null) {
            System.out.print("Enter difficulty level (easy/hard): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                level = DifficultyLevel.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("  ✗ Please enter 'easy' or 'hard'.");
            }
        }

        System.out.println();

        GameFactory factory = new GameFactory();
        Game game = factory.createGame(n, numPlayers, level);
        GameService service = new GameService();
        service.startGame(game);

        scanner.close();
    }
}
