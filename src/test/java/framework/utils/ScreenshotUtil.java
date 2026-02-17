package framework.utils;

import framework.core.DriverFactory;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Paths;

public class ScreenshotUtil {

    public static String captureScreenshot(String testName) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (driver == null) return null;

            String dir = Paths.get("target", "screenshots").toString();
            new File(dir).mkdirs();

            String filePath = Paths.get(dir, testName + "_" + System.currentTimeMillis() + ".png").toString();
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, new File(filePath));

            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
