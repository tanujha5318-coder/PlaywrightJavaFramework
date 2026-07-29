package com.example;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.listener.TestListener;
import com.microsoft.playwright.Page;

@ExtendWith(TestListener.class)
public class HelloWorldTest {

    @Test
    void opensExampleDotCom() {
        Page page = TestListener.getPage();
        page.navigate("https://www.testerrank.com/banking");
        String title = page.title();
        assertTrue(
            title.toLowerCase().contains("banking portal | testerrank"),
            "Expected title to contain Banking Portal | TesterRank but was: " + title
        );

        page.waitForTimeout(2000);
    }
}