package com.xgen.listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.xgen.base.BaseClass;

public class TestListener implements ITestListener
{
	@Override
	public void onTestStart(ITestResult result)
	{
		ExtentTest test = BaseClass.extent.createTest(result.getMethod().getMethodName());
		BaseClass.test = test;
	}

	@Override
	public void onTestSuccess(ITestResult result) {}

	@Override
	public void onTestFailure(ITestResult result) {}

	@Override
	public void onTestSkipped(ITestResult result) {}

	@Override
	public void onStart(ITestContext context) {}

	@Override
	public void onFinish(ITestContext context) {}
}
