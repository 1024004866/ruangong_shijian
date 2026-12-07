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
        assertOutputContains("back\nquit\n", "You cannot go back.");
        assertOutputSequence("go south\ngo east\nback\nback\nback\nquit\n",
                "You are in a computing lab.", "You are in the computing admin office.",
                "You are in a computing lab.", "You are outside the main entrance",
                "You cannot go back.");
        assertOutputSequence("go east\nback west\nback\nquit\n",
                "You are in a lecture theater.", "Back takes no direction.",
                "You are outside the main entrance");
        assertOutputContains("look\nquit\n", "map (1 kg): a campus map");
        assertOutputSequence("go east\nlook\nquit\n",
                "You are in a lecture theater.", "Items:", "laptop (4 kg): a student laptop");
        assertOutputContains("look at\nquit\n", "Look takes no argument.");
        System.out.println("12 tests passed");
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

    private static void assertOutputSequence(String input, String... expected) {
        String actual = runGame(input);
        int cursor = 0;
        for (String part : expected) {
            int next = actual.indexOf(part, cursor);
            if (next < 0) {
                throw new AssertionError("Missing in sequence: " + part + "\nActual:\n" + actual);
            }
            cursor = next + part.length();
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
