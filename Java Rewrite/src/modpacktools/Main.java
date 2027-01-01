package modpacktools;
import java.util.Scanner;

public class Main {
    public static Scanner input = new Scanner(System.in);
    public static boolean firstStart = true;

    public static void main(String[] args) {
        mainMenu();
    }

    public static void mainMenu() {
        String name = Updater.getSetting("name").getAsString();
        while (true) {
            if (name.equals("")) {
                System.out.println("Hello! What is your name?\n");
                name = input.nextLine();
                Updater.setSetting("name", name);
            }
            else if (firstStart) {
                System.out.println("Hello " + name + "!\n");
                firstStart = false;
            }
            System.out.println(
                    "Choose an action to perform:\n\n1: Configuration Sync\n2: Updater\n3: Exit\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
            }
            System.out.println();
            switch (input.nextInt()) {
                case 1 -> Configuration_Sync.mainMenu();
                case 2 -> Updater.mainMenu();
                case 3 -> { return; }
                default -> System.out.println("Please enter a valid choice: 1, 2, or 3\n");
            }
        }
    }
}
