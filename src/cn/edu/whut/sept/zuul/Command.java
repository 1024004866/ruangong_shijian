package cn.edu.whut.sept.zuul;

/**
 * 表示玩家输入的一条命令，包含命令词和可选的第二个词。
 * 命令词为 null 时，表示解析器未识别该命令。
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 命令词；未知命令时为 null
     * @param secondWord 第二个词；未输入时为 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令词；未知命令时返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个词。
     *
     * @return 第二个词；未输入时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否未被识别。
     *
     * @return 命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否包含第二个词。
     *
     * @return 第二个词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
