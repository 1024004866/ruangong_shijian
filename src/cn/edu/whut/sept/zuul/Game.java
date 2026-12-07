package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Function;

/**
 * 控制 World of Zuul 游戏的地图、命令循环和玩家当前位置。
 */
public class Game
{
    private Parser parser;
    private Player player;
    private final Deque<Room> roomHistory = new ArrayDeque<>();
    private final Map<String, Function<Command, Boolean>> handlers = new HashMap<>();

    /**
     * 创建游戏，初始化地图、解析器和命令处理方法。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();

        handlers.put("help", command -> {
            printHelp();
            return false;
        });
        handlers.put("go", command -> {
            goRoom(command);
            return false;
        });
        handlers.put("back", command -> {
            goBack(command);
            return false;
        });
        handlers.put("look", command -> {
            look(command);
            return false;
        });
        handlers.put("take", command -> {
            take(command);
            return false;
        });
        handlers.put("drop", command -> {
            drop(command);
            return false;
        });
        handlers.put("items", command -> {
            showItems(command);
            return false;
        });
        handlers.put("quit", this::quit);
    }

    /**
     * 创建五个房间，设置房间之间的出口，并指定起点。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        outside.addItem(new Item("map", "a campus map", 1));
        theater.addItem(new Item("laptop", "a student laptop", 4));
        pub.addItem(new Item("coin", "a commemorative coin", 1));
        lab.addItem(new Item("book", "a programming textbook", 3));

        player = new Player("Explorer", outside, 5);
    }

    /**
     * 输出欢迎信息，随后反复读取并处理命令，直到玩家退出。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 输出游戏说明和起始房间的信息。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 查找并执行命令对应的处理方法。
     *
     * @param command 解析器生成的命令
     * @return 游戏结束时返回 true，否则返回 false
     */
    private boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        Function<Command, Boolean> handler = handlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.apply(command);
    }

    /**
     * 输出游戏说明和当前支持的命令词。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 根据命令中的方向移动到相邻房间；没有对应出口时保持原位。
     *
     * @param command 包含移动方向的命令
     */
    private void goRoom(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(player.getCurrentRoom());
            player.moveTo(nextRoom);
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 沿已走过的路径退回一个房间；没有历史记录时保持原位。
     *
     * @param command 不接受第二个词的回退命令
     */
    private void goBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back takes no direction.");
        }
        else if (roomHistory.isEmpty()) {
            System.out.println("You cannot go back.");
        }
        else {
            player.moveTo(roomHistory.pop());
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 输出当前房间的描述、出口和物品。
     *
     * @param command 不接受第二个词的查看命令
     */
    private void look(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Look takes no argument.");
            return;
        }
        System.out.println(player.getCurrentRoom().getLongDescription());
        System.out.println(player.getCurrentRoom().getItemsDescription());
    }

    /**
     * 从当前房间拾取指定物品，超过负重上限时保持物品位置不变。
     *
     * @param command 带有物品名称的拾取命令
     */
    private void take(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }
        Item item = player.getCurrentRoom().getItem(command.getSecondWord());
        if (item == null) {
            System.out.println("There is no such item here.");
        }
        else if (player.hasItem(item.getName())) {
            System.out.println("You already carry that item.");
        }
        else if (player.getTotalWeight() + item.getWeight() > player.getMaxWeight()) {
            System.out.println("Too heavy to carry.");
        }
        else {
            player.takeItem(item);
            player.getCurrentRoom().removeItem(item.getName());
            System.out.println("Taken: " + item.getName() + ".");
        }
    }

    /**
     * 将一件或全部随身物品放到当前房间。
     *
     * @param command 带物品名称或 all 的丢弃命令
     */
    private void drop(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }
        String name = command.getSecondWord();
        if (name.equals("all")) {
            List<Item> dropped = player.dropAll();
            if (dropped.isEmpty()) {
                System.out.println("You are carrying nothing.");
                return;
            }
            for (Item item : dropped) {
                player.getCurrentRoom().addItem(item);
            }
            System.out.println("Dropped all items.");
        }
        else if (!player.hasItem(name)) {
            System.out.println("You are not carrying that.");
        }
        else if (player.getCurrentRoom().getItem(name) != null) {
            System.out.println("This room already has that item.");
        }
        else {
            Item item = player.dropItem(name);
            player.getCurrentRoom().addItem(item);
            System.out.println("Dropped: " + name + ".");
        }
    }

    /**
     * 输出当前房间与玩家背包中的物品和重量。
     *
     * @param command 不接受第二个词的查看命令
     */
    private void showItems(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Items takes no argument.");
            return;
        }
        System.out.println(player.getCurrentRoom().getItemsDescription());
        System.out.println(player.getInventoryDescription());
    }

    /**
     * 判断退出命令是否有效。带有第二个词时提示错误并继续游戏。
     *
     * @param command 待检查的退出命令
     * @return 命令没有第二个词时返回 true，否则返回 false
     */
    private boolean quit(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }
}
