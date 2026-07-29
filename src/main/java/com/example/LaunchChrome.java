package com.example;

import java.util.Arrays;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class LaunchChrome {
    public static void main(String[] args) {
       // String url = (args.length > 0) ? args[0] : "https://discvr.ai/";
        String url = (args.length > 0) ? args[0] : " https://www.testerrank.com/banking";
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                    .setHeadless(false)
                    .setChannel("chrome")
                    .setArgs(Arrays.asList("--start-maximized"));
            try (Browser browser = playwright.chromium().launch(options)) {
                Browser.NewContextOptions ctxOptions = new Browser.NewContextOptions()
                        .setViewportSize(null);
                try (BrowserContext context = browser.newContext(ctxOptions)) {
                    Page page = context.newPage();
                    page.navigate(url);
                    System.out.println("Opened page title: " + page.title());
                    // Keep the browser open briefly so you can see it (10s)
                    Thread.sleep(10000);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
