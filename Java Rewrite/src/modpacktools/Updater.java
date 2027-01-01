package modpacktools;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Scanner;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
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
            System.out.println();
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
                    return;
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
            String settings = Files.readString(Path.of("src/Data/Updater/settings.json"));
            int delaySeconds = JsonParser.parseString(settings).getAsJsonObject().get("server_delay").getAsInt();
            boolean firstRequest = true;
            for (String line : lines) {
                if (line.stripTrailing().endsWith(",") || line.stripTrailing().endsWith("\"")) {
                    mod = line;
                    author = line.substring(line.indexOf("\"") + 1, line.indexOf("-"));
                    name = line.substring(line.indexOf("-") + 1, line.lastIndexOf("-"));
                    version = line.substring(line.indexOf("-", line.indexOf("-") + 1) + 1, line.lastIndexOf("\""));
                    if (!firstRequest) {
                        try {
                            java.util.concurrent.TimeUnit.SECONDS.sleep(delaySeconds);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    response = shouldUpdate(author, name, version);
                    firstRequest = false;
                    System.out.print(line + " ");
                    if (null == response) {
                        System.out.println(" - " + version);
                    } else
                        switch (response) {
                            case "Error" -> System.out.println("❌ Error! - " + version);
                            default -> {
                                if (line.stripTrailing().endsWith(",")) {
                                    lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\",");
                                } else {
                                    lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\"");
                                }
                                System.out.println("✅ Updated! - " + version + " -> " + response);
                            }
                        }

                } else {
                    System.out.println(line + " ");
                }
                index++;
            }
            Files.write(packagePath, lines, StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.out.println("ERROR: Could not read package_list.txt\n" + e);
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
                return "Error";
            } else {
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                JsonObject latest = json.getAsJsonObject("latest");
                String responseVersion = latest.get("version_number").getAsString();
                if (responseVersion.equals(version)) {
                    return null;
                } else {
                    return responseVersion;
                }
            }
        } catch (Exception e) {
            System.out.println("ERROR: Could not access " + e);
            return "Error";
        }
    }

    public static void distribute() {
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        String currentSection = "Core";
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            JsonArray mods = new JsonArray();
            for (String line : lines) {
                if (line.startsWith("Cosmetic") || line.startsWith("Cosmos") || line.startsWith("Extra")) {
                    Path path = Path.of("src/Data/Updater/" + currentSection + "/manifest.json");
                    JsonObject manifest = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                    manifest.add("dependencies", mods);
                    Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(manifest));
                    currentSection = line.strip();
                    mods = new JsonArray();
                } else if (line.stripTrailing().endsWith("\"") || line.stripTrailing().endsWith(",")) {
                    mods.add(line.strip().substring(1, line.strip().indexOf("\"", 1)));
                }
            }
            if (!lines.isEmpty()) {
                Path path = Path.of("src/Data/Updater/" + currentSection + "/manifest.json");
                JsonObject manifest = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                manifest.add("dependencies", mods);
                Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(manifest));
            }
            System.out.println("Success! Distributed sections to individual files");
        } catch (Exception e) {
            System.out.println("ERROR: Could not access " + e);
        }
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
            System.out.println("Success! Added " + mod.trim());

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
        for (String nameOuter : List.of("Core", "Cosmetics", "Cosmos", "Extra", "Main")) {
            Path current = Path.of("src/Data/Updater", nameOuter);
            Path output = Path.of("src/Data/Updater/Packages", nameOuter + ".zip");
            List<String> files = new ArrayList<>(List.of("manifest.json", "README.md", "icon.png"));
            if (nameOuter.equals("Main")) {
                files.add("CHANGELOG.md");
            }

            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(output))) {
                for (String nameInner : files) {
                    zip.putNextEntry(new ZipEntry(nameInner));
                    Files.copy(current.resolve(nameInner), zip);
                    zip.closeEntry();
                }
            } catch (IOException e) {
                System.out.println("Could not create " + nameOuter + ".zip: " + e.getMessage());
                continue;
            }
            System.out.print("Upload " + output.getFileName() + "? (y/n): ");
            if (!input.hasNext())
                return;
            if (!input.next().equalsIgnoreCase("y")) {
                continue;
            }
            try {
                JsonObject body = new JsonObject();
                body.addProperty("filename", output.getFileName().toString());
                body.addProperty("file_size_bytes", Files.size(output));
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://thunderstore.io/api/experimental/usermedia/initiate-upload/"))
                        .header("Authorization", "Bearer " + getSetting("token").getAsString())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                        .build();
                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println(nameOuter + ": HTTP " + response.statusCode());
                if (response.statusCode() / 100 != 2) {
                    continue;
                }
                JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject();
                String uploadId = result.getAsJsonObject("user_media").get("uuid").getAsString();
                JsonArray parts = result.getAsJsonArray("upload_urls");
                System.out.println(nameOuter + ":" + parts.size() + " parts to upload");
                JsonArray receipts = new JsonArray();
                for (JsonElement part : parts) {
                    JsonObject info = part.getAsJsonObject();
                    int number = info.get("part_number").getAsInt();
                    long offset = info.get("offset").getAsLong();
                    int length = info.get("length").getAsInt();
                    String url = info.get("url").getAsString();
                    System.out.println("Part " + number + ": read " + length + " bytes starting at " + offset);

                    byte[] bytes = new byte[length];
                    try (RandomAccessFile zipFile = new RandomAccessFile(output.toFile(), "r")) {
                        zipFile.seek(offset);
                        zipFile.readFully(bytes);
                    }
                    byte[] digest = MessageDigest.getInstance("MD5").digest(bytes);
                    String checksum = Base64.getEncoder().encodeToString(digest);
                    HttpRequest put = HttpRequest.newBuilder(URI.create(url))
                            .header("Content-MD5", checksum)
                            .PUT(HttpRequest.BodyPublishers.ofByteArray(bytes))
                            .build();
                    HttpResponse<Void> sent = client.send(put, HttpResponse.BodyHandlers.discarding());
                    if (sent.statusCode() / 100 != 2) {
                        throw new IOException("Part " + number + " failed: HTTP " + sent.statusCode());
                    }
                    String etag = sent.headers().firstValue("ETag").orElse("");
                    if (etag.isEmpty()) {
                        throw new IOException("Missing ETag for part " + number);
                    }
                    JsonObject receipt = new JsonObject();
                    receipt.addProperty("PartNumber", number);
                    receipt.addProperty("ETag", etag);
                    receipts.add(receipt);
                }
            } catch (IOException | NoSuchAlgorithmException e) {
                System.out.println("Could not upload " + nameOuter + ": " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Upload interrupted.");
                return;
            }
        }

    }

    public static JsonElement getSetting(String query) {
        try {
            String settings = Files.readString(Path.of("src/Data/Updater/settings.json"));
            return JsonParser.parseString(settings).getAsJsonObject().get(query);
        } catch (Exception e) {
            return null;
        }
    }

    public static void setSetting(String key, String newItem) {
        try {
            Path path = Path.of("src/Data/Updater/settings.json");
            JsonObject settings = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            if ("server_delay".equals(key)) {
                int delay = Integer.parseInt(newItem.trim());
                if (delay < 0)
                    throw new NumberFormatException();
                settings.addProperty(key, delay);
            } else {
                settings.addProperty(key, newItem);
            }
            Files.writeString(path, new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(settings));

        } catch (NumberFormatException e) {
            System.out.println("Server delay must be a nonnegative whole number.");
        } catch (Exception e) {
            System.out.println("Could not save " + key + ": " + e.getMessage());
        }
    }

    public static void settings() {
        while (true) {
            System.out.println(
                    "Choose an action to perform\n1: Modify Token\n2: Modify Server Delay\n3: Modify Name\n4: Modify Game\n5: Modify Author\n6: Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext())
                    return;
                input.next();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            if (choice != 6) {
            } else {
                return;
            }
            String key = switch (choice) {
                case 1 -> "token";
                case 2 -> "server_delay";
                case 3 -> "name";
                case 4 -> "game";
                case 5 -> "author";
                default -> null;
            };
            if (key == null) {
                System.out.println("Please enter a valid choice: 1 through 6.");
                continue;
            }
            if (!input.hasNextLine())
                return;
            input.nextLine();
            String label = key.replace('_', ' ');
            if (!key.equals("token"))
                System.out.println("Current " + label + ": " + getSetting(key));
            System.out.println("Enter the new " + label + ":");
            if (!input.hasNextLine())
                return;
            setSetting(key, input.nextLine());
        }
    }

    public static void prepareAndPublish() {
        System.out.println("Status: Updating mods");
        updateMods();
        System.out.println("Status: Distributing modlist");
        distribute();
        while (true) {
        System.out.println("Proceed with upload? (y/n)");
        if (!input.hasNext()) return;
        String choice = input.next().toLowerCase();
        switch (choice) {
            case "y" -> {
                System.out.println("Status: Uploading");
                upload();
                return;
            }
            case "n" -> {
                System.out.println("Cancelling upload");
                return;
            }
            default -> {System.out.println("Invalid input, enter y or n");}
        }
    }
    }
}
