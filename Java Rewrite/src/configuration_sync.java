import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class Configuration_Sync {
    public static Scanner input = new Scanner(System.in);

    public static void mainMenu() {
        System.out.println(
                "Choose an action to perform:\n\n1: Weather Registry Configuration\n2: Lunar Configuration\n3: View Ignore List\n4: Both (Lunar + Weather)\n5: Back\n");
        if (!input.hasNextInt()) {
            input.next();
            System.out.println("Please enter a number.\n");
            mainMenu();
            return;
        }
        int choice = input.nextInt();

        switch (choice) {
            case 1 ->
                weatherRegistryMenu();
            case 2 ->
                lunarConfigMenu();
            case 3 ->
                ignoreListMenu();
            case 4 -> {
                weatherRegistrySectionModifier("Scrap amount multiplier = ");
                weatherRegistrySectionModifier("Scrap value multiplier = ");
                weatherRegistrySectionModifier("Level weights = ");
                weatherRegistryEnableToggle();
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                        "Spawnable Interior Enemies = ");
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                        "Spawnable Scrap = ");
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                        "Max Interior Power = ");
                lunarConfigEnableToggle();
            }
            case 5 -> {
                Main.mainMenu();
            }
            default -> {
                System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5\n");
                mainMenu();
            }
        }
    }

    public static void ignoreListMenu() {
        System.out.println("Choose an action to perform:\n\n1: View Moons\n2: View Weather\n3: Back\n");
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> {
                viewIgnoreList("Moons");
            }
            case 2 -> {
                viewIgnoreList("Weather");
            }
            case 3 -> {
                mainMenu();
            }
            default -> {
                System.out.println("Please enter a valid choice: 1, 2, or 3\n");
                ignoreListMenu();
            }
        }
    }

    public static void weatherRegistryMenu() {
        System.out.println(
                "Choose an action to perform:\n\n1: Scrap Amount\n2: Scrap Value\n3: Weights\n4:All Weather Enable Content Toggle\n5: All\n6: Back\n");
        if (!input.hasNextInt()) {
            input.next();
            System.out.println("Please enter a number.\n");
            weatherRegistryMenu();
            return;
        }
        int choice = input.nextInt();

        switch (choice) {
            case 1 -> {
                weatherRegistrySectionModifier("Scrap amount multiplier = ");
            }
            case 2 -> {
                weatherRegistrySectionModifier("Scrap value multiplier = ");
            }
            case 3 -> {
                weatherRegistrySectionModifier("Level weights = ");
            }
            case 4 -> {
                weatherRegistryEnableToggle();
            }
            case 5 -> {
                weatherRegistrySectionModifier("Scrap amount multiplier = ");
                weatherRegistrySectionModifier("Scrap value multiplier = ");
                weatherRegistrySectionModifier("Level weights = ");
                weatherRegistryEnableToggle();
            }
            case 6 -> {
                mainMenu();
            }
            default -> {
                System.out.println("Please enter a valid choice: 1, 2, 3, 4, 5, or 6\n");
                weatherRegistryMenu();
            }
        }

    }

    public static void weatherRegistrySectionModifier(String startString) {
        if (startString == null) {
            return;
        }
        String jsonPath = "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Weather Sheet Data/weather.json";
        Path configPath = Path
                .of("Java Rewrite/src/Data/Configuration_Sync/Game Configuration/mrov.WeatherRegistry.cfg");
        try (FileReader reader = new FileReader(jsonPath)) {
            JsonObject jsonFile = JsonParser.parseReader(reader).getAsJsonObject();
            try {
                List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
                String name = null;
                int index = 0;
                for (String line : lines) {
                    if (line.startsWith("[Vanilla Weather:") || line.startsWith("[Modded Weather:")
                            || line.startsWith("[WeatherTweaks Weather:")
                            || line.startsWith("[WeatherToolkit Weather:")) {
                        name = line.substring(line.indexOf(':') + 2, line.length() - 1);
                    } else if (line.startsWith(startString)) {
                        String field = switch (startString) {
                            case "Scrap amount multiplier = " -> "ScrapAmount";
                            case "Scrap value multiplier = " -> "ScrapValue";
                            default -> "SpawnChance";
                        };
                        for (String group : List.of("NormalWeather", "CombinationAndTransitioningWeather")) {
                            JsonObject weathers = jsonFile.getAsJsonObject(group);
                            if (name != null && weathers != null && weathers.has(name)) {
                                JsonObject weather = weathers.getAsJsonObject(name);
                                if (weather.has(field)) {
                                    lines.set(index, startString + weather.get(field).getAsString());
                                }
                                break;
                            }
                        }
                    }
                    index++;
                }
                Files.write(configPath, lines, StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.out.println("Could not read file: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    public static void weatherRegistryEnableToggle() {
        Path configPath = Path
                .of("Java Rewrite/src/Data/Configuration_Sync/Game Configuration/mrov.WeatherRegistry.cfg");
        int index = 0;
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
            for (String line : lines) {
                if (line.startsWith("Enable Weather = false")) {
                    lines.set(index, "Enable Weather = true");
                }
                index++;
            }
            Files.write(configPath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    public static void lunarConfigMenu() {
        System.out.println(
                "\nChoose an action to perform:\n\n1: Enemies\n2: Scrap\n3: Power Level\n4: All Moons Enable Content Toggle\n5: All\n6: Back");
        if (!input.hasNextInt()) {
            input.next();
            System.out.println("Please enter a number.\n");
            lunarConfigMenu();
            return;
        }
        int choice = input.nextInt();
        switch (choice) {
            case 1 -> lunarConfigSectionModifier(
                    "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                    "Spawnable Interior Enemies = ");
            case 2 -> lunarConfigSectionModifier(
                    "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                    "Spawnable Scrap = ");
            case 3 -> lunarConfigSectionModifier(
                    "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                    "Max Interior Power = ");
            case 4 -> lunarConfigEnableToggle();
            case 5 -> {
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                        "Spawnable Interior Enemies = ");
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                        "Spawnable Scrap = ");
                lunarConfigSectionModifier(
                        "Java Rewrite/src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                        "Max Interior Power = ");
                lunarConfigEnableToggle();
            }
            case 6 -> {
                mainMenu();
            }
            default -> {
                System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5");
                lunarConfigMenu();
            }
        }
    }

    public static void lunarConfigEnableToggle() {
        Path configPath = Path.of("Java Rewrite/src/Data/Configuration_Sync/Game Configuration/LunarConfigMoons.cfg");
        int index = 0;
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
            for (String line : lines) {
                if (line.startsWith("Configure Content = false")) {
                    lines.set(index, "Configure Content = true");
                }
                index++;
            }
            Files.write(configPath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    public static void lunarConfigSectionModifier(String jsonPath, String startString) {
        Path configPath = Path.of("Java Rewrite/src/Data/Configuration_Sync/Game Configuration/LunarConfigMoons.cfg");
        try (FileReader reader = new FileReader(jsonPath)) {
            JsonObject jsonFile = JsonParser.parseReader(reader).getAsJsonObject();
            try {
                List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
                String name = null;
                int index = 0;
                for (String line : lines) {
                    if (line.startsWith("[")) {
                        name = line.substring(1, line.indexOf('-') - 1);
                    } else if (line.startsWith(startString)) {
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
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    public static void viewIgnoreList(String category) {
        Path path = Path.of("Java Rewrite/src/Data/Configuration_Sync/ignore.json");
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject ignoreList = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray names = ignoreList.getAsJsonArray(category);
            System.out.println("Ignore List: " + category);
            for (JsonElement name : names) {
                System.out.println(name.getAsString());
            }
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }
}
