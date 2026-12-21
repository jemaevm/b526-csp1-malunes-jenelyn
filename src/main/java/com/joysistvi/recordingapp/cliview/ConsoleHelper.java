package com.joysistvi.recordingapp.cliview;

import java.util.Scanner;

// Simple console utilities used by the menus.
public final class ConsoleHelper {

    private ConsoleHelper() {
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void pause(Scanner scanner) {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Numbers only, please.");
            }
        }
    }

    public static int readOptionalInt(Scanner scanner, String prompt, int currentValue) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Numbers only, please.");
            }
        }
    }

    public static String shorten(String value, int maximum) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maximum) {
            return value;
        }
        if (maximum <= 3) {
            return value.substring(0, maximum);
        }
        return value.substring(0, maximum - 3) + "...";
    }
}
