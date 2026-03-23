package com.snakeladder.strategy;

import com.snakeladder.model.Ladder;
import com.snakeladder.model.Snake;

import java.util.*;

public class EasyPlacementStrategy implements BoardPlacementStrategy {

    private static final double SNAKE_DROP_RATIO = 0.15;
    private static final double LADDER_CLIMB_RATIO = 0.30;

    @Override
    public List<Snake> placeSnakes(int n) {
        int total = n * n;
        int count = n;
        Set<Integer> used = new HashSet<>();
        List<Snake> snakes = new ArrayList<>();
        Random rng = new Random();
        int maxDrop = Math.max(2, (int) (total * SNAKE_DROP_RATIO));

        int attempts = 0;
        while (snakes.size() < count && attempts < 100_000) {
            attempts++;
            int head = 2 + rng.nextInt(total - 2);
            if (head == total)
                continue;
            if (used.contains(head))
                continue;

            int minTail = Math.max(1, head - maxDrop);
            if (minTail >= head)
                continue;
            int tail = minTail + rng.nextInt(head - minTail);

            if (used.contains(tail))
                continue;
            used.add(head);
            used.add(tail);
            snakes.add(new Snake(head, tail));
        }
        return snakes;
    }

    @Override
    public List<Ladder> placeLadders(int n) {
        int total = n * n;
        int count = n;
        Set<Integer> used = new HashSet<>();
        List<Ladder> ladders = new ArrayList<>();
        Random rng = new Random();
        int minClimb = Math.max(2, (int) (total * LADDER_CLIMB_RATIO));

        int attempts = 0;
        while (ladders.size() < count && attempts < 100_000) {
            attempts++;
            int maxStart = total - minClimb - 1;
            if (maxStart < 1)
                break;
            int start = 1 + rng.nextInt(maxStart);
            if (used.contains(start))
                continue;

            int minEnd = start + minClimb;
            if (minEnd > total)
                continue;
            int end = minEnd + (minEnd < total ? rng.nextInt(total - minEnd + 1) : 0);
            end = Math.min(end, total);

            if (used.contains(end))
                continue;
            used.add(start);
            used.add(end);
            ladders.add(new Ladder(start, end));
        }
        return ladders;
    }
}
