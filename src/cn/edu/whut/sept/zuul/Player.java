package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 保存玩家的位置和受重量限制的背包。
 */
public class Player {
    private final String name;
    private Room currentRoom;
    private final int maxWeight;
    private final Map<String, Item> inventory = new LinkedHashMap<>();

    /**
     * @param name 玩家姓名
     * @param startingRoom 起始房间
     * @param maxWeight 最大负重，单位为千克
     */
    public Player(String name, Room startingRoom, int maxWeight) {
        if (name == null || name.isBlank() || startingRoom == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Player needs a name, room and positive capacity");
        }
        this.name = name;
        currentRoom = startingRoom;
        this.maxWeight = maxWeight;
    }

    /** @return 玩家姓名 */
    public String getName() {
        return name;
    }

    /** @return 玩家所在房间 */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /** @param room 要进入的房间 */
    public void moveTo(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        currentRoom = room;
    }

    /** @return 背包内物品总重量 */
    public int getTotalWeight() {
        int total = 0;
        for (Item item : inventory.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /** @return 背包最大负重 */
    public int getMaxWeight() {
        return maxWeight;
    }

    /** @return 背包内是否有指定名称的物品 */
    public boolean hasItem(String name) {
        return inventory.containsKey(name);
    }

    /**
     * 将物品放进背包，不改变房间内的物品集合。
     *
     * @param item 要拾取的物品
     * @return 成功放入背包时返回 true；同名或超重时返回 false
     */
    public boolean takeItem(Item item) {
        if (inventory.containsKey(item.getName()) || getTotalWeight() + item.getWeight() > maxWeight) {
            return false;
        }
        inventory.put(item.getName(), item);
        return true;
    }

    /** @return 移出的物品；没有该物品时返回 null */
    public Item dropItem(String name) {
        return inventory.remove(name);
    }

    /** @return 背包中移出的全部物品 */
    public List<Item> dropAll() {
        List<Item> dropped = new ArrayList<>(inventory.values());
        inventory.clear();
        return dropped;
    }

    /** @return 背包物品和负重的展示文字 */
    public String getInventoryDescription() {
        StringBuilder result = new StringBuilder("Carrying (")
                .append(getTotalWeight()).append("/").append(maxWeight).append(" kg):");
        if (inventory.isEmpty()) {
            return result.append(" none").toString();
        }
        for (Item item : inventory.values()) {
            result.append("\n- ").append(item.getDescription());
        }
        return result.toString();
    }
}
