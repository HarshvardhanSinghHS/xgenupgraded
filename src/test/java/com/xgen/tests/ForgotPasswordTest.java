package com.xgen.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.xgen.base.BaseClass;
import com.xgen.pages.ForgotPasswordPage;
import com.xgen.utils.TestDataReader;

public class ForgotPasswordTest extends BaseClass
{
	private static final Logger log = LogManager.getLogger(ForgotPasswordTest.class);

	@Test(priority = 1, description = "Verify instruction message when reset password email option is selected")
	public void verifyResetPasswordViaEmail()
	{
		test = extent.createTest("Forgot Password | Reset Instructions", "Verify ResetPasswordViaEmail");

		log.info("========== TEST STARTED : Reset Password Instruction ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		test.info("Step 1: Switch to top frame");

		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		test.info("Step 2: Enter registered email");

		forgotPassword.clickNextButton();
		test.info("Step 3: Click Next");

		forgotPassword.clickForgotPasswordLink();
		test.info("Step 4: Click Forgot Password link");

		forgotPassword.clickResetPasswordNext();
		test.info("Step 5: Click Reset Password Next");

		forgotPassword.clickSendPasswordEmail();
		test.info("Step 6: Select Send Password Email option");

		WebElement messageElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("labelEReset")));
		String actualMessage = messageElement.getText().trim();
		String expectedMessage = "To Reset Your Password , follow the instructions sent to your";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Expected instruction message not displayed. Found: " + actualMessage);

		log.info("verifyResetPasswordViaEmail passed");
		test.pass("Verify Reset Password Via Email");
	}

	@Test(priority = 2, description = "Verify successful password reset with valid security answers")
	public void verifySuccessfulPasswordResetUsingSecurityQuestions()
	{
		test = extent.createTest("Forgot Password | Successful Reset",
				"Verify password reset using valid security questions");

		log.info("========== TEST STARTED : Successful Password Reset ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();

		forgotPassword.enterPetName(TestDataReader.getData("validPetName"));
		forgotPassword.enterCityName(TestDataReader.getData("validCity"));
		forgotPassword.enterCountryName(TestDataReader.getData("validCountry"));
		forgotPassword.clickResetPasswordNextButton();

		forgotPassword.enterNewPassword("123");
		forgotPassword.enterRePassword("123");
		forgotPassword.clickChangePassword();

		WebElement successElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("labelPassChange")));
		String actualMessage = successElement.getText().trim();
		String expectedMessage = "Congratulations !! Your password has been changed successfully.";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Password reset success message not displayed. Found: " + actualMessage);

		log.info("Password reset completed successfully");
		test.pass("Password reset completed successfully");
	}

	@Test(priority = 3, description = "Verify error when password is not entered")
	public void verifyErrorWhenPasswordIsMissing()
	{
		test = extent.createTest("Forgot Password | Missing Password",
				"Verify validation error when password is not entered");

		log.info("========== TEST STARTED : Missing Password Validation ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.enterPetName(TestDataReader.getData("validPetName"));
		forgotPassword.enterCityName(TestDataReader.getData("validCity"));
		forgotPassword.enterCountryName(TestDataReader.getData("validCountry"));
		forgotPassword.clickResetPasswordNextButton();
		forgotPassword.clickChangePassword();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("changePasswordError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "Password length must be greater than 2 characters and less than 21 characters";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Password validation error not displayed. Found: " + actualMessage);

		log.info("Password mandatory validation verified");
		test.pass("Password validation error displayed correctly");
	}

	@Test(priority = 4, description = "Verify error when password and confirm password do not match")
	public void verifyErrorForPasswordMismatch()
	{
		test = extent.createTest("Forgot Password | Password Mismatch",
				"Verify validation error when password and confirm password do not match");

		log.info("========== TEST STARTED : Password Mismatch Validation ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.enterPetName(TestDataReader.getData("validPetName"));
		forgotPassword.enterCityName(TestDataReader.getData("validCity"));
		forgotPassword.enterCountryName(TestDataReader.getData("validCountry"));
		forgotPassword.clickResetPasswordNextButton();

		forgotPassword.enterNewPassword(TestDataReader.getData("validPassword"));
		forgotPassword.enterRePassword(TestDataReader.getData("invalidPassword"));
		forgotPassword.clickChangePassword();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("changePasswordError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "Password does not match, Please retype password.";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Password mismatch error not displayed. Found: " + actualMessage);

		log.info("Password mismatch validation verified successfully");
		test.pass("Password mismatch validation message displayed correctly");
	}

	@Test(priority = 5, description = "Verify error when security answers are skipped")
	public void verifyErrorWhenSecurityAnswersAreBlank()
	{
		test = extent.createTest("Forgot Password | Blank Security Answers",
				"Verify error message when security answers are not provided");

		log.info("========== TEST STARTED : Blank Security Answers ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.clickResetPasswordNextButton();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("skipQueError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "Hint Answer can not be Blank";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Security answer validation error not shown. Found: " + actualMessage);

		log.info("Security answer blank validation verified");
		test.pass("Error displayed when security answers are blank");
	}

	@Test(priority = 6, description = "Verify error when city name is not provided")
	public void verifyErrorWhenCityNameIsBlank()
	{
		test = extent.createTest("Forgot Password | Blank City",
				"Verify validation error when city name is not provided");

		log.info("========== TEST STARTED : Blank City Validation ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.enterPetName(TestDataReader.getData("validPetName"));
		forgotPassword.clickResetPasswordNextButton();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("skipQueError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "City name can not be Blank";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"City validation error not displayed. Found: " + actualMessage);

		log.info("City blank validation verified");
		test.pass("Error displayed when city name is blank");
	}

	@Test(priority = 7, description = "Verify error when country name is not provided")
	public void verifyErrorWhenCountryNameIsBlank()
	{
		test = extent.createTest("Forgot Password | Blank Country",
				"Verify validation error when country name is not provided");

		log.info("========== TEST STARTED : Blank Country Validation ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.enterPetName(TestDataReader.getData("validPetName"));
		forgotPassword.enterCityName(TestDataReader.getData("validCity"));
		forgotPassword.clickResetPasswordNextButton();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("skipQueError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "Country name can not be Blank";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Country validation error not displayed. Found: " + actualMessage);

		log.info("Country blank validation verified");
		test.pass("Error displayed when country name is blank");
	}

	@Test(priority = 8, description = "Verify error when incorrect security answers are provided")
	public void verifyErrorForIncorrectSecurityAnswers()
	{
		test = extent.createTest("Forgot Password | Incorrect Security Answers",
				"Verify error message when incorrect security answers are provided");

		log.info("========== TEST STARTED : Incorrect Security Answers ==========");
		test.info("Test execution started");

		ForgotPasswordPage forgotPassword = new ForgotPasswordPage(driver, wait);

		driver.switchTo().frame("topFrame");
		forgotPassword.enterEmail(TestDataReader.getData("validEmail"));
		forgotPassword.clickNextButton();
		forgotPassword.clickForgotPasswordLink();
		forgotPassword.clickResetPasswordNext();
		forgotPassword.clickSendDifferentVerificationOption();
		forgotPassword.enterPetName(TestDataReader.getData("invalidPetName"));
		forgotPassword.enterCityName(TestDataReader.getData("invalidCity"));
		forgotPassword.enterCountryName(TestDataReader.getData("invalidCountry"));
		forgotPassword.clickResetPasswordNextButton();

		WebElement errorElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("skipQueError")));
		String actualMessage = errorElement.getText().trim();
		String expectedMessage = "Wrong User Information !";

		Assert.assertTrue(actualMessage.contains(expectedMessage),
				"Incorrect security answer error not displayed. Found: " + actualMessage);

		log.info("Incorrect security answers validation verified");
		test.pass("Error displayed for incorrect security answers");
	}
}
