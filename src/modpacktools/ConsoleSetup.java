package modpacktools;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ConsoleSetup {

    public static void initialize() {
        if (System.getProperty("os.name").startsWith("Windows")) {
            try {
                Process process = new ProcessBuilder(
                        "cmd.exe", "/d", "/c", "chcp 65001 >nul"
                ).inheritIO().start();

                if (process.waitFor() != 0) {
                    return;
                }

            } catch (IOException e) {
                return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        System.setOut(new PrintStream(
                System.out, true, StandardCharsets.UTF_8));

        System.setErr(new PrintStream(
                System.err, true, StandardCharsets.UTF_8));
    }
}