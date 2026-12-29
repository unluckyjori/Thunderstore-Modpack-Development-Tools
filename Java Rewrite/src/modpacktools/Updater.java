package modpacktools;

import java.util.Scanner;

public class Updater {
    public static Scanner input = new Scanner(System.in);
    public static void mainMenu() {
        System.out.println("Choose an action to perform\n1: Update Mods\n2: Distribute\n3: Add Mod\n4: Remove Mod\n5: Upload\n6: Settings\n7: Prepare and publish\n8: Exit\n");
        if (!input.hasNextInt()) {
            input.next();
            System.out.println("Please enter a number.\n");
            mainMenu();
            return;
        }
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> {
                updateMods();
                mainMenu();
            }
            case 2 -> {
                distribute();
                mainMenu();
            }
            case 3 -> {
                addMod();
                mainMenu();
            }
            case 4 -> {
                removeMod();
                mainMenu();
            }
            case 5 -> {
                upload();
                mainMenu();
            }
            case 6 -> {
                settings();
                mainMenu();
            }
            case 7 -> {
                prepareAndPublish();
                mainMenu();
            }
            case 8 -> { }
            default -> {
                System.out.println("Please enter a valid choice: 1 through 8\n");
                mainMenu();
            }
        }
    }

    public static void updateMods() {
    }

    public static void distribute() {
    }

    public static void addMod() {
        
    }

    public static void removeMod() {
    }

    public static void upload() {
    }

    public static void settings() {
    }

    public static void prepareAndPublish() {
    }
}
