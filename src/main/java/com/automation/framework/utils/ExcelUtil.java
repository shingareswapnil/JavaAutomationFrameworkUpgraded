package com.automation.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * Excel utility using Apache POI 5.
 * Reads data from .xlsx files for data-driven testing.
 *
 * Usage:
 *   ExcelUtil excel = new ExcelUtil("src/test/resources/testdata/LoginData.xlsx");
 *   List<Map<String, String>> rows = excel.getSheetData("LoginSheet");
 *   String value = excel.getCellValue("LoginSheet", 1, 0);
 */
public class ExcelUtil implements AutoCloseable {

    private static final Logger log = LogManager.getLogger(ExcelUtil.class);
    private final Workbook workbook;

    public ExcelUtil(String filePath) {
        try {
            workbook = new XSSFWorkbook(new FileInputStream(filePath));
            log.info("Loaded workbook: {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("Cannot open Excel file: " + filePath, e);
        }
    }

    /**
     * Reads all rows of a sheet as a list of maps (column header → cell value).
     * Row 0 is treated as the header row.
     */
    public List<Map<String, String>> getSheetData(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        Objects.requireNonNull(sheet, "Sheet not found: " + sheetName);

        List<Map<String, String>> data = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) return data;

        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(getCellStringValue(cell));
        }

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            Map<String, String> rowMap = new LinkedHashMap<>();
            for (int j = 0; j < headers.size(); j++) {
                Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                rowMap.put(headers.get(j), getCellStringValue(cell));
            }
            data.add(rowMap);
        }
        log.info("Read {} data rows from sheet '{}'", data.size(), sheetName);
        return data;
    }

    /** Returns all sheet data as a 2D Object array (TestNG @DataProvider format). */
    public Object[][] getDataProviderArray(String sheetName) {
        List<Map<String, String>> rows = getSheetData(sheetName);
        Object[][] result = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            result[i][0] = rows.get(i);
        }
        return result;
    }

    /** Read a single cell value by row/column index (0-based). */
    public String getCellValue(String sheetName, int rowIndex, int colIndex) {
        Sheet sheet = workbook.getSheet(sheetName);
        Objects.requireNonNull(sheet, "Sheet not found: " + sheetName);
        Row row = sheet.getRow(rowIndex);
        if (row == null) return "";
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        return getCellStringValue(cell);
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    @Override
    public void close() {
        try { workbook.close(); } catch (IOException ignored) {}
    }
}
