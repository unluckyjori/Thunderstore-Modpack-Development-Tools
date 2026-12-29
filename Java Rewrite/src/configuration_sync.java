import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

class configuration_sync {
    public static Scanner input = new Scanner(System.in);

    public static void main(String arg[]) {

    }

    public static void mainMenu() {
        System.out.println("Hello user!\n");
        System.out.println(
                "Choose an action to perform:\n\n1: Weather Registry Configuration\n2: Lunar Configuration\n3:View Ignore List\n4: Both (Lunar + Weather)\n5: Exit");
        int choice = input.nextInt();

        switch (choice) {
            case 1: weatherRegistry();
            case 2: lunarConfigMenu();
            case 3: viewIgnoreList();
            case 4: {
                weatherRegistry(); 
                lunarConfigMenu();
            }
            case 5: return;
            default: {
                System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5");
                mainMenu();
            }
        }
    }

    public static void weatherRegistry() {
    }

    public static void lunarConfigMenu() {
        System.out.println("Choose an action to perform:\n\n1:Enemies\n2:Scrap\n3:Power Level\n4:All Moons Enable Content Toggle\n5:All");
        int choice = input.nextInt();
        switch (choice) {
            case 1: lunarConfig("Enemies");
            case 2: lunarConfig("Scrap");
            case 3: lunarConfig("Power Level");
            case 4: lunarConfigEnableToggle();
            case 5: {
                lunarConfig("Enemies");
                lunarConfig("Scrap");
                lunarConfig("Power Level");
                lunarConfigEnableToggle();
            }
            default: {
                System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5");
                lunarConfigMenu();
            }
        }
    }

    public static void lunarConfigEnableToggle() {}

    public static void lunarConfig(String modify) {
        Path configPath = Path.of("Java Rewrite/Data/LunarConfigMoons.cfg");
        String jsonPath = null;
        String startString = null;
        if (modify.equals("Enemies")) {
            jsonPath = "Java Rewrite/Data/moons.json";
            startString = "Spawnable Interior Enemies = ";
        }
        else if (modify.equals("Scrap")) {
            jsonPath = "Java Rewrite/Data/scrap.json";
            startString = "Spawnable Scrap = ";
        }
        try (FileReader reader = new FileReader(jsonPath)) {
            JsonObject jsonFile = JsonParser.parseReader(reader).getAsJsonObject();
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
            String name = null;
            int index = 0;
            for (String line : lines) {
                if (line.startsWith("[")) {
                    name = line.substring(1, line.indexOf('-') - 1);
                }
                else if (line.startsWith(startString)) {
                    if (name != null && jsonFile.has(name)) {
                    String data = jsonFile.get(name).getAsString();
                    lines.set(index, startString + data);
                    }
                }
                index++;
            }
            Files.write(configPath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }
    catch (IOException e) {
                    System.out.println("Could not read file: " + e.getMessage());
    }
    }

    public static void viewIgnoreList() {
    }
}
