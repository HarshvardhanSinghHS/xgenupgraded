package com.xgen.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.xgen.base.BaseClass;
import com.xgen.pages.ComposeMailPage;
import com.xgen.utils.TestDataReader;

public class ComposeMailTest extends BaseClass
{
	private static final Logger log = LogManager.getLogger(ComposeMailTest.class);

	@Test(priority = 1, description = "Verify Compose Mail window opens with all mandatory fields and actions")
	public void verifyComposeWindowOpens()
	{
		test = extent.createTest("Compose Mail | UI Validation",
				"Validate mandatory fields, controls and actions in Compose window");

		log.info("========== TEST STARTED : Compose Window UI Validation ==========");
		test.info("Precondition → User logged in");

		loginToMail();

		ComposeMailPage composePage = new ComposeMailPage(driver, wait);
		test.info("Step 1 → Initialize ComposeMailPage");

		log.info("Opening compose window");
		test.info("Step 2 → Click Compose button");
		composePage.clickComposeMailbtn();

		log.info("Validating UI elements visibility");
		test.info("Step 3 → Validate all fields and controls");

		SoftAssert softAssert = new SoftAssert();

		checkField(composePage.isToFieldVisible(), "To Field", softAssert);
		checkField(composePage.isSubjectFieldVisible(), "Subject Field", softAssert);
		checkField(composePage.isBodyFieldVisible(), "Body Field", softAssert);
		checkField(composePage.isCcButtonVisible(), "CC Button", softAssert);
		checkField(composePage.isBccButtonVisible(), "BCC Button", softAssert);
		checkField(composePage.isSendButtonVisible(), "Send Button", softAssert);
		checkField(composePage.isFormattingOptionVisible(), "Formatting Option", softAssert);
		checkField(composePage.isAttachmentButtonVisible(), "Attachment Button", softAssert);
		checkField(composePage.isInlineImageButtonVisible(), "Inline Image Button", softAssert);
		checkField(composePage.isDeliveryReportButtonVisible(), "Delivery Report", softAssert);
		checkField(composePage.isReadReceiptButtonVisible(), "Read Receipt", softAssert);
		checkField(composePage.isSaveDraftButtonVisible(), "Save Draft Button", softAssert);

		log.info("All UI elements validated");
		test.pass("Compose UI validation successful");

		softAssert.assertAll();
	}

	private void checkField(boolean isVisible, String fieldName, SoftAssert softAssert)
	{
		log.info("Validating visibility → {}", fieldName);
		test.info("Checking → " + fieldName);

		if (isVisible)
		{
			log.info("{} visible", fieldName);
			test.pass(fieldName + " visible");
		}
		else
		{
			log.error("{} not visible", fieldName);
			test.fail(fieldName + " not visible");
		}
		softAssert.assertTrue(isVisible, fieldName + " not visible");
	}

	@Test(priority = 2, description = "Verify sending email with all fields")
	public void verifySendMailWithAllFields() throws InterruptedException
	{
		test = extent.createTest("Compose Mail | Send Mail Flow",
				"Validate validations, attachments, inline image, draft and send functionality");

		log.info("========== TEST STARTED : Send Mail Flow ==========");
		test.info("Precondition → Login");

		loginToMail();

		String composeToMail = TestDataReader.getData("composeToMail");
		String composeCcMail = TestDataReader.getData("composeCcMail");
		String composeBccMail = TestDataReader.getData("composeBccMail");
		String composeSubject = TestDataReader.getData("composeSubject");
		String composeBodyText = TestDataReader.getData("composeBodyText");
		String attachment = TestDataReader.getData("composeAttachment");
		String inlineImage = TestDataReader.getData("composeInlineImage");
		String invalidComposeToMail = TestDataReader.getData("invalidComposeToMail");
		String invalidComposeCcMail = TestDataReader.getData("invalidComposeCcMail");
		String invalidComposeBccMail = TestDataReader.getData("invalidComposeBccMail");

		ComposeMailPage composePage = new ComposeMailPage(driver, wait);
		test.info("Step 1 → Initialize ComposeMailPage");

		composePage.clickComposeMailbtn();
		test.info("Step 2 → Click Compose");

		// Blank To validation
		composePage.clickComposeSendbtn();
		String toast = composePage.getToastMessageAndWaitToDisappear();
		Assert.assertTrue(toast.contains("To Field Cannot be left blank"));
		test.pass("Blank To validation verified");

		// Invalid To validation
		composePage.enterToEmail(invalidComposeToMail);
		composePage.clickComposeSendbtn();
		String toast1 = composePage.getToastMessageAndWaitToDisappear();
		Assert.assertTrue(toast1.contains("not recognized"));
		test.pass("Invalid To validation verified");

		// Valid To → blank subject alert
		composePage.clearToField();
		composePage.enterToEmail(composeToMail);
		composePage.clickComposeSendbtn();
		Alert alert = wait.until(ExpectedConditions.alertIsPresent());
		Assert.assertTrue(alert.getText().contains("Subject is blank"));
		alert.dismiss();
		test.pass("Subject alert validated");

		// Invalid CC validation
		composePage.clickCcButton();
		composePage.enterCc(invalidComposeCcMail);
		composePage.clickComposeSendbtn();
		String toast2 = composePage.getToastMessageAndWaitToDisappear();
		Assert.assertTrue(toast2.contains("not recognized"));
		test.pass("Invalid CC validation verified");

		// Valid CC
		composePage.clearCcField();
		composePage.enterCc(composeCcMail);

		// Invalid BCC validation
		composePage.clickBccButton();
		composePage.enterBcc(invalidComposeBccMail);
		composePage.clickComposeSendbtn();
		String toast3 = composePage.getToastMessageAndWaitToDisappear();
		Assert.assertTrue(toast3.contains("not recognized"));
		test.pass("Invalid BCC validation verified");

		// Valid BCC + fill remaining fields
		composePage.clearBccField();
		composePage.enterBcc(composeBccMail);
		composePage.enterSubjectTxt(composeSubject);
		composePage.enterBodyText(composeBodyText);
		composePage.uploadAttachment(attachment);
		composePage.insertInlineImage(inlineImage);
		composePage.clickDeliveryReport();
		composePage.clickReadReceipt();
		composePage.clickSaveDraft();

		WebElement draftMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("saveDrftTime_0")));
		Assert.assertTrue(draftMsg.getText().contains("Draft"));
		test.pass("Draft saved");

		// Send
		composePage.clickComposeSendbtn();
		composePage.clickYesPleasesendbtn();

		WebElement failMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//b[normalize-space()='Email will not be sent to the following']")));
		Assert.assertTrue(failMsg.getText().contains("Email will not be sent"));
		test.pass("Validation popup verified");

		composePage.clickGoBackbtn();
		composePage.clickCheckAllMailIdsbtn();
		composePage.clickYesPleasesendbtn();

		String successMsg = composePage.getSuccessToastMessage();
		Assert.assertTrue(successMsg.contains("Message sent successfully"));
		test.pass("Mail sent successfully");

		log.info("========== TEST COMPLETED : Send Mail Flow ==========");
	}

	@Test(priority = 3, description = "Verify email present in Sent folder with correct content")
	public void verifyComposeEmailInSentFolderWithCorrectContent()
	{
		test = extent.createTest("Compose Mail | Sent Folder Verification",
				"Validate sent mail subject, body and inline image");

		log.info("========== TEST STARTED : Sent Folder Verification ==========");
		loginToMail();

		String composeToMail = TestDataReader.getData("composeToMail");
		String composeCcMail = TestDataReader.getData("composeCcMail");
		String composeBccMail = TestDataReader.getData("composeBccMail");
		String composeSubject = TestDataReader.getData("composeSubject");
		String composeBodyText = TestDataReader.getData("composeBodyText");
		String attachment = TestDataReader.getData("composeAttachment");
		String inlineImage = TestDataReader.getData("composeInlineImage");

		ComposeMailPage composePage = new ComposeMailPage(driver, wait);

		composePage.clickComposeMailbtn();
		composePage.enterToEmail(composeToMail);
		composePage.clickCcButton();
		composePage.enterCc(composeCcMail);
		composePage.clickBccButton();
		composePage.enterBcc(composeBccMail);
		composePage.enterSubjectTxt(composeSubject);
		composePage.enterBodyText(composeBodyText);
		composePage.uploadAttachment(attachment);
		composePage.insertInlineImage(inlineImage);
		composePage.clickDeliveryReport();
		composePage.clickReadReceipt();
		composePage.clickSaveDraft();
		composePage.clickComposeSendbtn();
		composePage.clickCheckAllMailIdsbtn();
		composePage.clickYesPleasesendbtn();

		String success = composePage.getSuccessToastMessage();
		Assert.assertTrue(success.contains("Message sent successfully"));
		test.pass("Mail sent");

		composePage.clickSentText();
		composePage.switchToSentMailListFrame();
		composePage.waitForSentMailToLoad();
		composePage.clickSentRowId1Text();
		composePage.switchToSentMailViewFrame();
		composePage.clickGuidedTourIconbtn();

		Assert.assertTrue(composePage.getSentMailSubject().contains(composeSubject));
		test.pass("Subject verified");

		Assert.assertTrue(composePage.getSentMailBody().contains(composeBodyText));
		test.pass("Body verified");

		Assert.assertTrue(composePage.isInlineImagePresentInSent());
		test.pass("Sent mail verified successfully");

		log.info("========== TEST COMPLETED : Sent Folder Verification ==========");
	}

	@Test(priority = 4, description = "Verify draft mail details")
	public void verifyComposedEmailSavedInDraftFolder()
	{
		test = extent.createTest("Compose Mail | Draft Verification", "Validate draft mail content");

		log.info("========== TEST STARTED : Draft Verification ==========");
		loginToMail();

		String composeToMail = TestDataReader.getData("composeToMail");
		String composeCcMail = TestDataReader.getData("composeCcMail");
		String composeBccMail = TestDataReader.getData("composeBccMail");
		String composeSubject = TestDataReader.getData("composeSubject");
		String composeBodyText = TestDataReader.getData("composeBodyText");
		String attachment = TestDataReader.getData("composeAttachment");
		String inlineImage = TestDataReader.getData("composeInlineImage");

		ComposeMailPage composePage = new ComposeMailPage(driver, wait);

		composePage.clickComposeMailbtn();
		composePage.enterToEmail(composeToMail);
		composePage.clickCcButton();
		composePage.enterCc(composeCcMail);
		composePage.clickBccButton();
		composePage.enterBcc(composeBccMail);
		composePage.enterSubjectTxt(composeSubject);
		composePage.enterBodyText(composeBodyText);
		composePage.uploadAttachment(attachment);
		composePage.insertInlineImage(inlineImage);
		composePage.clickDeliveryReport();
		composePage.clickReadReceipt();
		composePage.clickSaveDraft();

		WebElement draftMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("saveDrftTime_0")));
		Assert.assertTrue(draftMsg.getText().contains("Draft"));
		test.pass("Draft saved");

		composePage.clickComposeMailClosebtn();
		composePage.clickDraftText();
		composePage.switchToSentMailListFrame();
		composePage.clickDraftRowId1Text();
		composePage.switchToMailFrame();

		Assert.assertEquals(composePage.getDraftToMail(), composeToMail);
		Assert.assertEquals(composePage.getDraftCcMail(), composeCcMail);
		Assert.assertEquals(composePage.getDraftBccMail(), composeBccMail);
		Assert.assertEquals(composePage.getDraftMailSubject(), composeSubject);
		Assert.assertEquals(composePage.getDraftMailBody(), composeBodyText);
		Assert.assertTrue(composePage.isDraftInlineImagePresent());

		test.pass("Draft verified successfully");
		log.info("========== TEST COMPLETED : Draft Verification ==========");
	}
}
