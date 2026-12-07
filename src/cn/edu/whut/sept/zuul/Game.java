package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Function;

/**
 * 控制 World of Zuul 游戏的地图、命令循环和玩家当前位置。
 */
public class Game
{
    private Parser parser;
    private Room currentRoom;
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

        currentRoom = outside;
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
        System.out.println(currentRoom.getLongDescription());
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
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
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
            currentRoom = roomHistory.pop();
            System.out.println(currentRoom.getLongDescription());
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
        System.out.println(currentRoom.getLongDescription());
        System.out.println(currentRoom.getItemsDescription());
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
