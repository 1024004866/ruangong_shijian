package cn.edu.whut.sept.zuul;

/**
 * 保存游戏支持的命令词，并提供命令校验和显示功能。
 */
public class CommandWords
{
    private static final String[] validCommands = {
            "go", "back", "look", "take", "drop", "items", "quit", "help"
    };

    /**
     * 创建命令词集合。有效命令由 validCommands 数组定义。
     */
    public CommandWords()
    {
        // 当前无需初始化其他数据。
    }

    /**
     * 判断输入是否为有效命令词。
     *
     * @param aString 待检查的命令词；可以为 null
     * @return 输入与任一有效命令相同时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在终端输出所有有效命令词。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
