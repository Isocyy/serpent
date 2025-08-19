package com.nanik;

/**
 * Sample main class for testing the ETL pipeline
 */
public class Main {
    private static final String GREETING = "Hello and welcome!";
    private String name;

    public Main(String name) {
        this.name = name;
    }

    public static void main(String[] args) {
        System.out.println(GREETING);

        Main main = new Main("ETL Test");
        main.processNumbers();

        // Static method call
        String result = Utility.formatMessage("Processing complete");
        System.out.println(result);
    }

    private void processNumbers() {
        for (int i = 1; i <= 5; i++) {
            if (i % 2 == 0) {
                processEven(i);
            } else {
                processOdd(i);
            }
        }
    }

    private void processEven(int number) {
        System.out.println("Even number: " + number);
    }

    private void processOdd(int number) {
        System.out.println("Odd number: " + number);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

/**
 * Utility class for static method testing
 */
class Utility {
    public static String formatMessage(String message) {
        return "[" + System.currentTimeMillis() + "] " + message;
    }
}