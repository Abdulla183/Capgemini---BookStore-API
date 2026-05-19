package com.parameters;
import java.util.Map;
import org.testng.annotations.DataProvider;
public class DataProviderClass {
    @DataProvider(name = "bookStoreData")
    public Object[][] getData() {
        ExcelReader excel = new ExcelReader();
        Map<String, String> data = excel.getTestData("Sheet1", "CreateUser");
        return new Object[][] {
                { data }
        };
    }
}