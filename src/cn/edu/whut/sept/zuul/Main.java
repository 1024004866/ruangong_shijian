package cn.edu.whut.sept.zuul;

/**
 * 游戏的程序入口，负责创建并启动游戏。
 */
public class Main {

    /**
     * 启动 World of Zuul 游戏。
     *
     * @param args 命令行参数；当前未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
