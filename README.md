# ShopFlow and Debugging Lab

> [!IMPORTANT]
> **Taking the course? The lessons, the prompts for Claude Code and the solutions are in the course repository:**
> **[agentic-debugging-java-claude-intellij-course](https://github.com/j2eeexpert2015/agentic-debugging-java-claude-intellij-course)**
>
> Clone it into a separate folder next to this one, not inside it. Claude Code works in this folder, and it must not
> find the prompts or the answers here.

Java applications for debugging practice:

| Folder | What it is |
|---|---|
| `shopflow/` | **ShopFlow**, a small online shop built with Spring Boot: catalog with regional prices, cart checkout, Buy now, orders, invoices, loyalty points and email notifications |
| `debugging-lab/` | **Debugging Lab**, plain Java programs without a server: a discount batch over 1,000 customers, a bank transaction import, a loyalty points batch, a flash sale, a handling fee batch, and promotion pricing with its tests |
| `backoffice/` | **ShopFlow Back Office**, a second Spring Boot application (port 8082) for the shop's staff: customer prices, supplier and warehouse stock, coupons, shipping quotes, pick requests, membership tiers and order administration |
| `e2e-playwright/` | Optional browser tests for ShopFlow with **Playwright for Java** (JUnit 5) |
| `e2e-selenium/` | Optional browser tests for ShopFlow with **Selenium WebDriver** (JUnit 5, Chrome) |

## Requirements

- JDK 21 or later
- IntelliJ IDEA 2026.3 or later

## Open the project in IntelliJ IDEA

1. **File → Open…** and choose this folder (the one with the top-level `pom.xml`).
2. Trust the project and wait until the Maven import has finished.
3. To start a program, open its main class (for example `ShopFlowApplication`) and click the green arrow next to
   `main`. IntelliJ IDEA then keeps a run configuration of the same name in the toolbar.

## Run ShopFlow

- In IntelliJ IDEA: run `ShopFlowApplication` (module `shopflow`), then open http://localhost:8080
- From a terminal: `mvnw.cmd -pl shopflow spring-boot:run` on Windows, `./mvnw -pl shopflow spring-boot:run` on macOS and Linux

ShopFlow uses an in-memory database. Every start, and the **Reset demo data** button, put the shop back
into the same starting state. After a start, `GET /api/demo/ready` returns
`200` as soon as the demo data is there.

## Run the Back Office

- In IntelliJ IDEA: run `BackOfficeApplication` (module `backoffice`), then open http://localhost:8082
- From a terminal: `mvnw.cmd -pl backoffice spring-boot:run`

The Back Office uses its own in-memory database. Every start, and its **Reset demo data** button, put it back into
the same starting state. ShopFlow and the Back Office can run at the same time.

## Run the Debugging Lab programs

In IntelliJ IDEA, run the program's main class: `DiscountBatchApplication`, `TransactionImportApplication`,
`PointsBatchApplication`, `FlashSaleApplication` or `HandlingFeeBatchApplication` (module `debugging-lab`). Or from a
terminal:

```
mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.discountbatch.DiscountBatchApplication
mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.transactionimport.TransactionImportApplication
mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.loyaltypoints.PointsBatchApplication
mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.flashsale.FlashSaleApplication
mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.feebatch.HandlingFeeBatchApplication
```

## Build

```
mvnw.cmd clean package
```

Tests tagged `flaky` are not part of the Maven build; run them from IntelliJ IDEA. To run every test of a module, select
its `src/test/java` folder in the Project tool window (for example `shopflow/src/test/java`) and press **Ctrl+Shift+F10**
(or right-click it and choose Run).

## Browser tests (optional)

`e2e-playwright` and `e2e-selenium` contain JUnit 5 browser tests, one module per tool. They are optional: they
are only part of the build when you switch on their Maven profile, so the normal build never downloads a browser.

### How a browser test runs

- **It starts ShopFlow itself.** You don't need to start ShopFlow first, and a ShopFlow you already have running
  on port 8080 doesn't get in the way.
- **It is this repository's ShopFlow.** The browser modules use the `shopflow` module next to them, built from your
  local code. A change you make in `shopflow/` is in the next test run.
- **Test and shop run in one Java process.** ShopFlow starts on a free random port inside the test's JVM, with
  freshly reset demo data, and each test opens a new browser. So when you **debug** a browser test in IntelliJ
  IDEA, a breakpoint in ShopFlow's code pauses while the browser is waiting: one debug session covers both.
- **Pauses don't end the test.** When a browser test runs under the debugger, it waits up to 10 minutes for the
  shop to answer, so a pause at a breakpoint doesn't make it fail on a timeout. In a normal run it waits 20 seconds.
- **It uses the browser you already have.** Both modules use the Google Chrome installed on your computer, or else
  the installed Microsoft Edge, so nothing has to be downloaded. Only if neither is there does Playwright download
  its own Chromium (a large download), and Selenium Manager Chrome for Testing.
- **You see the browser.** On a computer with a screen the browser opens visibly; in CI or on a server without a
  screen it runs hidden. The first line of the test output says what was chosen, for example
  `[e2e] Browser: Microsoft Edge (installed), visible`.

Run all browser tests:

```
mvnw.cmd -pl e2e-playwright -am verify -Pe2e-playwright
mvnw.cmd -pl e2e-selenium -am verify -Pe2e-selenium
```

Run only some areas with `-De2e.areas=` (comma-separated JUnit tags):

```
mvnw.cmd -pl e2e-playwright -am verify -Pe2e-playwright -De2e.areas=checkout,pricing
```

Settings, all optional (with Maven as `-D...`; in IntelliJ IDEA in the test's run configuration under **VM options**):

| Setting | Default | What it does |
|---|---|---|
| `e2e.browser` | `auto` | `auto`: installed Chrome, else installed Edge, else a downloaded browser. Or `chrome`, `msedge`, `chromium` |
| `e2e.headed` | `auto` | `auto`: visible when the computer has a screen, hidden in CI. Or `true`, `false` |
| `e2e.slowmo` | `0` | Playwright only: milliseconds to wait after each browser step, for watching or recording (for example `300`) |

| Area tag | What it covers |
|---|---|
| `catalog` | Products, prices, stock badges |
| `pricing` | Regional prices |
| `cart` | Adding, changing and totalling cart lines |
| `checkout` | Cart checkout and the order in My Orders |
| `buy-now` | Buy now with the saved card |
| `orders` | My Orders: orders, loyalty points, invoice links |
| `customers` | Switching between Asha and Ravi |
| `loyalty` | Loyalty points |
| `notifications` | Order confirmation emails |
| `reset` | Reset demo data |
| `e2e` | All of the above (the default) |

**In IntelliJ IDEA:** open the **Maven** tool window, tick the `e2e-playwright` and/or `e2e-selenium` profile
under **Profiles**, and reload the project. The modules then appear and you can run or debug any test from the
editor.

### Troubleshooting the browser tests

| What you see | What to do |
|---|---|
| `Google Chrome could not start` and `Microsoft Edge could not start`, then a long download | Neither browser is installed (or both are blocked). Install Chrome or Edge, or let the download finish once |
| Chrome or Edge opens and closes at once, or a message about browser policy | Your organization's browser policy may block automated control. Run with `-De2e.browser=chromium` to use a browser of the test tools' own |
| The download of Playwright's Chromium fails behind a company proxy | Install Chrome or Edge instead (the default then needs no download), or set `HTTPS_PROXY` before running |
| Windows: Playwright's Chromium fails with a missing `msvcp140_1.dll` | Only Playwright's own Chromium needs the Microsoft Visual C++ Redistributable: `winget install --id Microsoft.VCRedist.2015+.x64 -e`, or use the installed Chrome or Edge |

## Licence

[Apache License 2.0](LICENSE)
