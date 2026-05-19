package com.utils;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
public class ExtentManager 
{
    private static ExtentReports extent;
    public static ExtentReports getInstance() 
    {
        if (extent == null) 
        {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String reportDir = System.getProperty("user.dir")+ "/target/APIReports";
            File directory = new File(reportDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            String reportPath = reportDir + "/API_Test_Report_" + timestamp + ".html";
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("REST API Automation Report");
            spark.config().setDocumentTitle("Rest Assured Execution Results");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }
}
