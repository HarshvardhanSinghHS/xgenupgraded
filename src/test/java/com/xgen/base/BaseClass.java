	package com.xgen.base;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.xgen.pages.LoginPage;
import com.xgen.utils.ConfigReader;
import com.xgen.utils.TestDataReader;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseClass
{
	public WebDriver driver;
	public static ExtentReports extent;
	public static ExtentTest test;
	public static String browserName;
	protected WebDriverWait wait;

	// Browser Setup
	@Parameters("browser")
	@BeforeMethod
	public void setup(@Optional("chrome") String browser)
	{
		if (browser.equalsIgnoreCase("chrome"))
		{
			WebDriverManager.chromedriver().setup();
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--headless=new");
			options.addArguments("--window-size=1920,1080");
			options.addArguments("--disable-gpu");
			options.addArguments("--no-sandbox");
			options.addArguments("--disable-dev-shm-usage");
			driver = new ChromeDriver(options);
		}
		else if (browser.equalsIgnoreCase("firefox"))
		{
			WebDriverManager.firefoxdriver().setup();
			driver = new FirefoxDriver();
		}
		else if (browser.equalsIgnoreCase("edge"))
		{
			WebDriverManager.edgedriver().setup();
			driver = new EdgeDriver();
		}

		driver.manage().window().maximize();
		driver.get(ConfigReader.get("url"));
		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	}

	// ExtentReports setup
	@BeforeSuite
	public void setupExtent()
	{
		ConfigReader.loadConfig();
		String reportPath = System.getProperty("user.dir") + "/" + ConfigReader.get("reportPath");
		ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
		spark.config().setDocumentTitle("Automation Report");
		spark.config().setReportName(ConfigReader.get("reportName"));
		spark.config().setOfflineMode(true);

		extent = new ExtentReports();
		extent.attachReporter(spark);
		extent.setSystemInfo("Project Name", "XGEN UPGRADED");
		extent.setSystemInfo("Executed By", ConfigReader.get("testerName"));
		extent.setSystemInfo("Operating System", System.getProperty("os.name"));
		extent.setSystemInfo("Browser", ConfigReader.get("browserName"));
		extent.setSystemInfo("Java Version", System.getProperty("java.version"));
	}

	// Screenshot on failure + report logging
	@AfterMethod
	public void tearDown(ITestResult result) throws IOException
	{
		if (test == null) return;

		if (result.getStatus() == ITestResult.FAILURE)
		{
			File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
				String screenshotAbsPath = System.getProperty("user.dir") + "/screenshots/" + result.getName() + ".png";
			String screenshotReportPath = "../screenshots/" + result.getName() + ".png";
			FileUtils.copyFile(src, new File(screenshotAbsPath));
			test.fail(result.getThrowable());
			test.addScreenCaptureFromPath(screenshotReportPath);
		}
		else if (result.getStatus() == ITestResult.SUCCESS)
		{
			test.pass("Test Passed");
		}
		else if (result.getStatus() == ITestResult.SKIP)
		{
			test.skip("Test Skipped");
		}

		if (driver != null)
		{
			driver.quit();
		}
	}

	@AfterSuite
	public void closeReport()
	{
		extent.flush();
	}

	protected void loginToMail()
	{
		String email = TestDataReader.getData("validEmail");
		String password = TestDataReader.getData("validPassword");

		driver.switchTo().defaultContent();
		driver.switchTo().frame("topFrame");

		LoginPage loginPage = new LoginPage(driver, wait);
		loginPage.login(email, password);

		loginPage.switchToMailFrame();
		loginPage.closeGuidedTourIfVisible();
	}
}
