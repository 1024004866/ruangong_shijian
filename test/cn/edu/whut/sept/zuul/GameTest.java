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
        assertOutputSequence("take map\nitems\nquit\n", "Taken: map.", "Items: none",
                "Carrying (1/5 kg):", "map (1 kg): a campus map");
        assertOutputSequence("take map\ndrop map\nlook\nquit\n", "Taken: map.",
                "Dropped: map.", "map (1 kg): a campus map");
        assertOutputSequence("take map\ngo east\ntake laptop\nback\ngo west\ntake coin\nitems\nquit\n",
                "Taken: map.", "Taken: laptop.", "Too heavy to carry.",
                "coin (1 kg): a commemorative coin", "Carrying (5/5 kg):");
        assertOutputSequence("take map\ngo east\ntake laptop\ndrop all\nitems\nquit\n",
                "Taken: laptop.", "Dropped all items.", "map (1 kg): a campus map",
                "laptop (4 kg): a student laptop", "Carrying (0/5 kg): none");
        assertOutputContains("take\nquit\n", "Take what?");
        assertOutputContains("take missing\nquit\n", "There is no such item here.");
        assertOutputContains("drop map\nquit\n", "You are not carrying that.");
        assertOutputContains("drop all\nquit\n", "You are carrying nothing.");
        assertOutputContains("items extra\nquit\n", "Items takes no argument.");
        assertOutputSequence("items\ntake map\nitems\nquit\n",
                "Total weight: 1 kg", "Taken: map.", "Total weight: 0 kg",
                "Carrying (1/5 kg):");
        System.out.println("22 tests passed");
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
