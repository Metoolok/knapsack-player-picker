package project_2;

import java.util.ArrayList;
import java.util.Collections;

public class DynamicProgramming {


    public static ArrayList<Player> solve(ArrayList<ArrayList<Player>> groups, int budget) {
        int n = groups.size();

        int maxNeeded = 0;
        for (int i = 0; i < n; i++) {
            int maxPrice = 0;
            for (Player p : groups.get(i)) {
                if (p.price > maxPrice) {
                    maxPrice = p.price;
                }
            }
            maxNeeded += maxPrice;
        }
        if (budget > maxNeeded) {
            budget = maxNeeded;
        }


        int[][] dp = new int[n + 1][budget + 1];

        for (int i = 1; i <= n; i++) {
            ArrayList<Player> list = groups.get(i - 1);
            for (int x = 0; x <= budget; x++) {

                dp[i][x] = dp[i - 1][x];

                for (Player p : list) {
                    if (p.price <= x) {
                        int value = dp[i - 1][x - p.price] + p.rating;
                        if (value > dp[i][x]) {
                            dp[i][x] = value;
                        }
                    }
                }
            }
        }


        int x = budget;
        while (x > 0 && dp[n][x - 1] == dp[n][budget]) {
            x--;
        }


        ArrayList<Player> selected = new ArrayList<>();
        for (int i = n; i >= 1; i--) {
            if (dp[i][x] == dp[i - 1][x]) {
                continue; // nobody signed for this position
            }
            for (Player p : groups.get(i - 1)) {
                if (p.price <= x && dp[i - 1][x - p.price] + p.rating == dp[i][x]) {
                    selected.add(p);
                    x = x - p.price;
                    break;
                }
            }
        }

        Collections.reverse(selected);
        return selected;
    }
}
