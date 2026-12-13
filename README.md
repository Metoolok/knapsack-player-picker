# Knapsack Player Selection – Dynamic Programming vs Greedy

AIE 303 – Assignment 2

A Java program that selects football players for a club with a limited budget. It solves the problem with two approaches, **Dynamic Programming** and **Greedy**, and compares their results and running times.

## Problem

- The budget is **X** dollars. Spending more than X is not allowed, spending less is allowed.
- There are **N** positions (goalkeeper, defender, forward, ...) and **K** available players for each position.
- Each player has a **position**, a **rating** and a **price**.
- **At most one** player can be signed for each position. A position can also be left empty.
- **Goal:** maximize the total rating of the signed players without spending more than X.

This is a version of the 0/1 Knapsack problem called the **Multiple-Choice (Grouped) Knapsack**: each position is a group, price is the weight and rating is the value.

## Approaches

### Dynamic Programming (always optimal)

`dp[i][x]` = maximum total rating using only the first `i` positions and spending at most `x` dollars.

```
dp[0][x] = 0
dp[i][x] = max( dp[i-1][x],                                  // sign nobody for position i
                max over p { dp[i-1][x - price(p)] + rating(p) } )   // sign player p (price(p) <= x)
Answer   = dp[N][X]
```

The signed players are found by **backtracking** from `dp[N][x]`, where `x` is the smallest budget that still gives the maximum rating, so no extra money is spent.
The table is built with `X' = min(X, sum of the most expensive player of each position)`, because spending more than that is impossible.

### Greedy (fast, not always optimal)

1. Put all candidate players into one list.
2. Sort them by `rating / price` in decreasing order.
3. Sign a player if his position is still empty and the remaining money is enough.

## Complexity

| | Dynamic Programming | Greedy |
|---|---|---|
| Time | Θ(N · K · X) | Θ(N·K · log(N·K)) |
| Memory | Θ(N · X) | Θ(N · K) |
| Depends on budget X | Yes (pseudo-polynomial) | No |
| Optimal result | Always | Not always |

## Project Structure

| File | Description |
|---|---|
| `Main.java` | Reads X, N, K from the user, groups the players and prints the results |
| `Player.java` | Holds one player's name, position, rating and price |
| `InputReader.java` | Reads the input file (`.xlsx` directly, or CSV UTF-8) |
| `PlayerSelection.java` | Dynamic Programming and Greedy algorithms |

No external libraries are used; the `.xlsx` file is read with the standard Java library (`java.util.zip` + `javax.xml`).

## Input Format

The input file has four columns: **Name, Position, Rating, Price**. The header row is skipped automatically.

```
Name;Position;Rating;Price
Yansı Hilal Çınaroğlu;1;88;10000
Omaç Çıngır;1;90;11250
...
```

- `.xlsx`: read directly, no conversion needed.
- `.csv` / `.txt`: must be saved as **CSV UTF-8** so the Turkish characters are kept. Separators `;`, `,` and TAB are supported.

The program uses the **first N positions** and the **first K players** of each position.

## How to Run

Requires Java 8 or later.

```bash
javac *.java
java Main                 # reads input.xlsx (or input.csv if there is no input.xlsx)
java Main other.xlsx      # reads the given file
```

If the Turkish characters cause a compile error, use `javac -encoding UTF-8 *.java`.

In IntelliJ IDEA, put the input file in the project root (next to `src`, not inside it). To use another file name, write it in **Run → Edit Configurations → Program arguments**.

## Sample Run

```
File is read.
Enter the amount to spend (X): 30000
Enter the number of the positions (N): 4
Enter the number of the available players for each position (K): 3
Processing...

DP results:
Total ratings : 234
Total cost: 29 498
Players:
1-Erhan Çıray (Position: 1, Rating: 77, Price: 9 100)
2-Abdulbaki Çotur (Position: 2, Rating: 78, Price: 9 500)
3-Sömer Demiroğlu (Position: 4, Rating: 79, Price: 10 898)
Running time: 12.713 ms

Greedy Approach results:
Total ratings : 166
Total cost: 19 500
Players:
1-Yansı Hilal Çınaroğlu (Position: 1, Rating: 88, Price: 10 000)
2-Abdulbaki Çotur (Position: 2, Rating: 78, Price: 9 500)
Running time: 0.551 ms
```

## Results

Measured with the given dataset (100 players, 10 positions × 10 players) on OpenJDK 23:

| X / N / K | DP rating / cost | Greedy rating / cost | DP (ms) | Greedy (ms) |
|---|---|---|---|---|
| 30 000 / 4 / 3 | 234 / 29 498 | 166 / 19 500 | 12.713 | 0.551 |
| 60 000 / 6 / 5 | 417 / 59 481 | 390 / 52 898 | 36.091 | 0.598 |
| 100 000 / 6 / 5 | 514 / 84 036 | 465 / 65 148 | 60.085 | 0.914 |
| 80 000 / 10 / 10 | 582 / 79 944 | 572 / 78 231 | 70.755 | 0.837 |
| 120 000 / 10 / 10 | 829 / 119 786 | 799 / 113 981 | 77.377 | 0.872 |

DP found a higher total rating in every test. Greedy was about 23–89 times faster, but by picking cheap players with a good ratio it sometimes cannot afford the remaining positions. In the 30 000 / 4 / 3 test it signs only 2 players.
