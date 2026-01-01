import java.io.*;
import java.util.*;

class Player implements Serializable {
    String playerName;
    int playerMoney;
    int playerLocation;
    boolean inJail;
    int doubleRolls;

    public Player(String playerName, int playerMoney) {
        this.playerName = playerName;
        this.playerMoney = playerMoney;
        playerLocation = 0;
        inJail = false;
        doubleRolls = 0;
    }

    public String toString(ArrayList<Property> allProperties) {
        String locationName = allProperties.get(playerLocation).property;
        return playerName + " Money: $" + playerMoney + ", Location: " + locationName +
                (inJail ? " (In Jail)" : "");
    }
}

class Property implements Serializable {
    String property;
    int costProperty;
    int rentProperty;
    Player ownerPlayer;
    int houses;
    boolean hotel;

    public Property(String property, int costProperty, int rentProperty) {
        this.property = property;
        this.costProperty = costProperty;
        this.rentProperty = rentProperty;
        ownerPlayer = null;
        houses = 0;
        hotel = false;
    }

    int currentRent() {
        if (hotel) return rentProperty * 6;
        return rentProperty * (1 + houses);
    }

    public String toString() {
        String x = property + " (Cost: $" + costProperty + ", Rent: $" + rentProperty +
                ", Owner: " + (ownerPlayer != null ? ownerPlayer.playerName : "None") + ")";
        if (ownerPlayer != null) {
            if (hotel) x += " (Hotel)";
            else if (houses > 0) x += " (" + houses + " Houses)";
        }
        return x;
    }
}

class Board implements Serializable {
    ArrayList<Property> allProperties;
    ArrayList<Player> allPlayers;
    int playerTurn;
    static final int goBonus = 200;
    static final int jailTax = 50;
    static final int houseCost = 100;
    static final int hotelCost = 200;
    static final int jailIndex = 0;
    transient Random rand;

    public Board() {
        allProperties = new ArrayList<>();
        allPlayers = new ArrayList<>();
        playerTurn = 0;
        rand = new Random();
    }

    private int[] rollDice() {
        int dice1 = rand.nextInt(6) +1;
        int dice2 = rand.nextInt(6) +1;
        return new int[]{dice1, dice2};
    }

    private Property byName(String name) {
        for (Property p : allProperties) if (p.property.equals(name)) return p;
        return null;
    }

    private boolean ownsSet(Player pl, String[] names) {
        for (String n : names) {
            Property p = byName(n);
            if (p == null || p.ownerPlayer != pl) return false;
        }
        return true;
    }

    private String[] setFor(Property p) {
        String[] a = new String[]{"Old Kent Road","Pall Mall"};
        String[] b = new String[]{"Trafalgar Square","Park Lane"};
        for (String s : a) if (s.equals(p.property)) return a;
        for (String s : b) if (s.equals(p.property)) return b;
        return null;
    }

    private boolean allHaveFourHouses(String[] names) {
        for (String n : names) {
            Property p = byName(n);
            if (p == null || p.houses < 4) return false;
        }
        return true;
    }

    private void tryBuildOn(Property landed, Player player) {
        if (landed.ownerPlayer != player) return;
        String[] set = setFor(landed);
        if (set == null) return;
        if (!ownsSet(player, set)) return;
        if (!landed.hotel) {
            if (landed.houses < 4) {
                if (player.playerMoney >= houseCost) {
                    player.playerMoney -= houseCost;
                    landed.houses += 1;
                    System.out.println(player.playerName + " built a house on " + landed.property + " for $" + houseCost);
                }
            } else if (allHaveFourHouses(set)) {
                if (player.playerMoney >= hotelCost) {
                    player.playerMoney -= hotelCost;
                    landed.hotel = true;
                    System.out.println(player.playerName + " built a hotel on " + landed.property + " for $" + hotelCost);
                }
            }
        }
    }

    private void movePlayer(Player player, int steps) {
        player.playerLocation += steps;
        if (player.playerLocation >= allProperties.size()) {
            player.playerLocation %= allProperties.size();
            player.playerMoney += goBonus;
            System.out.println(player.playerName + " has passed GO! +$" + goBonus);
        }

        Property landed = allProperties.get(player.playerLocation);
        System.out.println(player.playerName + " landed on " + landed.property);

        if (landed.ownerPlayer == null) {
            if (player.playerMoney >= landed.costProperty) {
                player.playerMoney -= landed.costProperty;
                landed.ownerPlayer = player;
                System.out.println(player.playerName + " bought " + landed.property + " for $" + landed.costProperty);
            } else
                System.out.println(player.playerName + " can't afford " + landed.property);
        }
        else if (landed.ownerPlayer != player) {
            int rent = landed.currentRent();
            player.playerMoney -= rent;
            landed.ownerPlayer.playerMoney += rent;
            System.out.println(player.playerName + " paid $" + rent + " rent to " + landed.ownerPlayer.playerName);
        } else {
            tryBuildOn(landed, player);
        }

        if (player.playerMoney < 0) {
            System.out.println(player.playerName + " has gone bankrupt!");
            for (Property p : allProperties)
                if (p.ownerPlayer == player)
                    p.ownerPlayer = null;
            player.playerMoney = 0;
        }
    }

    private void handleJail(Player player) {
        if (player.inJail) {
            if (player.playerMoney >= jailTax) {
                player.playerMoney -= jailTax;
                player.inJail = false;
                player.doubleRolls = 0;
                System.out.println(player.playerName + " paid $" + jailTax + " to get out of jail.");
            } else
                System.out.println(player.playerName + " cannot pay to get out of jail.");
        }
    }

    public void takeTurnInteractive(Scanner sc) {
        Player player = allPlayers.get(playerTurn);
        handleJail(player);

        if (!player.inJail) {
            System.out.println("\n" + player.playerName + ", press enter to roll dice:");
            sc.nextLine();

            int[] dice = rollDice();
            int dice1 = dice[0], dice2 = dice[1];
            System.out.println(player.playerName + " rolls both dice: " + dice1 + " + " + dice2 + " = " + (dice1 + dice2));

            movePlayer(player, dice1 + dice2);

            if (dice1 == dice2) {
                player.doubleRolls++;
                System.out.println(player.playerName + " has rolled double! (" + player.doubleRolls + " in a row)");
                if (player.doubleRolls == 3) {
                    player.inJail = true;
                    player.playerLocation = jailIndex;
                    player.doubleRolls = 0;
                    System.out.println(player.playerName + " has rolled double 3 times! " + player.playerName + " has to go to jail.");
                } else
                    takeTurnInteractive(sc);
            } else
                player.doubleRolls = 0;
        }

        printBoardStatus();
        playerTurn = (playerTurn +1) % allPlayers.size();
    }

    private void printBoardStatus() {
        System.out.println("\nBoard Status:");
        for (Property p : allProperties)
            System.out.println(p);
        System.out.println("\nPlayers:");
        for (Player p : allPlayers)
            System.out.println(p.toString(allProperties));
        System.out.println();
    }

    public void saveGame(String filename) throws IOException {
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename));
        out.writeObject(this);
        out.close();
        System.out.println("Game is saved to " + filename);
    }

    public static Board loadGame(String filename) throws IOException, ClassNotFoundException {
        ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename));
        Board board = (Board) in.readObject();
        in.close();
        board.rand = new Random();
        System.out.println("Game is loaded from " + filename);
        return board;
    }

    public String takeTurnUI() {
        String log = "";
        Player player = allPlayers.get(playerTurn);
        handleJail(player);

        if (!player.inJail) {
            int[] dice = rollDice();
            int d1 = dice[0], d2 = dice[1];
            log = log + player.playerName + " rolled a " + d1 + " + " + d2 + " = " + (d1 + d2) + "\n";

            int beforeMoney = player.playerMoney;
            int beforePos = player.playerLocation;

            movePlayer(player, d1 + d2);

            Property nowOn = allProperties.get(player.playerLocation);
            if (player.playerLocation != beforePos)
                log = log + player.playerName + " landed on " + nowOn.property + ".\n";

            if (player.playerMoney != beforeMoney) {
                log = log + player.playerName + " now has $" + player.playerMoney + "\n";
            }

            if (d1 == d2) {
                player.doubleRolls++;
                log = log + player.playerName + " rolled doubles! (" + player.doubleRolls + " in a row)\n";
                if (player.doubleRolls == 3) {
                    player.inJail = true;
                    player.playerLocation = jailIndex;
                    player.doubleRolls = 0;
                    log = log + player.playerName + " rolled doubles three times! " + player.playerName + " is sent to jail.\n";
                } else {
                    log = log + player.playerName + " gets another turn\n";
                    log = log + takeTurnUI();
                    return log;
                }
            } else
                player.doubleRolls = 0;
        } else
            log = log + player.playerName + " is still in jail\n";

        playerTurn = (playerTurn +1) % allPlayers.size();
        return log;
    }

    public String snapshot() {
        String s = "";
        s = s + "Current Board:\n";
        for (Property p : allProperties)
            s = s + "- " + p.toString() + "\n";
        s = s + "\nPlayers:\n";
        for (Player p : allPlayers)
            s = s + "- " + p.toString(allProperties) + "\n";
        return s;
    }
}

public class Monopoly {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Board board = new Board();

        board.allProperties.add(new Property("Old Kent Road", 60, 2));
        board.allProperties.add(new Property("Pall Mall", 60, 4));
        board.allProperties.add(new Property("Trafalgar Square", 400, 50));
        board.allProperties.add(new Property("Park Lane", 350, 35));

        board.allPlayers.add(new Player("Player 1", 1500));
        board.allPlayers.add(new Player("Player 2", 1500));

        boolean gameRunning = true;
        while (gameRunning) {
            board.takeTurnInteractive(sc);
            System.out.println("To save type 'save', 'quit' to exit, or hit enter to continue:");
            String input = sc.nextLine().trim().toLowerCase();
            if (input.equals("save")) {
                board.saveGame("monopolySave.dat");
            } else if (input.equals("quit")) gameRunning = false;
        }

        sc.close();
    }
}


