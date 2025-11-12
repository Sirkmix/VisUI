package Model;

import java.util.Arrays;

public class Debug {

    private static final Debug INSTANCE = new Debug();

    private Debug(){}; // singleton
    public static Debug getInstance(){
        return INSTANCE;
    }

    public static void print(Object... args) {
        System.out.print("[DEBUG] ");
        for (Object obj : args) {
            System.out.print(obj + " ");
        }
        System.out.println();
    }


    public static void print(String message) {
        System.out.println("[DEBUG] " + message);
    }

    public static void print(Object obj) {
        System.out.println("[DEBUG] " + String.valueOf(obj));
    }

    public static void printArray(int[] array) {
        System.out.println("[DEBUG] " + Arrays.toString(array));
    }

    public static void printArray(Object[] array) {
        System.out.println("[DEBUG] " + Arrays.toString(array));
    }
    
}
