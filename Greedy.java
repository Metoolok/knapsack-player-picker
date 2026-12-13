package project_2;

import java.util.ArrayList;

public class Greedy {

    public static ArrayList<Player> solve(ArrayList<ArrayList<Player>> groups, int budget) {


        ArrayList<Player> all = new ArrayList<>();
        for (ArrayList<Player> list : groups) {
            all.addAll(list);
        }

        all.sort((a, b) -> {
            double ratioA = (double) a.rating / a.price;
            double ratioB = (double) b.rating / b.price;
            if (ratioA != ratioB) {
                return Double.compare(ratioB, ratioA);
            }
            return b.rating - a.rating;
        });

        ArrayList<Integer> usedPositions = new ArrayList<>();
        ArrayList<Player> chosen = new ArrayList<>();
        int remaining = budget;

        for (Player p : all) {
            if (!usedPositions.contains(p.position) && p.price <= remaining) {
                chosen.add(p);
                usedPositions.add(p.position);
                remaining = remaining - p.price;
            }
        }

        ArrayList<Player> selected = new ArrayList<>();
        for (ArrayList<Player> list : groups) {
            for (Player p : chosen) {
                if (list.contains(p)) {
                    selected.add(p);
                }
            }
        }
        return selected;
    }
}
