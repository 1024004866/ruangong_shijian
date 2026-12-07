package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Runs command dispatch regression cases without external test dependencies.
 */
public class GameTest {
    public static void main(String[] args) {
        assertOutputContains("help\nquit\n", "Your command words are:");
        assertOutputContains("go east\nquit\n", "You are in a lecture theater.");
        assertOutputContains("go\nquit\n", "Go where?");
        assertOutputContains("go north\nquit\n", "There is no door!");
        assertOutputContains("unknown\nquit\n", "I don't know what you mean...");
        assertOutputInOrder("quit now\nhelp\nquit\n", "Quit what?", "Your command words are:");
        System.out.println("6 tests passed");
    }

    private static void assertOutputContains(String input, String expected) {
        String actual = runGame(input);
        if (!actual.contains(expected)) {
            throw new AssertionError("Expected: " + expected + "\nActual:\n" + actual);
        }
    }

    private static void assertOutputInOrder(String input, String first, String second) {
        String actual = runGame(input);
        int firstIndex = actual.indexOf(first);
        int secondIndex = actual.indexOf(second);
        if (firstIndex < 0 || secondIndex <= firstIndex) {
            throw new AssertionError("Expected in order: " + first + ", " + second + "\nActual:\n" + actual);
        }
    }

    private static String runGame(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            new Game().play();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
