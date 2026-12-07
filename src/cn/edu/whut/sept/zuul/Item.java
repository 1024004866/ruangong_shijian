package cn.edu.whut.sept.zuul;

/**
 * 描述房间或玩家背包中的一件物品。
 */
public class Item {
    private final String name;
    private final String description;
    private final int weight;

    /**
     * @param name 命令中使用的单词名称
     * @param description 物品说明
     * @param weight 正整数重量，单位为千克
     */
    public Item(String name, String description, int weight) {
        if (name == null || name.isBlank() || description == null || weight <= 0) {
            throw new IllegalArgumentException("Item must have a name, description and positive weight");
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /** @return 命令中使用的物品名称 */
    public String getName() {
        return name;
    }

    /** @return 物品重量，单位为千克 */
    public int getWeight() {
        return weight;
    }

    /** @return 含名称、重量和说明的展示文字 */
    public String getDescription() {
        return name + " (" + weight + " kg): " + description;
    }
}
