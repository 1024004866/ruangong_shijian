package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏中的一个房间，保存房间描述和各方向的出口。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 创建房间。
     *
     * @param description 房间位置的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向通往的房间。
     *
     * @param direction 出口方向
     * @param neighbor 该方向连接的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取包含房间位置和出口信息的完整描述。
     *
     * @return 房间完整描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成当前房间的出口列表。
     *
     * @return 以 Exits: 开头的出口信息
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向连接的房间。
     *
     * @param direction 要查找的出口方向
     * @return 对应房间；该方向没有出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
