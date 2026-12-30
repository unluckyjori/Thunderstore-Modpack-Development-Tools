package modpacktools;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Updater {
    public static Scanner input = Main.input;

    public static void mainMenu() {
        while (true) {
            System.out.println(
                    "Choose an action to perform\n1: Update Mods\n2: Distribute\n3: Add Mod\n4: Remove Mod\n5: Upload\n6: Settings\n7: Prepare and publish\n8: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext())
                    return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            switch (choice) {
                case 1 -> updateMods();
                case 2 -> distribute();
                case 3, 4 -> {
                    if (input.hasNextLine())
                        input.nextLine();
                    if (choice == 3)
                        addMod();
                    else
                        removeMod();
                }
                case 5 -> upload();
                case 6 -> settings();
                case 7 -> prepareAndPublish();
                case 8 -> {
                    Main.mainMenu();
                }
                default -> System.out.println("Please enter a valid choice: 1 through 8\n");
            }
        }
    }

    public static void updateMods() {
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            String mod;
            String name;
            String author;
            String version;
            String response;
            int index = 0;
            for (String line : lines) {
                System.out.println(line);
                if (line.endsWith(",") || line.endsWith("\"")) {
                    mod = line;
                    author = line.substring(line.indexOf("\"") + 1, line.indexOf("-"));
                    name = line.substring(line.indexOf("-") + 1, line.lastIndexOf("-"));
                    version = line.substring(line.indexOf("-", line.indexOf("-") + 1) + 1, line.lastIndexOf("\""));
                    response = shouldUpdate(author, name, version);
                    if (response != null) {
                        if (line.endsWith(",")) {
                            lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\",");
                        }
                        else {
                            lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\"");
                        }
                    }
                    System.out.print(version + "->" + response + "✅");
                }
                index++;
            }
            Files.write(packagePath, lines, StandardCharsets.UTF_8);
        } catch (Exception e) {

        }
    }

    public static String shouldUpdate(String author, String name, String version) {
        try {

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://thunderstore.io/api/experimental/package/" + author
                            + "/" + name + "/"))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (!(response.statusCode() == 200)) {
                System.out.println("Error: Invalid response");
                return null;
            }
            else {
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonObject latest = json.getAsJsonObject("latest");
            String responseVersion = latest.get("version_number").getAsString();
            if (responseVersion.equals(version)) {
                return null;
            }
            else {
                return responseVersion;
            }
        }
        } 
        catch (Exception e) 
        {
            System.out.println("ERROR: Could not access " + e);
            return null;
        }
    }

    public static void distribute() {
    }

    public static void addMod() {
        String mod = null;
        boolean done = false;

        String section = null;
        while (!done) {
            System.out.println("Enter the section the mod should be (core/cosmos/cosmetics/extra):");
            if (!input.hasNextLine()) {
                return;
            }
            section = input.nextLine().trim();
            if (section.matches("(?i)core|cosmos|cosmetics|extra"))
                break;
            System.out.println("Please enter a valid section.");
        }
        done = false;
        section = section.substring(0, 1).toUpperCase() + section.substring(1).toLowerCase();
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            int index = 0;
            String currentSection = null;
            while (!done) {
                System.out.println("Enter full mod string (e.g. ScienceBird-Universal_Radar-1.0.6): ");
                if (!input.hasNextLine()) {
                    return;
                }
                mod = input.nextLine().trim();
                if (!mod.matches("[A-Za-z0-9_]+-[A-Za-z0-9_]+-\\d+\\.\\d+\\.\\d+")) {
                    System.out.println("Please enter a valid mod identifer.");
                    continue;
                }
                mod = "          " + "\"" + mod + "\"";
                boolean found = false;
                for (String line : lines) {
                    if (line.equals(mod) || line.equals(mod + ",")) {
                        found = true;
                    }
                }
                if (found) {
                    System.out.println("That mod is already listed.");
                } else {
                    break;
                }
            }
            int lastModIndex = 0;

            // Painful code bock below :(
            for (String line : lines) {
                if (line.startsWith("Core") || line.startsWith("Cosmetics") || line.startsWith("Cosmos")
                        || line.startsWith("Extra") || index == lines.size() - 1) {
                    if (!(line.startsWith("Core")) && currentSection.equals(section)) {
                        if (index == lines.size() - 1 && (line.trim().startsWith("\""))) {
                            lastModIndex = index;
                        }
                        lines.set(lastModIndex, (lines.get(lastModIndex)).stripTrailing() + ",");
                        lines.add(lastModIndex + 1, mod);
                        break;
                    }
                    currentSection = line;
                }
                if (line.trim().startsWith("\"")) {
                    lastModIndex = index;
                } else if ((line.startsWith("Core") || line.startsWith("Cosmetics") || line.startsWith("Cosmos")
                        || line.startsWith("Extra")) && !(lines.get(index + 1)).trim().startsWith("\"")
                        && line.equals(section)) {
                    lines.add(index + 1, mod);
                    break;
                }
                index++;
            }
            Files.write(packagePath, lines, StandardCharsets.UTF_8);

        } catch (java.io.IOException e) {
            System.out.println("Could not read " + packagePath + ": " + e.getMessage());
        }
    }

    public static void removeMod() {
        String mod = null;
        boolean done = false;
        while (!done) {
            System.out.println("Enter full mod string (e.g. ScienceBird-Universal_Radar-1.0.6): ");
            if (!input.hasNextLine()) {
                return;
            }
            mod = input.nextLine().trim();
            if (mod.matches("[A-Za-z0-9_]+-[A-Za-z0-9_]+-\\d+\\.\\d+\\.\\d+"))
                break;
            System.out.println("Please enter a mod identifer.");
        }
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            int index = 0;
            mod = "          " + "\"" + mod + "\"";
            int indexToRemove = -1;
            for (String line : lines) {
                if (line.equals(mod) || line.equals(mod + ",")) {
                    if (!(line.stripTrailing().endsWith(",")) && (lines.get(index - 1).endsWith(","))) {
                        lines.set(index - 1,
                                lines.get(index - 1).stripTrailing().substring(0, lines.get(index - 1).length() - 1));
                    }
                    indexToRemove = index;
                    break;
                }
                index++;
            }
            if (!(indexToRemove == -1)) {
                lines.remove(indexToRemove);
                Files.write(packagePath, lines, StandardCharsets.UTF_8);
                System.out.println("Success: Removed " + mod + " from list.");
            } else {
                System.out.println("ERROR: Could not find " + mod + " from list.");
            }

        } catch (java.io.IOException e) {
            System.out.println("Could not read " + packagePath + ": " + e.getMessage());
        }
    }

    public static void upload() {
    }

    public static void settings() {
    }

    public static void prepareAndPublish() {
    }
}
