package com.setup;
import java.lang.reflect.Method;
import org.json.simple.JSONObject;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.parameters.PropertyReader;
import com.utils.ExtentManager;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
public class Hooks {
    protected RequestSpecification req;
    protected Response res;
    protected JsonPath data;
    protected JSONObject obj;
    protected ExtentReports extent;
    protected ExtentTest test;
    protected PropertyReader reader;
    @BeforeSuite
    public void beforeSuite() {
        extent = ExtentManager.getInstance();
    }
    @BeforeTest
    public void beforeTest() {
        reader = new PropertyReader();
        RestAssured.baseURI = reader.getProperty("base.uri");
        RestAssured.useRelaxedHTTPSValidation();
    }
    @BeforeMethod
    public void beforeMethod(Method method) {
        test = extent.createTest(method.getName());
        obj = new JSONObject();
    }
    @AfterMethod
    public void afterMethod(ITestResult result) {
        if (res != null) {
            test.info("Status Code: " + res.getStatusCode());
            test.info("Response Time " + res.getTime());
            test.info("Response:\n" + res.asPrettyString());
        }
        if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test Passed");
        } 
        else if (result.getStatus() == ITestResult.FAILURE) {
            test.fail(result.getThrowable());
        } 
        else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test Skipped");
        }
    }
    @AfterTest
    public void afterTest() {
        req = null;
        res = null;
        data = null;
    }
    @AfterSuite
    public void afterSuite() {
        if (extent != null) {
            extent.flush();
        }
    }
}