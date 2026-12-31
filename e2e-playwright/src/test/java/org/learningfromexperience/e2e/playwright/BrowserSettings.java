package org.learningfromexperience.e2e.playwright;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * How the browser tests run, decided once per test JVM. Everything has a sensible default, so a student only clones
 * the repository and runs a test; each setting can still be chosen with a system property (-D...):
 * <ul>
 *   <li>{@code e2e.browser}: {@code auto} (default) uses the Google Chrome installed on the computer, else the
 *       installed Microsoft Edge, and only if neither is there falls back to a browser that has to be downloaded.
 *       {@code chrome}, {@code msedge} or {@code chromium} picks one.</li>
 *   <li>{@code e2e.headed}: {@code auto} (default) shows the browser when the computer has a screen and hides it on
 *       a server or in CI; {@code true} or {@code false} decides.</li>
 *   <li>{@code e2e.slowmo}: milliseconds to wait after each browser step, for watching or recording (default 0).</li>
 * </ul>
 * When the test runs under a debugger, the waits for the shop are long, so a pause at a breakpoint does not end the
 * test on a timeout.
 */
final class BrowserSettings {

    /** A browser that may be installed on the computer. */
    enum Browser {
        CHROME("Google Chrome"), MSEDGE("Microsoft Edge"), CHROMIUM("Chromium");

        final String label;

        Browser(String label) {
            this.label = label;
        }
    }

    static final boolean DEBUGGING = ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
            .anyMatch(argument -> argument.contains("jdwp"));
    static final boolean HEADED = headed();
    static final int SLOW_MO_MILLIS = Math.max(0, Integer.getInteger("e2e.slowmo", 0));
    /** How long to wait for the shop to answer an action (a page, an order, a message). */
    static final Duration ACTION_TIMEOUT = DEBUGGING ? Duration.ofMinutes(10) : Duration.ofSeconds(20);
    /** How long an expectation about the page may take to come true before it fails. */
    static final Duration EXPECTATION_TIMEOUT = Duration.ofSeconds(5);

    private BrowserSettings() {
    }

    /** The browsers to try, in order: the one asked for, or the installed ones first. */
    static List<Browser> browsersToTry() {
        String asked = setting("e2e.browser");
        if (!asked.equals("auto")) {
            return List.of(switch (asked) {
                case "chrome" -> Browser.CHROME;
                case "msedge", "edge" -> Browser.MSEDGE;
                case "chromium" -> Browser.CHROMIUM;
                default -> throw new IllegalArgumentException(
                        "e2e.browser must be auto, chrome, msedge or chromium, not " + asked);
            });
        }
        List<Browser> order = new ArrayList<>();
        if (installed(Browser.CHROME)) order.add(Browser.CHROME);
        if (installed(Browser.MSEDGE)) order.add(Browser.MSEDGE);
        order.add(Browser.CHROMIUM);
        return order;
    }

    /** One line that says how the tests run, printed once. */
    static void report(Browser browser, String how) {
        System.out.printf("[e2e] Browser: %s (%s), %s%s%s%n", browser.label, how, HEADED ? "visible" : "hidden",
                SLOW_MO_MILLIS > 0 ? ", slow-mo " + SLOW_MO_MILLIS + " ms" : "",
                DEBUGGING ? ", debugger attached: waits up to " + ACTION_TIMEOUT.toMinutes() + " min" : "");
    }

    static boolean installed(Browser browser) {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        List<Path> candidates = new ArrayList<>();
        if (os.contains("win")) {
            for (String base : new String[]{System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"),
                    System.getenv("LOCALAPPDATA")}) {
                if (base == null) continue;
                if (browser == Browser.CHROME) candidates.add(Path.of(base, "Google", "Chrome", "Application", "chrome.exe"));
                if (browser == Browser.MSEDGE) candidates.add(Path.of(base, "Microsoft", "Edge", "Application", "msedge.exe"));
            }
        } else if (os.contains("mac")) {
            if (browser == Browser.CHROME) candidates.add(Path.of("/Applications/Google Chrome.app"));
            if (browser == Browser.MSEDGE) candidates.add(Path.of("/Applications/Microsoft Edge.app"));
        } else {
            String[] names = browser == Browser.CHROME ? new String[]{"google-chrome", "google-chrome-stable"}
                    : browser == Browser.MSEDGE ? new String[]{"microsoft-edge", "microsoft-edge-stable"} : new String[0];
            String path = System.getenv("PATH");
            if (path != null) {
                for (String dir : path.split(java.io.File.pathSeparator)) {
                    for (String name : names) candidates.add(Path.of(dir, name));
                }
            }
        }
        return candidates.stream().anyMatch(Files::exists);
    }

    private static boolean headed() {
        String asked = setting("e2e.headed");
        if (asked.equals("true") || asked.equals("false")) return Boolean.parseBoolean(asked);
        if (System.getenv("CI") != null) return false;
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win") || os.contains("mac")) return true;
        return System.getenv("DISPLAY") != null || System.getenv("WAYLAND_DISPLAY") != null;
    }

    /** A setting from -D, lower case; "auto" when it is not given (or left as Maven's unresolved ${...}). */
    private static String setting(String name) {
        String value = System.getProperty(name, "auto").strip().toLowerCase(Locale.ROOT);
        return value.isEmpty() || value.startsWith("${") ? "auto" : value;
    }
}
