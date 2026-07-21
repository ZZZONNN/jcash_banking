package jcash.util;

import java.util.Scanner;

public class InputUtil {

    public static String getString(Scanner sc, String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (input.isEmpty()) System.out.println("  Input cannot be empty. Try again.");
        } while (input.isEmpty());
        return input;
    }

    public static double getPositiveDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(sc.nextLine().trim());
                if (value <= 0) { System.out.println("  Must be a positive amount."); continue; }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Enter a numeric value.");
            }
        }
    }
}
