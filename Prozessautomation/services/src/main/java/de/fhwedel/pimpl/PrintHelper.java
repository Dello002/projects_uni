package de.fhwedel.pimpl;

public class PrintHelper {


    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";
    public static final String BLUE = "\u001B[34m";


    public PrintHelper() {
    }


    public static void print(String msg) {
        System.out.println(RED + "#".repeat(200) + RESET);
        System.out.println(msg);
        System.out.println(RED + "#".repeat(200) + RESET);
    }


    public static void printSectionStart() {
        System.out.println(RED + "#".repeat(200) + RESET);
    }

    public static void printSectionEnd() {
        System.out.println(RED + "#".repeat(200) + RESET);
    }
}
