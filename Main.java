package project_2;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        String fileName = "input.xlsx";
        if (args.length > 0) {
            fileName = args[0];
        }


        ArrayList<Player> players = loadPlayers(fileName);
        while (players == null || players.isEmpty()) {
            System.out.println("File could not be read: " + fileName);
            System.out.print("Enter the file path (.xlsx or .csv): ");
            fileName = scanner.nextLine().trim().replace("\"", "");
            players = loadPlayers(fileName);
        }
        System.out.println("File is read.");


        ArrayList<Integer> positionList = new ArrayList<>();
        for (Player p : players) {
            if (!positionList.contains(p.position)) {
                positionList.add(p.position);
            }
        }
        Collections.sort(positionList);

        ArrayList<ArrayList<Player>> allGroups = new ArrayList<>();
        for (int i = 0; i < positionList.size(); i++) {
            allGroups.add(new ArrayList<>());
        }
        for (Player p : players) {
            int index = positionList.indexOf(p.position);
            allGroups.get(index).add(p);
        }
        int x = readNumber(scanner, "Enter the amount to spend (X): ");
        int n = readNumber(scanner, "Enter the number of the positions (N): ");
        int k = readNumber(scanner, "Enter the number of the available players for each position (K): ");

        if (n > allGroups.size()) {
            System.out.println("There are only " + allGroups.size() + " positions in the file, N = " + allGroups.size() + " is used.");
            n = allGroups.size();
        }

        ArrayList<ArrayList<Player>> groups = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ArrayList<Player> list = new ArrayList<>();
            ArrayList<Player> group = allGroups.get(i);
            for (int j = 0; j < k && j < group.size(); j++) {
                list.add(group.get(j));
            }
            groups.add(list);
        }

        System.out.println("Processing...");
        System.out.println();

        long start = System.nanoTime();
        ArrayList<Player> dpResult = DynamicProgramming.solve(groups, x);
        long dpTime = System.nanoTime() - start;

        start = System.nanoTime();
        ArrayList<Player> greedyResult = Greedy.solve(groups, x);
        long greedyTime = System.nanoTime() - start;

        System.out.println("DP results:");
        printResult(dpResult);
        System.out.println("Running time: " + (dpTime / 1000000.0) + " ms");
        System.out.println();

        System.out.println("Greedy Approach results:");
        printResult(greedyResult);
        System.out.println("Running time: " + (greedyTime / 1000000.0) + " ms");
    }


    public static ArrayList<Player> loadPlayers(String fileName) {
        try {
            if (fileName.toLowerCase().endsWith(".xlsx")) {
                return ExcelReader.read(fileName);
            } else {
                return readFile(fileName);
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static ArrayList<Player> readFile(String fileName) throws IOException {
        ArrayList<Player> players = new ArrayList<>();
        BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8));

        String line;
        while ((line = br.readLine()) != null) {
            line = line.replace("﻿", "").trim(); // CSV UTF-8 files can start with a BOM
            if (line.isEmpty()) {
                continue;
            }


            String[] parts;
            if (line.contains(";")) {
                parts = line.split(";");
            } else if (line.contains("\t")) {
                parts = line.split("\t");
            } else {
                parts = line.split(",");
            }
            if (parts.length < 4) {
                continue;
            }

            try {
                String name = parts[0].replace("\"", "").trim();
                int position = toInt(parts[1]);
                int rating = toInt(parts[2]);
                int price = toInt(parts[3]);
                players.add(new Player(name, position, rating, price));
            } catch (NumberFormatException e) {
            }
        }
        br.close();
        return players;
    }

    public static int toInt(String s) {
        return Integer.parseInt(s.replace("\"", "").trim());
    }

    public static int readNumber(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(input);
                if (number >= 0) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // wrong input, ask again
            }
            System.out.println("Please enter a positive integer.");
        }
    }

    public static void printResult(ArrayList<Player> selected) {
        int totalRating = 0;
        int totalCost = 0;
        for (Player p : selected) {
            totalRating += p.rating;
            totalCost += p.price;
        }
        System.out.println("Total ratings : " + totalRating);
        System.out.println("Total cost: " + totalCost);
        System.out.println("Players:");
        for (int i = 0; i < selected.size(); i++) {
            System.out.println((i + 1) + "-" + selected.get(i).name);
        }
    }
}
