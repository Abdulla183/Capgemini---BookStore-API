package com.parameters;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
public class ExcelReader {
    private static final String FILE_PATH =
            System.getProperty("user.dir")
            + File.separator
            + "src"
            + File.separator
            + "test"
            + File.separator
            + "resourse"
            + File.separator
            + "Exceldata"
            + File.separator
            + "Data.xlsx";
    public Map<String, String> getTestData(String sheetName, String testCaseName) {
        Map<String, String> dataMap = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(new File(FILE_PATH));
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFSheet sheet = workbook.getSheet(sheetName);
            XSSFRow headerRow = sheet.getRow(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                XSSFRow row = sheet.getRow(i);
                if (row == null) continue;
                String testCaseCell = row.getCell(0).getStringCellValue();
                if (testCaseCell.equalsIgnoreCase(testCaseName)) {
                    for (int j = 0; j < row.getLastCellNum(); j++) {
                        String key = headerRow.getCell(j).getStringCellValue();
                        String value = row.getCell(j) == null
                                ? ""
                                : row.getCell(j).toString();
                        dataMap.put(key, value);
                    }
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataMap;
    }
}