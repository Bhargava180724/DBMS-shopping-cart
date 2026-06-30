package util;

import java.math.BigDecimal;
import java.util.Scanner;

// Centralised utility for reading validated user input from stdin.
// A single Scanner is shared across the application lifetime.

public class InputUtil {

    private static final Scanner scanner = new Scanner(System.in);

    private InputUtil() {}   // utility class — no instantiation

    //Read a non-empty trimmed string, re-prompting if blank. 
    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("    Input cannot be empty. Please try again.");
        }
    }

    //Read a string that may be empty
    public static String readOptionalString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Read a positive integer (>= 1), re-prompting on bad input. 
    public static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= 1) return val;
                System.out.println("    Please enter a number >= 1.");
            } catch (NumberFormatException e) {
                System.out.println("    Invalid number. Please try again.");
            }
        }
    }

    // Read a non-negative integer (>= 0).
    public static int readNonNegativeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= 0) return val;
                System.out.println("    Please enter a number >= 0.");
            } catch (NumberFormatException e) {
                System.out.println("    Invalid number. Please try again.");
            }
        }
    }

    // Read any integer (positive, zero, or negative).
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("    Invalid number. Please try again.");
            }
        }
    }

    // Read a positive BigDecimal (> 0). 
    public static BigDecimal readPositiveDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal val = new BigDecimal(scanner.nextLine().trim());
                if (val.compareTo(BigDecimal.ZERO) > 0) return val;
                System.out.println("    Please enter a value > 0.");
            } catch (NumberFormatException e) {
                System.out.println("    Invalid decimal. Please try again.");
            }
        }
    }

    // Returns true if user types 'y' or 'Y'. 
    public static boolean confirm(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String line = scanner.nextLine().trim();
        return line.equalsIgnoreCase("y");
    }

    // Read an integer in [1..max] range, re-prompting otherwise. 
    public static int readMenuChoice(int max) {
        while (true) {
            System.out.print("Enter choice [1-" + max + "]: ");
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= 1 && val <= max) return val;
                System.out.println("    Choice must be between 1 and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("    Invalid input. Please enter a number.");
            }
        }
    }

    // Pause until the user presses Enter.
    public static void pressEnterToContinue() {
        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }
}
