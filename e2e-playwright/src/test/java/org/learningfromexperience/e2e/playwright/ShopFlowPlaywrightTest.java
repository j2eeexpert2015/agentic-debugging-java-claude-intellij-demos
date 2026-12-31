package org.learningfromexperience.e2e.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.SelectOption;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.learningfromexperience.shopflow.ShopFlowApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Starts ShopFlow on a random port in the same JVM and drives it with Playwright.
 * Every test starts from freshly reset demo data in a new browser context.
 * Playwright uses the Google Chrome or Microsoft Edge installed on the computer, so nothing has to be downloaded; only
 * if neither is there does it download its own Chromium. The browser is visible when the computer has a screen.
 * See {@link BrowserSettings} for the settings (-De2e.browser, -De2e.headed, -De2e.slowmo).
 */
@SpringBootTest(classes = ShopFlowApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("e2e")
abstract class ShopFlowPlaywrightTest {

    static final double ACTION_TIMEOUT_MILLIS = BrowserSettings.ACTION_TIMEOUT.toMillis();

    private static Playwright playwright;
    private static Browser browser;

    @Value("${local.server.port}")
    private int port;

    private BrowserContext context;
    protected Page page;

    @BeforeAll
    static void launchBrowser() {
        RuntimeException lastFailure = null;
        for (BrowserSettings.Browser candidate : BrowserSettings.browsersToTry()) {
            try {
                BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                        .setHeadless(!BrowserSettings.HEADED)
                        .setSlowMo(BrowserSettings.SLOW_MO_MILLIS);
                if (candidate == BrowserSettings.Browser.CHROMIUM) {
                    // Last resort: Playwright downloads its own Chromium the first time (a large download).
                    playwright = Playwright.create();
                    browser = playwright.chromium().launch(options);
                    BrowserSettings.report(candidate, "Playwright's own, downloaded the first time");
                } else {
                    // An installed browser: tell Playwright not to download any browser of its own.
                    playwright = Playwright.create(new Playwright.CreateOptions().setEnv(withoutBrowserDownload()));
                    browser = playwright.chromium().launch(options.setChannel(
                            candidate == BrowserSettings.Browser.CHROME ? "chrome" : "msedge"));
                    BrowserSettings.report(candidate, "installed");
                }
                return;
            } catch (RuntimeException e) {
                lastFailure = e;
                System.out.println("[e2e] " + candidate.label + " could not start: " + firstLine(e));
                closeBrowser();
            }
        }
        throw new IllegalStateException("No browser could start. Install Google Chrome or Microsoft Edge, or see the "
                + "Troubleshooting section of the README.", lastFailure);
    }

    private static Map<String, String> withoutBrowserDownload() {
        Map<String, String> env = new HashMap<>(System.getenv());
        env.put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
        return env;
    }

    private static String firstLine(Exception e) {
        String message = String.valueOf(e.getMessage()).strip();
        int newline = message.indexOf('\n');
        return newline < 0 ? message : message.substring(0, newline);
    }

    @AfterAll
    static void closeBrowser() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
    }

    @BeforeEach
    void freshShopAndBrowser() throws Exception {
        resetDemoData();
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1360, 900));
        if (BrowserSettings.DEBUGGING) {
            // A pause at a breakpoint in ShopFlow must not end the test on a timeout.
            context.setDefaultTimeout(ACTION_TIMEOUT_MILLIS);
            context.setDefaultNavigationTimeout(ACTION_TIMEOUT_MILLIS);
        }
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        if (context != null) {
            context.close();
        }
    }

    /* ---------- Navigation ---------- */

    protected String baseUrl() {
        return "http://localhost:" + port;
    }

    protected void openShop() {
        page.navigate(baseUrl());
        page.locator("#product-grid .product").nth(7).waitFor();
    }

    /** Opens the shop with a delivery region already chosen, so the first catalog load is for that region. */
    protected void openShopIn(String region) {
        page.addInitScript("try { localStorage.setItem('shopflow.region', '" + region + "'); } catch (e) {}");
        openShop();
    }

    protected void showMyOrders() {
        page.locator("[data-testid=nav-orders]").click();
        page.locator("#order-list .order, #order-list .orders-empty").first().waitFor();
    }

    protected void showNotifications() {
        page.locator("[data-testid=nav-notifications]").click();
        page.locator("#email-list .email, #email-list .orders-empty").first().waitFor();
    }

    protected void showShop() {
        page.locator("[data-testid=nav-shop]").click();
        page.locator("#product-grid .product").nth(7).waitFor();
    }

    /* ---------- Actions ---------- */

    protected void selectCustomer(String name) {
        page.locator("[data-testid=customer-select]").selectOption(new SelectOption().setLabel(name));
    }

    protected void selectRegion(String regionId) {
        page.locator("[data-testid=region-select]").selectOption(regionId);
    }

    protected void addToCart(String productId, int times) {
        for (int i = 0; i < times; i++) {
            product(productId).locator("[data-testid=add-to-cart]").click();
        }
    }

    /** Clicks Place order and returns the text of the success or error message that follows. */
    protected String placeOrder() {
        clearMessages();
        page.locator("[data-testid=place-order]").click();
        return waitForResultMessage();
    }

    /** Clicks Buy now on a product and returns the text of the success or error message that follows. */
    protected String buyNow(String productId) {
        clearMessages();
        product(productId).locator("[data-testid=buy-now]").click();
        return waitForResultMessage();
    }

    protected void resetFromTheUi() {
        page.locator("[data-testid=reset-demo-data]").click();
        page.locator("[data-testid=toast-info]").first().waitFor();
    }

    /* ---------- Reading the page ---------- */

    protected Locator product(String productId) {
        return page.locator("[data-testid=product-" + productId + "]");
    }

    protected Locator priceOf(String productId) {
        return product(productId).locator("[data-testid=price]");
    }

    protected Locator stockOf(String productId) {
        return product(productId).locator("[data-testid=stock-badge]");
    }

    protected Locator cartTotal() {
        return page.locator("[data-testid=cart-total]");
    }

    protected Locator orders() {
        return page.locator("#order-list .order");
    }

    protected List<Long> orderIds() {
        return orders().all().stream()
                .map(order -> Long.valueOf(order.getAttribute("data-testid").substring("order-".length())))
                .toList();
    }

    protected Locator emailSubjects() {
        return page.locator("[data-testid=email-subject]");
    }

    protected static Long orderNumberIn(String message) {
        return Long.valueOf(message.replaceAll(".*#(\\d+).*", "$1"));
    }

    /* ---------- Helpers ---------- */

    private void clearMessages() {
        page.evaluate("document.getElementById('toasts').innerHTML = ''");
    }

    private String waitForResultMessage() {
        Locator message = page.locator("[data-testid=toast-success], [data-testid=toast-error]").first();
        message.waitFor(new Locator.WaitForOptions().setTimeout(ACTION_TIMEOUT_MILLIS));
        return message.textContent();
    }

    private void resetDemoData() throws Exception {
        HttpResponse<Void> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/api/demo/reset"))
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build(),
                HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() != 204) {
            throw new IllegalStateException("Reset demo data failed with HTTP " + response.statusCode());
        }
    }
}
