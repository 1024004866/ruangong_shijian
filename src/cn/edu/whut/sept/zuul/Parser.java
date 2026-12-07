package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 读取玩家输入，将前两个单词解析为游戏命令。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 创建解析器，并准备读取终端输入。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取一行输入，提取命令词和可选的第二个词。
     * 第三个及后续单词不会保存到命令中。
     *
     * @return 解析后的命令；命令词无效时，其第一个词为 null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 在终端输出当前支持的命令词。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
