package com.example;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.listener.TestListener;
import com.microsoft.playwright.Page;

@ExtendWith(TestListener.class)
public class AddBeneficiaryTest {

    @Test
    void addNewBeneficiary() {
        Page page = TestListener.getPage();

        // 1. Log in to the Banking portal
        page.navigate("https://www.testerrank.com/banking");
        page.waitForTimeout(2000);
        page.click("//a[contains(text(),'Login')]");
        // wait for pre-Login page to load
        page.waitForTimeout(2000);

        // Replace selectors below if your app uses different attributes
        page.fill("input[name='userId']", "rahul@netbank.com");
        page.fill("input[name='password']", "Bank@123");
        page.click("button[type='submit']");

        // wait for post-login page to load
        page.waitForTimeout(2000);

        // 2. Navigate to the Beneficiary Management page (click the Beneficiary link)
        // Try common link texts - adjust selector if necessary   text=Beneficiaries
        page.click("//span[contains(text(),'Beneficiaries')]");
        page.waitForTimeout(1000);

        // 3. Click Add New Beneficiary  text=Add New Beneficiary
        page.click("//button[@id='addBeneficiaryBtn']");
        page.waitForTimeout(500);

        // 4. Fill in beneficiary name, account number, and bank details
        String beneficiaryName = "Test Beneficiary";
        String accountNumber = "1234567890";
        String reEnterAccountNumber = "1234567890";
        String bankIFSC = "ICIC0000555";
        String nickName ="Raj-ICICI";

        // Adjust these input selectors to match the real form
        page.fill("//input[@id='beneName']", beneficiaryName);
        page.fill("//input[@id='beneAccNo']", accountNumber);
        page.fill("//input[@id='beneConfirmAccNo']", reEnterAccountNumber);
        page.fill("//input[@id='beneIfsc']", bankIFSC);
        page.fill("//input[@id='beneNickname']", nickName);

        // 5. Submit the form
        page.click("//button[@id='submitBeneBtn']");

        // Wait for the beneficiary to appear in the list
        try {
            page.waitForSelector("text=" + beneficiaryName, new Page.WaitForSelectorOptions().setTimeout(5000));
        } catch (Exception e) {
            // ignore - assertion below will fail if not present
        }

        // Verify the beneficiary appears in the list
        assertTrue(page.locator("//div[@id='beneSuccessMsg']").isVisible(), "Expected beneficiary to appear in the list");

        page.waitForTimeout(1000);
    }
}
