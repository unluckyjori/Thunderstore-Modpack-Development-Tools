package modpacktools;
import java.util.Scanner;

public class Main {
    public static Scanner input = new Scanner(System.in);
    public static boolean firstStart = true;

    public static void main(String[] args) {
        ConsoleSetup.initialize();
        mainMenu();
    }

    public static void mainMenu() {
        String name = Package_Manager.getSetting("name").getAsString();
        while (true) {
            if (name.equals("")) {
                System.out.println("Hello! What is your name?\n");
                name = input.nextLine();
                System.out.println();
                Package_Manager.setSetting("name", name);
            }
            else if (firstStart) {
                System.out.println("Hello " + name + "!\n");
            }
            System.out.println("Thunderstore Modpack Development Tools:\n\n[1] Configuration Manager\n[2] Package Manager\n[3] Exit\n");
            firstStart = false;
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            System.out.println();
            switch (choice) {
                case 1 -> Configuration_Manager.mainMenu();
                case 2 -> Package_Manager.mainMenu();
                case 3 -> { return; }
                default -> System.out.println("Please enter a valid choice: 1, 2, or 3\n");
            }
        }
    }
}
