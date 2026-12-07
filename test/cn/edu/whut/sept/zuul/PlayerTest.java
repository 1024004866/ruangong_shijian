package cn.edu.whut.sept.zuul;

/**
 * Exercises player inventory and room state without external test dependencies.
 */
public class PlayerTest {
    public static void main(String[] args) {
        Room start = new Room("at the start");
        Player player = new Player("Explorer", start, 5);
        Item map = new Item("map", "a map", 1);
        Item laptop = new Item("laptop", "a laptop", 4);
        Item coin = new Item("coin", "a coin", 1);

        check(player.getName().equals("Explorer") && player.getCurrentRoom() == start, "initial state");
        check(player.takeItem(map) && player.takeItem(laptop), "take within capacity");
        check(player.getTotalWeight() == 5 && !player.takeItem(coin), "capacity limit");
        check(!player.takeItem(map), "duplicate item");
        check(player.dropItem("map") == map && player.getTotalWeight() == 4, "drop one item");
        check(player.dropAll().size() == 1 && player.getTotalWeight() == 0, "drop all items");

        Room next = new Room("in the next room");
        player.moveTo(next);
        check(player.getCurrentRoom() == next, "move player");
        check(start.addItem(map) && !start.addItem(map) && start.getTotalItemWeight() == 1,
                "room rejects duplicate item");
        check(start.removeItem("map") == map && start.getItem("map") == null, "remove room item");
        System.out.println("9 unit tests passed");
    }

    private static void check(boolean condition, String caseName) {
        if (!condition) {
            throw new AssertionError(caseName);
        }
    }
}
