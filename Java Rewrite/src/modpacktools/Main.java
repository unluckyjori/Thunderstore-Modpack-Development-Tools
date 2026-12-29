package modpacktools;
import java.util.Scanner;

public class Main {
    public static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        mainMenu();
    }

    public static void mainMenu() {
        System.out.println("Hello user!\n");
        System.out.println(
                "Choose an action to perform:\n\n1: Configuration Sync\n2: Updater\n3: Exit\n");
        if (!input.hasNextInt()) {
            input.next();
            System.out.println("Please enter a number.\n");
            mainMenu();
            return;
        }
        int choice = input.nextInt();

        switch (choice) {
            case 1 ->
            Configuration_Sync.mainMenu();
            case 2 ->
            Updater.mainMenu();
            case 3 -> {
                break;
            }
            default -> {
                System.out.println("Please enter a valid choice: 1, 2, or 3\n");
                mainMenu();
            }
    }
}
}
