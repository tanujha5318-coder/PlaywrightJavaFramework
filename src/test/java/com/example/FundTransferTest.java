package com.example;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.listener.TestListener;
import com.microsoft.playwright.Page;

@ExtendWith(TestListener.class)
public class FundTransferTest {

    @Test
    void completeFundTransferAndVerifyBalanceDecrease() {
        Page page = TestListener.getPage();

        // 1. Login and capture the starting balance
        page.navigate("https://www.testerrank.com/banking/login");
        page.waitForLoadState();
        page.fill("input[name='userId']", "rahul@netbank.com");
        page.fill("input[type='password']", "Bank@123");
        page.click("button#loginBtn");
        page.waitForURL("**/dashboard");

        int initialBalance = readSavingsBalance(page);

        // 2. Navigate to the Fund Transfer page
        page.locator("a[data-testid='nav-fund-transfer']").click();
        page.waitForURL("**/transfer");

        // 3. Select transfer type and beneficiary
        page.locator("button:has-text('NEFT')").click();
        page.locator("button:has-text('Continue')").click();
        page.locator("button:has-text('Rajesh Kumar')").click();
        page.locator("button:has-text('Continue')").click();

        // 4. Enter transfer amount and submit
        page.locator("input[type='number'], input[aria-label='Amount'], input[placeholder*='Amount']").first().fill("20");

        var purposeField = page.locator("textarea, input[placeholder*='e.g.'], input[placeholder*='remark'], input[aria-label*='remark'], input[aria-label*='purpose']").first();
        purposeField.waitFor();
        if (purposeField.count() > 0) {
            purposeField.fill("Test transfer automation");
        }

        page.locator("button:has-text('Continue')").last().click();
        page.locator("button:has-text('Confirm & Send OTP')").click();

        // 5. Complete OTP step with a static OTP value
        if (page.locator("text=OTP Verification").isVisible()) {
            String otp = "123456";
            for (int i = 0; i < otp.length(); i++) {
                page.fill("#transferOtp" + i, String.valueOf(otp.charAt(i)));
            }
            page.locator("button[data-testid='verifyOtpBtn']").click();
        }

        // 6. Verify confirmation, navigate to dashboard, and validate updated balance
        boolean confirmationVisible = page.locator("h2[data-testid='successMessage']").isVisible()
                || page.locator("text=Transfer Successful!").isVisible()
                || page.locator("text=Transfer Completed").isVisible();
        assertTrue(confirmationVisible, "Expected a transfer confirmation message after completion");

        if (page.locator("text=Go to Dashboard").count() > 0) {
            page.locator("text=Go to Dashboard").first().click();
            page.waitForURL("**/dashboard");
            page.waitForTimeout(1000);
        }

        int updatedBalance = readSavingsBalance(page);

        assertTrue(updatedBalance < initialBalance,
                "Expected balance to decrease after the transfer. Initial: " + initialBalance + ", Updated: " + updatedBalance);
    }

    private int readSavingsBalance(Page page) {
        String balanceText = page.locator("text=Savings Account")
                .locator("xpath=..")
                .locator("text=/₹\\s*[0-9,]+/")
                .first()
                .textContent();
        if (balanceText == null) {
            return 0;
        }
        Matcher matcher = Pattern.compile("₹\\s*([0-9,]+)").matcher(balanceText);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1).replace(",", ""));
        }
        return extractBalance(balanceText);
    }

    private int extractBalance(String balanceText) {
        if (balanceText == null) {
            return 0;
        }
        Matcher matcher = Pattern.compile("([0-9,]+)").matcher(balanceText);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1).replace(",", ""));
        }
        return 0;
    }
}
