package com.xgen.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.xgen.base.BaseClass;
import com.xgen.pages.ForgotEmailPage;
import com.xgen.utils.TestDataReader;

public class ForgotEmailTest extends BaseClass
{
	private static final Logger log = LogManager.getLogger(ForgotEmailTest.class);

	@Test(priority = 1, description = "Verify error message when mobile number is not provided")
	public void testForgotEmailWithoutMobileNumber() throws InterruptedException
	{
		test = extent.createTest("Forgot Email - No Mobile Number", "Verify error when mobile number is empty");

		log.info("========== Forgot Email Test Started: No Mobile Number ==========");
		test.info("Test execution started");

		ForgotEmailPage forgotEmail = new ForgotEmailPage(driver, wait);

		driver.switchTo().frame("topFrame");
		test.info("Step 1: Switch to top frame");

		forgotEmail.openForgotPasswordLink();
		test.info("Step 2: Click 'Forgot Password' link");

		forgotEmail.clickNextBtn();
		test.info("Step 3: Click 'Next' button without mobile number");

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("mobileError")));
		String actualError = errorElement.getText().trim();
		String expectedError = "Please Provide Mobile Number!";

		Assert.assertTrue(actualError.contains(expectedError),
				"Test failed: Expected error message not shown. Found: " + actualError);

		log.info("Test passed: Correct error message displayed for empty mobile number");
		test.pass("Error message verified for empty mobile number");
	}

	@Test(priority = 2, description = "Verify error message for non-existent mobile number")
	public void testForgotEmailWithInvalidMobileNumber() throws InterruptedException
	{
		test = extent.createTest("Forgot Email - Invalid Mobile Number",
				"Verify error when mobile number does not exist");

		log.info("========== Forgot Email Test Started: Invalid Mobile Number ==========");
		test.info("Test execution started");

		String invalidMobile = TestDataReader.getData("invalidMobileNumber");
		ForgotEmailPage forgotEmail = new ForgotEmailPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotEmail.openForgotPasswordLink();
		driver.switchTo().defaultContent();
		driver.switchTo().frame("topFrame");

		forgotEmail.submitMobileNumber(invalidMobile);
		test.info("Step 3: Enter invalid mobile number");

		forgotEmail.clickNextBtn();
		test.info("Step 4: Click 'Next' button");

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("mobileError")));
		String actualError = errorElement.getText().trim();
		String expectedError = "Mobile Number not Exists!";

		Assert.assertTrue(actualError.contains(expectedError),
				"Test failed: Expected error message not shown. Found: " + actualError);

		log.info("Test passed: Correct error message displayed for non-existent mobile number");
		test.pass("Error message verified for non-existent mobile number");
	}

	@Test(priority = 3, description = "Verify error message for mobile number exceeding 10 digits")
	public void testForgotEmailWithLongMobileNumber() throws InterruptedException
	{
		test = extent.createTest("Forgot Email - Mobile Number Too Long",
				"Verify error when mobile number exceeds 10 digits");

		log.info("========== Forgot Email Test Started: Mobile Number Too Long ==========");
		test.info("Test execution started");

		String longMobile = TestDataReader.getData("invalidMobileNumberTooLong");
		ForgotEmailPage forgotEmail = new ForgotEmailPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotEmail.openForgotPasswordLink();
		driver.switchTo().defaultContent();
		driver.switchTo().frame("topFrame");

		forgotEmail.submitMobileNumber(longMobile);
		test.info("Step 1: Enter mobile number exceeding 10 digits");

		forgotEmail.clickNextBtn();
		test.info("Step 2: Click 'Next' button");

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("mobileError")));
		String actualError = errorElement.getText().trim();
		String expectedError = "Please put 10 digit mobile number";

		Assert.assertTrue(actualError.contains(expectedError),
				"Test failed: Expected error message not shown. Found: " + actualError);

		log.info("Test passed: Correct error message displayed for mobile number exceeding 10 digits");
		test.pass("Error message verified for long mobile number");
	}

	@Test(priority = 4, description = "Verify error message for mobile number containing alphabets")
	public void testForgotEmailWithAlphabetsInMobile() throws InterruptedException
	{
		test = extent.createTest("Forgot Email - Mobile Number With Alphabets",
				"Verify error when mobile number contains letters");

		log.info("========== Forgot Email Test Started: Mobile Number With Alphabets ==========");
		test.info("Test execution started");

		String alphaMobile = TestDataReader.getData("invalidMobileNumberAlphabets");
		ForgotEmailPage forgotEmail = new ForgotEmailPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotEmail.openForgotPasswordLink();
		driver.switchTo().defaultContent();
		driver.switchTo().frame("topFrame");

		forgotEmail.submitMobileNumber(alphaMobile);
		test.info("Step 1: Enter mobile number containing letters");

		forgotEmail.clickNextBtn();
		test.info("Step 2: Click 'Next' button");

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("mobileError")));
		String actualError = errorElement.getText().trim();
		String expectedError = "Not a valid number";

		Assert.assertTrue(actualError.contains(expectedError),
				"Test failed: Expected error message not shown. Found: " + actualError);

		log.info("Test passed: Correct error message displayed for mobile number with alphabets");
		test.pass("Error message verified for mobile number with alphabets");
	}
}
