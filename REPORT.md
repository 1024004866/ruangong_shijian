# 软件工程实践一报告

## 1. 原项目结构分析

项目是一个命令行文字探险游戏。玩家通过输入命令，在大学的五个房间之间移动。

- `Main`：创建 `Game` 对象，调用 `play()` 启动游戏。
- `Game`：创建房间和出口，维护当前位置，运行命令循环。
- `Parser`：读取一行输入，提取前两个单词，生成 `Command`。
- `CommandWords`：保存并检查有效命令 `go`、`quit`、`help`。
- `Command`：保存命令词和第二个词。
- `Room`：保存房间描述及通往其他房间的出口。

```mermaid
classDiagram
    Main --> Game : 创建并启动
    Game --> Parser : 读取命令
    Game --> Room : 维护当前位置
    Parser --> CommandWords : 校验命令
    Parser --> Command : 创建
    Room --> Room : 出口连接
```

## 2. 原版运行记录

成功启动游戏。`help` 显示有效命令；`go` 未提供方向时提示“Go where?”；`go north` 在起点提示没有出口；`go east` 进入阶梯教室；`quit` 结束游戏。

## 3. 现有问题与改进计划

`Game.processCommand()` 用连续的 `if/else if` 分派命令。新增命令时，需要修改这个方法及 `CommandWords`，命令越多，方法越长。后续计划改进命令分派，并增加功能和对应测试。

## 4. 命令分派改进

将 `Game.processCommand()` 中的连续条件判断改为命令处理映射。游戏初始化时注册 `help`、`go` 和 `quit` 的处理方法；收到命令后按命令词查找并调用。新增命令仍需在 `CommandWords` 中声明，并在 `Game` 中注册处理方法，但不再扩展分派方法的条件分支。

## 5. 测试记录

`test/cn/edu/whut/sept/zuul/GameTest.java` 通过模拟终端输入检查六种情况：帮助、有效移动、缺少方向、无效方向、未知命令，以及带参数的退出命令后继续游戏。使用 JDK 21 编译并运行，结果为 `6 tests passed`。

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java test/cn/edu/whut/sept/zuul/GameTest.java
java -cp out cn.edu.whut.sept.zuul.GameTest
```

## 6. 功能扩充一：逐层回退

新增 `back` 命令。每次 `go` 成功进入相邻房间时，将原房间压入历史栈；`back` 从栈顶取出前一个房间。无效方向不会改变历史。到达起点且没有历史记录时，提示无法继续回退；`back` 后附加参数时不改变位置。

回归测试增加连续回退、起点回退和无效参数三种情况，运行结果为 `9 tests passed`。

## 7. 功能扩充二：查看房间物品

新增 `Item` 类保存物品名称、描述和重量。`Room` 使用按放入顺序排列的集合保存物品，避免同名物品覆盖。地图中的起点、阶梯教室、酒吧和机房各放入一件物品。玩家输入 `look` 时，可查看当前位置、出口和物品详情。多余参数会得到提示。

回归测试增加起点查看、进入其他房间查看及无效参数三种情况，运行结果为 `12 tests passed`。

## 8. 功能扩充三：玩家背包

新增 `Player` 类保存姓名、当前位置、最大负重和背包。玩家可用 `take <物品>` 从当前房间拾取物品，用 `drop <物品>` 或 `drop all` 丢弃，用 `items` 同时查看房间物品、随身物品及总重量。默认玩家最大负重为 5 kg。超重、物品不存在、空背包等情况都有提示，操作失败时不改变房间或背包内容。

`Game` 将当前位置交给 `Player` 管理，移动和回退都更新玩家位置。物品在房间与背包之间转移，不会复制。

```mermaid
classDiagram
    Game --> Parser : 读取命令
    Game --> Player : 管理玩家
    Game --> Room : 管理回退历史
    Player --> Room : 当前所在房间
    Player o-- Item : 背包物品
    Room o-- Item : 房间物品
    Room --> Room : 出口连接
```

## 9. 最终测试

交互回归测试覆盖原有命令、逐层回退、查看物品、拾取、单件及全部丢弃、超重、房间物品总重量和异常输入，共 22 个用例。玩家单元测试覆盖初始位置、负重上限、重复物品、丢弃和房间物品状态，共 9 个用例。

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java test/cn/edu/whut/sept/zuul/*.java
java -cp out cn.edu.whut.sept.zuul.GameTest
java -cp out cn.edu.whut.sept.zuul.PlayerTest
```
