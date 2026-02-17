package framework.listeners;

import framework.core.Config;
import framework.reports.ExtentManager;
import framework.utils.ScreenshotUtil;

import com.aventstack.extentreports.ExtentTest;

import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentTestListener implements ITestListener {

    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.getExtent()
                .createTest(result.getMethod().getMethodName());
        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = extentTest.get();
        test.pass("Test Passed");

        // Optional screenshot on pass
        try {
            if (Config.getBoolean("screenshotOnPass")) {
                String screenshotPath = ScreenshotUtil.captureScreenshot(result.getMethod().getMethodName());
                if (screenshotPath != null) {
                    test.addScreenCaptureFromPath(screenshotPath);
                }
            }
        } catch (Exception e) {
            // If screenshotOnPass property not found or error, continue without screenshot
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = extentTest.get();
        test.fail(result.getThrowable());

        String screenshotPath = ScreenshotUtil.captureScreenshot(result.getMethod().getMethodName());

        if (screenshotPath != null) {
            test.addScreenCaptureFromPath(screenshotPath);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = extentTest.get();

        if (test == null) {
            test = ExtentManager.getExtent()
                    .createTest(result.getMethod().getMethodName());
            extentTest.set(test);
        }

        test.skip("Test skipped");

        String path = ScreenshotUtil.captureScreenshot(result.getMethod().getMethodName());
        if (path != null) {
            test.addScreenCaptureFromPath(path);
        }
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        ExtentManager.getExtent().flush();
    }
}
