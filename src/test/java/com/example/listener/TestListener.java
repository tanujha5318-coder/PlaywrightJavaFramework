package com.example.listener;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import com.example.utils.FileUtils;
import com.example.utils.LoggerUtil;
import com.example.utils.ReportUtil;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class TestListener implements BeforeAllCallback, AfterAllCallback, BeforeEachCallback, TestWatcher {
    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext context;
    private static Page page;
    private static final Logger logger = LoggerUtil.getLogger();
    private static final DateTimeFormatter SCREENSHOT_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static Page getPage() {
        return page;
    }

    @Override
    public void beforeAll(ExtensionContext extensionContext) throws Exception {
        logger.info("Starting Playwright");
        FileUtils.ensureDir("target/screenshots");
        ReportUtil.initReport();

        try {
            playwright = Playwright.create();
            BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                    .setHeadless(false)
                    .setArgs(java.util.Arrays.asList("--start-maximized"));

            try {
                options.setChannel("chrome");
                browser = playwright.chromium().launch(options);
                logger.info("Launched browser using Chrome channel");
            } catch (Exception chromeException) {
                logger.warning(() -> "Chrome channel launch failed, retrying with default browser: " + chromeException.getMessage());
                browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setArgs(java.util.Arrays.asList("--start-maximized")));
            }

            Browser.NewContextOptions ctxOptions = new Browser.NewContextOptions().setViewportSize(null);
            context = browser.newContext(ctxOptions);
        } catch (Exception e) {
            logger.severe(() -> "Failed to initialize Playwright: " + e.getMessage());
            ReportUtil.finalizeReport();
            throw e;
        }
    }

    @Override
    public void afterAll(ExtensionContext extensionContext) throws Exception {
        logger.info("Closing Playwright");
        try {
            if (context != null) context.close();
            if (browser != null) browser.close();
            if (playwright != null) playwright.close();
        } finally {
            ReportUtil.finalizeReport();
        }
    }

    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        if (context == null) {
            logger.warning("Browser context is not available, creating one before the next test");
            Browser.NewContextOptions ctxOptions = new Browser.NewContextOptions().setViewportSize(null);
            context = browser.newContext(ctxOptions);
        }
        page = context.newPage();
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        String className = currentClassName(context);
        String testName = currentTestName(context);
        logger.info(() -> "Test passed: " + testName);
        String screenshot = takeScreenshot(testName);
        ReportUtil.logTest(className, testName, "PASSED", screenshot);
        ReportUtil.refreshReport();
        closePage();
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String className = currentClassName(context);
        String testName = currentTestName(context);
        logger.severe(() -> "Test failed: " + testName + " - " + cause.getMessage());
        String screenshot = takeScreenshot(testName);
        ReportUtil.logTest(className, testName, "FAILED", screenshot);
        ReportUtil.refreshReport();
        closePage();
    }

    @Override
    public void testDisabled(ExtensionContext context, java.util.Optional<String> reason) {
        String className = currentClassName(context);
        String testName = currentTestName(context);
        ReportUtil.logTest(className, testName, "SKIPPED", null);
        ReportUtil.refreshReport();
        closePage();
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        String className = currentClassName(context);
        String testName = currentTestName(context);
        ReportUtil.logTest(className, testName, "ABORTED", null);
        ReportUtil.refreshReport();
        closePage();
    }

    private String currentClassName(ExtensionContext context) {
        return context.getTestClass().map(Class::getName).orElse("UnknownClass");
    }

    private String currentTestName(ExtensionContext context) {
        return context.getTestMethod().map(java.lang.reflect.Method::getName).orElse(context.getDisplayName());
    }

    private String takeScreenshot(String testName) {
        try {
            if (page == null) {
                return null;
            }
            String timestamp = LocalDateTime.now().format(SCREENSHOT_TIMESTAMP);
            String fileName = testName.replaceAll("[^a-zA-Z0-9-_]", "_") + "_" + timestamp + ".png";
            String filePath = Paths.get("target", "screenshots", fileName).toString();
            page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(filePath)));
            return Paths.get("..", "screenshots", fileName).toString().replace("\\", "/");
        } catch (Exception e) {
            logger.severe(() -> "Failed to take screenshot: " + e.getMessage());
            return null;
        }
    }

    private void closePage() {
        if (page != null) {
            try {
                page.close();
            } catch (Exception e) {
                logger.warning(() -> "Failed to close page cleanly: " + e.getMessage());
            } finally {
                page = null;
            }
        }
    }
}
