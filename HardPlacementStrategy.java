package com.snakeladder.strategy;

import com.snakeladder.model.Ladder;
import com.snakeladder.model.Snake;

import java.util.*;

public class HardPlacementStrategy implements BoardPlacementStrategy {

    private static final double SNAKE_DROP_RATIO = 0.40;
    private static final double LADDER_CLIMB_RATIO = 0.10;

    @Override
    public List<Snake> placeSnakes(int n) {
        int total = n * n;
        int count = n;
        Set<Integer> used = new HashSet<>();
        List<Snake> snakes = new ArrayList<>();
        Random rng = new Random();
        int minDrop = Math.max(2, (int) (total * SNAKE_DROP_RATIO));

        int attempts = 0;
        while (snakes.size() < count && attempts < 100_000) {
            attempts++;
            int minHead = minDrop + 1;
            if (minHead >= total)
                break;
            int head = minHead + rng.nextInt(total - minHead);
            if (head == total)
                head = total - 1;
            if (head < minHead)
                continue;
            if (used.contains(head))
                continue;

            int maxTail = head - minDrop;
            if (maxTail < 1)
                continue;
            int tail = 1 + rng.nextInt(maxTail);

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
        int maxClimb = Math.max(2, (int) (total * LADDER_CLIMB_RATIO));

        int attempts = 0;
        while (ladders.size() < count && attempts < 100_000) {
            attempts++;
            int maxStart = total - 2;
            if (maxStart < 1)
                break;
            int start = 1 + rng.nextInt(maxStart);
            if (used.contains(start))
                continue;

            int minEnd = start + 1;
            int maxEnd = Math.min(total, start + maxClimb);
            if (minEnd > maxEnd)
                continue;
            int end = minEnd + rng.nextInt(maxEnd - minEnd + 1);

            if (used.contains(end))
                continue;
            used.add(start);
            used.add(end);
            ladders.add(new Ladder(start, end));
        }
        return ladders;
    }
}
