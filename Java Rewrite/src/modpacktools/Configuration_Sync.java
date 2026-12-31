package modpacktools;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class Configuration_Sync {
    public static Scanner input = Main.input;

    public static void mainMenu() {
        while (true) {
            System.out.println(
                    "Choose an action to perform:\n\n1: Weather Registry Configuration\n2: Lunar Configuration\n3: View Ignore List\n4: Both (Lunar + Weather)\n5: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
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
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                            "Spawnable Interior Enemies = ");
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                            "Spawnable Scrap = ");
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                            "Max Interior Power = ");
                    lunarConfigEnableToggle();
                }
                case 5 -> {
                    return;
                }
                default -> {
                    System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5\n");
                }
            }
        }
    }

    public static void ignoreListMenu() {
        while (true) {
            System.out.println("Choose an action to perform:\n\n1: View Moons\n2: View Weather\n3: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            switch (choice) {
                case 1 -> {
                    viewIgnoreList("moons");
                }
                case 2 -> {
                    viewIgnoreList("weathers");
                }
                case 3 -> {
                    return;
                }
                default -> {
                    System.out.println("Please enter a valid choice: 1, 2, or 3\n");
                }
            }
        }
    }

    public static void weatherRegistryMenu() {
        while (true) {
            System.out.println(
                    "\nChoose an action to perform:\n\n1: Scrap Amount\n2: Scrap Value\n3: Weights\n4: All Weather Enable Content Toggle\n5: All\n6: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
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
                    return;
                }
                default -> {
                    System.out.println("Please enter a valid choice: 1, 2, 3, 4, 5, or 6\n");
                }
            }
        }
    }

    public static void weatherRegistrySectionModifier(String startString) {
        if (startString == null) {
            return;
        }
        String jsonPath = "src/Data/Configuration_Sync/Sheet Data/Weather Sheet Data/weather.json";
        Path configPath = Path
                .of("src/Data/Configuration_Sync/Game Configuration/mrov.WeatherRegistry.cfg");
        try (FileReader reader = new FileReader(jsonPath)) {
            JsonObject jsonFile = JsonParser.parseReader(reader).getAsJsonObject();
            try {
                List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
                String name = null;
                int index = 0;
                boolean changed = false;
                for (String line : lines) {
                    if (line.startsWith("[Vanilla Weather:") || line.startsWith("[Modded Weather:") || line.startsWith("[WeatherTweaks Weather:") || line.startsWith("[WeatherToolkit Weather:")) {
                        name = line.substring(line.indexOf(':') + 2, line.length() - 1);
                    } else if (line.startsWith(startString)) {
                        String field = switch (startString) {
                            case "Scrap amount multiplier = " -> "ScrapAmount";
                            case "Scrap value multiplier = " -> "ScrapValue";
                            default -> "SpawnChance";
                        };
                        for (String group : List.of("NormalWeather", "ModdedWeather", "CombinationAndTransitioningWeather")) {
                            JsonObject weathers = jsonFile.getAsJsonObject(group);
                            if (name != null && weathers != null && weathers.has(name) && !shouldIgnore("weathers", name)) {
                                JsonObject weather = weathers.getAsJsonObject(name);
                                if (weather.has(field)) {
                                    lines.set(index, startString + weather.get(field).getAsString());
                                    changed = true;
                                }
                                break;
                            }
                        }
                    }
                    index++;
                }
                if (changed) {
                    Files.write(configPath, lines, StandardCharsets.UTF_8);
                    System.out.println("Success: Completed patch of " + startString.substring(0, startString.length() - 3));
                } else {
                    System.out.println("No matching settings found for " + startString.substring(0, startString.length() - 3));
                }
            } catch (IOException e) {
                System.out.println("ERROR: Unsuccessful patch of " + startString.substring(0, startString.length() - 3) + "\nCould not read file: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("ERROR: Unsuccessful patch of " + startString.substring(0, startString.length() - 3) + "\nCould not read file: " + e.getMessage());
        }
    }

    public static void weatherRegistryEnableToggle() {
        Path configPath = Path
                .of("src/Data/Configuration_Sync/Game Configuration/mrov.WeatherRegistry.cfg");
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
            System.out.println("Success: Completed patch of content modification toggle");
        } catch (IOException e) {
            System.out.println("ERROR: Unsuccessful patch of content modification toggle\nCould not read file: " + e.getMessage());
        }
    }

    public static void lunarConfigMenu() {
        while (true) {
            System.out.println(
                    "\nChoose an action to perform:\n\n1: Enemies\n2: Scrap\n3: Power Level\n4: All Moons Enable Content Toggle\n5: All\n6: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext()) return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            switch (choice) {
                case 1 -> {
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                            "Spawnable Interior Enemies = ");
                }
                case 2 -> {
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                            "Spawnable Scrap = ");
                }
                case 3 -> {
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                            "Max Interior Power = ");
                }
                case 4 -> {
                    lunarConfigEnableToggle();
                }
                case 5 -> {
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/moons.json",
                            "Spawnable Interior Enemies = ");
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/scrap.json",
                            "Spawnable Scrap = ");
                    lunarConfigSectionModifier(
                            "src/Data/Configuration_Sync/Sheet Data/Lunar Sheet Data/power.json",
                            "Max Interior Power = ");
                    lunarConfigEnableToggle();
                }
                case 6 -> {
                    return;
                }
                default -> {
                    System.out.println("Please enter a valid choice: 1, 2, 3, 4, or 5");
                }
            }
        }
    }

    public static void lunarConfigEnableToggle() {
        Path configPath = Path.of("src/Data/Configuration_Sync/Game Configuration/LunarConfigMoons.cfg");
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
            System.out.println("Success: Completed patch of content toggle");
        } catch (IOException e) {
            System.out.println("ERROR: Unsuccessful patch of content modification toggle\nCould not read file: " + e.getMessage());
        }
    }

    public static void lunarConfigSectionModifier(String jsonPath, String startString) {
        Path configPath = Path.of("src/Data/Configuration_Sync/Game Configuration/LunarConfigMoons.cfg");
        try (FileReader reader = new FileReader(jsonPath)) {
            JsonObject jsonFile = JsonParser.parseReader(reader).getAsJsonObject();
            try {
                List<String> lines = new ArrayList<>(Files.readAllLines(configPath, StandardCharsets.UTF_8));
                String name = null;
                int index = 0;
                boolean changed = false;
                for (String line : lines) {
                    if (line.startsWith("[")) {
                        name = line.substring(1, line.indexOf('-') - 1);
                    } else if (line.startsWith(startString)) {
                        if (name != null && jsonFile.has(name) && !(shouldIgnore("moons", name))) {
                            String data = jsonFile.get(name).getAsString();
                            lines.set(index, startString + data);
                            changed = true;
                        }
                    }
                    index++;
                }
                if (changed) {
                    Files.write(configPath, lines, StandardCharsets.UTF_8);
                    System.out.println("Success: Completed patch of " + startString.substring(0, startString.length() - 3));
                } else {
                    System.out.println("No matching settings found for " + startString.substring(0, startString.length() - 3));
                }
            } catch (IOException e) {
                System.out.println("ERROR: Unsuccessful patch of " + startString.substring(0, startString.length() - 3) + "\nCould not read file: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("ERROR: Unsuccessful patch of " + startString.substring(0, startString.length() - 3) + "\nCould not read file: " + e.getMessage());
        }
    }

    public static boolean shouldIgnore(String category, String item) throws IOException {
        Path path = Path.of("src/Data/Configuration_Sync/ignore.json");
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject ignoreList = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray names = ignoreList.getAsJsonArray(category.toLowerCase(Locale.ROOT));
            if (names == null) {
                System.out.println("No ignore list found for " + category);
                return false;
            }
            for (JsonElement name : names) {
                if ((name.getAsString()).equals(item)) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            System.out.println("ERROR: Could not access ignore list\nCould not read file: " + e.getMessage());
            throw e;
        }
    }

    public static void viewIgnoreList(String category) {
        Path path = Path.of("src/Data/Configuration_Sync/ignore.json");
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject ignoreList = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray names = ignoreList.getAsJsonArray(category.toLowerCase(Locale.ROOT));
            System.out.println("Ignore List: " + category);
            if (names == null) {
                System.out.println("No ignore list found for " + category);
                return;
            }
            for (JsonElement name : names) {
                System.out.println(name.getAsString());
            }
            System.out.println();
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }
}
