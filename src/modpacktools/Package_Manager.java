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

public class Package_Manager {
    public static Scanner input = Main.input;
    private static final String RESET = "\033[0m";
    private static final String GREEN = "\033[38;2;158;206;106m";
    private static final String RED = "\033[38;2;247;118;142m";
    private static final String BLUE = "\033[38;2;125;207;255m";
    private static final String PURPLE = "\033[38;2;187;154;247m";
    private static final String WHITE = "\033[38;2;192;202;245m";
    private static final String GRAY = "\033[38;2;86;95;137m";

    public static void mainMenu() {
        while (true) {
            System.out.println(
                    "Choose an action to perform:\n\n[1] Update Mods\n[2] Distribute\n[3] Add Mod\n[4] Remove Mod\n[5] Upload\n[6] Settings\n[7] Prepare and publish\n[8] Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext())
                    return;
                input.next();
                System.out.println();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            System.out.println();
            switch (choice) {
                case 1 -> {
                    updateMods();
                    System.out.print("\nPress Enter to continue...");
                    input.nextLine();
                    input.nextLine();
                    System.out.println();
                }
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
            long startTime = System.nanoTime();
            String mod;
            String name;
            String author;
            String version;
            String response;
            int index = 0;
            String settings = Files.readString(Path.of("src/Data/Updater/settings.json"));
            int delaySeconds = JsonParser.parseString(settings).getAsJsonObject().get("server_delay").getAsInt();
            boolean firstRequest = true;
            int total = 0;
            int current = 0;
            int updated = 0;
            int failed = 0;

            // Find total mod count for progress bar
            for (String line : lines) {
                if (line.stripTrailing().endsWith(",") ||
                        line.stripTrailing().endsWith("\"")) {
                    total++;
                }
            }
            System.out.print("\033[?25l");
            displayProgress(current, total, updated, failed);
            for (String line : lines) {
                // Checks if current line is a mod line
                if (line.stripTrailing().endsWith(",") || line.stripTrailing().endsWith("\"")) {
                    author = line.substring(line.indexOf("\"") + 1, line.indexOf("-"));
                    name = line.substring(line.indexOf("-") + 1, line.lastIndexOf("-"));
                    version = line.substring(line.indexOf("-", line.indexOf("-") + 1) + 1, line.lastIndexOf("\""));
                    // Disable delay if it's the first request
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
                    mod = author + "-" + name;
                    // Reset space for progress bar
                    clearProgress();
                    // No update response
                    if (null == response) {
                        System.out.printf("%s%-40s - %s%s%n", WHITE, mod, version, RESET);
                    } else
                        switch (response) {
                            // Error response
                            case "Error" -> {
                                failed++;
                                System.out.printf("%s%-40s - ✗ Failed to retrieve version%s%n", RED, mod, RESET);
                            }
                            // Update response
                            default -> {
                                updated++;
                                if (line.stripTrailing().endsWith(",")) {
                                    lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\",");
                                } else {
                                    lines.set(index, line.substring(0, line.lastIndexOf('-') + 1) + response + "\"");
                                }
                                System.out.printf("%s%-40s - ✓ %s → %s%s%n", GREEN, mod, version, response, RESET);
                            }
                        }

                    // Increase mod count and display progress bar
                    current++;
                    displayProgress(current, total, updated, failed);
                }

                // Check if line contains a section
                else if (line.startsWith("Core") || line.startsWith("Cosmos") || line.startsWith("Cosmetics")
                        || line.startsWith("Extra")) {
                    // Reset space for progress bar
                    clearProgress();
                    System.out.println("\n" + PURPLE + "Updating packages in section: " + line.strip() + RESET + "\n");
                    // Display progress bar
                    displayProgress(current, total, updated, failed);
                }
                // Increase index to track current line
                index++;
            }
            System.out.print("\033[?25h"); // Show cursor
            System.out.println("\n");
            Files.write(packagePath, lines, StandardCharsets.UTF_8);

            // Track time and print
            double elapsed = (System.nanoTime() - startTime) / 1_000_000_000.0;
            System.out.printf("%sCompleted in %.2f seconds.%s%n", BLUE, elapsed, RESET);
        } catch (Exception e) {
            System.out.println("ERROR: Could not read package_list.txt\n" + e);
        }
        finally {
            System.out.print("\033[?25h"); // Show cursor
            System.out.flush();
        }
    }

    public static void displayProgress(int current, int total, int updated, int failed) {
        int width = 25;
        int percentage = 100;
        int filled = width;
        if (total > 0) {
            // Calculate percentage, obvious lol
            percentage = current * 100 / total;

            // Calculate how much of the progress bar should be filled
            filled = current * width / total;
        }

        // Create the progress bar with calculated filled space and empty space
        String bar = "█".repeat(filled) + "░".repeat(width - filled);

        // Check which bar to print
        if (current == total) {
            System.out.printf("\n\n\r%s%s%s %3d%% (%d/%d)\n\n%s✓  %d Updated%s  │  %s%d Current%s  │  %s✗  %d Failed%s\n", BLUE, bar, RESET, percentage, current, total, GREEN, updated, RESET, WHITE, current - updated - failed, RESET, RED, failed, RESET);
        } else {
            System.out.printf("\n\n\r%s%s%s %3d%% │ %d/%d │ %s✓  %d%s │ %s✗  %d%s", BLUE, bar, RESET, percentage, current, total, GREEN, updated, RESET, RED, failed, RESET);
        }

        // Make print and data appear as soon as method is called
        System.out.flush();
    }

    public static void clearProgress() {
        // Clear the progress bar and move the cursor up two lines
        System.out.print("\r\033[2K\033[2A\r");
        System.out.flush();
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
            if (response.statusCode() != 200) {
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
            System.out.println("Success! Distributed sections to individual files\n");
        } catch (Exception e) {
            System.out.println("ERROR: Could not access " + e + "\n");
        }
    }

    public static void addMod() {
        String mod = null;
        boolean done = false;

        String section = null;
        while (!done) {
            System.out.println("Enter the section the mod should be (core/cosmos/cosmetics/extra):\n");
            if (!input.hasNextLine()) {
                return;
            }
            section = input.nextLine().trim();
            System.out.println();
            if (section.matches("(?i)core|cosmos|cosmetics|extra"))
                break;
            System.out.println("Please enter a valid section.\n");
        }
        done = false;
        section = section.substring(0, 1).toUpperCase() + section.substring(1).toLowerCase();
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            int index = 0;
            String currentSection = null;
            while (!done) {
                System.out.println(
                        "Enter full mod string (e.g. ScienceBird-Universal_Radar-1.0.6) (Type 'back' to return to the menu)\n");
                if (!input.hasNextLine()) {
                    return;
                }
                mod = input.nextLine().trim();
                System.out.println();
                if (mod.equalsIgnoreCase("back")) {
                    return;
                }
                if (!mod.matches("[A-Za-z0-9_]+-[A-Za-z0-9_]+-\\d+\\.\\d+\\.\\d+")) {
                    System.out.println("Please enter a valid mod identifer.");
                    continue;
                }
                String modExcludeVersion = mod.substring(0, mod.trim().indexOf('-', mod.trim().indexOf('-') + 1));
                mod = "          " + "\"" + mod + "\"";
                modExcludeVersion = "          " + "\"" + modExcludeVersion + "-";
                boolean found = false;
                for (String line : lines) {
                    if (line.startsWith(modExcludeVersion) || line.startsWith(modExcludeVersion + ",")) {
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
            System.out.println("Success! Added " + mod.trim() + "\n");

        } catch (java.io.IOException e) {
            System.out.println("Could not read " + packagePath + ": " + e.getMessage() + "\n");
        }
    }

    public static void removeMod() {
        String mod = null;
        boolean done = false;
        while (!done) {
            System.out.println(
                    "Enter full mod string (e.g. ScienceBird-Universal_Radar-1.0.6) (Type 'back' to return to the menu)\n");
            if (!input.hasNextLine()) {
                return;
            }
            mod = input.nextLine().trim();
            System.out.println();
            if (mod.equalsIgnoreCase("back")) {
                return;
            }
            if (mod.matches("[A-Za-z0-9_]+-[A-Za-z0-9_]+-\\d+\\.\\d+\\.\\d+"))
                break;
            System.out.println("Please enter a valid mod identifer.");
        }
        Path packagePath = Path.of("src/Data/Updater/package_list.txt");
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(packagePath, StandardCharsets.UTF_8));
            int index = 0;
            String modId = mod.substring(0, mod.lastIndexOf('-'));
            String entryPrefix = "\"" + modId + "-";
            int indexToRemove = -1;
            for (String line : lines) {
                if (line.stripLeading().startsWith(entryPrefix)) {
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
                String removed = lines.remove(indexToRemove).strip().replaceFirst(",$", "");
                Files.write(packagePath, lines, StandardCharsets.UTF_8);
                System.out.println("Success: Removed " + removed + " from list.\n");
            } else {
                System.out.println("ERROR: Could not find " + modId + " in list.\n");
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

            try {
                Files.createDirectories(output.getParent());
            } catch (IOException e) {
                System.out.println("Could not create package directory: " + e.getMessage());
                return;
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
            String answer = input.next();
            System.out.println();
            if (!answer.equalsIgnoreCase("y")) {
                continue;
            }
            try {
                JsonObject body = new JsonObject();
                body.addProperty("filename", output.getFileName().toString());
                body.addProperty("file_size_bytes", Files.size(output));
                String authorization = "Bearer " + getSetting("token").getAsString();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://thunderstore.io/api/experimental/usermedia/initiate-upload/"))
                        .header("Authorization", authorization)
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
                JsonObject finish = new JsonObject();
                finish.add("parts", receipts);
                postUploadStep(client, authorization, "usermedia/" + uploadId + "/finish-upload/", finish);

                JsonObject submission = new JsonObject();
                submission.addProperty("upload_uuid", uploadId);
                submission.addProperty("author_name", getSetting("author").getAsString());
                JsonArray communities = new JsonArray();
                String game = getSetting("game").getAsString();
                communities.add(game);
                submission.add("communities", communities);
                JsonArray categories = new JsonArray();
                categories.add("modpacks");
                JsonObject communityCategories = new JsonObject();
                communityCategories.add(game, categories);
                submission.add("community_categories", communityCategories);
                submission.addProperty("has_nsfw_content", false);
                postUploadStep(client, authorization, "submission/submit/", submission);
                System.out.println("Published " + output.getFileName());
            } catch (IOException | NoSuchAlgorithmException e) {
                System.out.println("Could not upload " + nameOuter + ": " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Upload interrupted.");
                return;
            }
        }

    }

    private static void postUploadStep(HttpClient client, String authorization, String endpoint, JsonObject body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://thunderstore.io/api/experimental/" + endpoint))
                .header("Authorization", authorization)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IOException(endpoint + " returned HTTP " + response.statusCode() + ": " + response.body());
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
                    "Choose an action to perform\n\n[1] Modify Token\n[2] Modify Server Delay\n[3] Modify Name\n[4] Modify Game\n[5] Modify Author\n[6] Back\n");
            if (!input.hasNextInt()) {
                if (!input.hasNext())
                    return;
                input.next();
                System.out.println();
                System.out.println("Please enter a number.\n");
                continue;
            }
            int choice = input.nextInt();
            System.out.println();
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
            System.out.println();
        }
    }

    public static void prepareAndPublish() {
        System.out.println("Status: Updating mods");
        updateMods();
        System.out.println("Status: Distributing modlist");
        distribute();
        while (true) {
            System.out.println("Proceed with upload? (y/n)");
            if (!input.hasNext())
                return;
            String choice = input.next().toLowerCase();
            System.out.println();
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
                default -> {
                    System.out.println("Invalid input, enter y or n");
                }
            }
        }
    }
}
