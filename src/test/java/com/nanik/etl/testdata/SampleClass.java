package com.nanik.etl.testdata;

import java.util.List;

/**
 * Sample class for testing ETL pipeline with various Java constructs
 */
public class SampleClass extends BaseClass implements SampleInterface {
    
    private String name;
    private int value;
    public static final String CONSTANT = "TEST";
    
    public SampleClass() {
        this("default");
    }
    
    public SampleClass(String name) {
        this.name = name;
        this.value = 0;
    }
    
    @Override
    public void interfaceMethod() {
        System.out.println("Interface method implementation");
    }
    
    public void methodWithBranching(int input) {
        if (input > 0) {
            processPositive(input);
        } else if (input < 0) {
            processNegative(input);
        } else {
            processZero();
        }
        
        switch (input % 3) {
            case 0:
                System.out.println("Divisible by 3");
                break;
            case 1:
                System.out.println("Remainder 1");
                break;
            default:
                System.out.println("Remainder 2");
                break;
        }
    }
    
    private void processPositive(int value) {
        this.value = value;
        StaticUtility.logMessage("Processing positive: " + value);
    }
    
    private void processNegative(int value) {
        this.value = Math.abs(value);
        StaticUtility.logMessage("Processing negative: " + value);
    }
    
    private void processZero() {
        this.value = 0;
        StaticUtility.logMessage("Processing zero");
    }
    
    public void methodWithLoop() {
        for (int i = 0; i < 10; i++) {
            if (i % 2 == 0) {
                continue;
            }
            processValue(i);
        }
        
        int j = 0;
        while (j < 5) {
            processValue(j);
            j++;
        }
    }
    
    private void processValue(int val) {
        System.out.println("Processing: " + val);
    }
    
    public static void staticMethod() {
        StaticUtility.logMessage("Static method called");
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getValue() {
        return value;
    }
    
    public void setValue(int value) {
        this.value = value;
    }
}

/**
 * Base class for inheritance testing
 */
abstract class BaseClass {
    protected String baseField;
    
    public abstract void interfaceMethod();
    
    protected void baseMethod() {
        System.out.println("Base method");
    }
}

/**
 * Interface for implementation testing
 */
interface SampleInterface {
    void interfaceMethod();
}

/**
 * Utility class for static method calls
 */
class StaticUtility {
    public static void logMessage(String message) {
        System.out.println("[LOG] " + message);
    }
    
    public static boolean isPrime(int number) {
        if (number <= 1) return false;
        for (int i = 2; i <= Math.sqrt(number); i++) {
            if (number % i == 0) return false;
        }
        return true;
    }
}
