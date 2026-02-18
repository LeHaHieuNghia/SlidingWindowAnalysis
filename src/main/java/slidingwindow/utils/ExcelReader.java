package slidingwindow.utils;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.FileOutputStream;

/**
 * Class để đọc dữ liệu từ file Excel (.xlsx, .xls)
 */
public class ExcelReader {

    /**
     * Đọc dữ liệu từ file Excel
     * @param filePath Đường dẫn tới file Excel
     * @param sheetIndex Index của sheet (0 = sheet đầu tiên)
     * @param columnIndex Index của cột chứa dữ liệu (0 = cột A)
     * @param hasHeader Có bỏ qua dòng đầu tiên không (header)
     * @return Mảng double chứa dữ liệu
     */
    public static double[] readFromExcel(String filePath, int sheetIndex, int columnIndex, boolean hasHeader) throws IOException {
        List<Double> dataList = new ArrayList<>();
        FileInputStream fis = null;
        Workbook workbook = null;

        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);

            // Xác định loại file Excel
            if (filePath.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (filePath.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            } else {
                throw new IOException("File không phải định dạng Excel (.xlsx hoặc .xls)");
            }

            // Lấy sheet
            Sheet sheet = workbook.getSheetAt(sheetIndex);

            // Đọc dữ liệu
            int startRow = hasHeader ? 1 : 0;
            for (Row row : sheet) {
                if (row.getRowNum() < startRow) {
                    continue; // Bỏ qua header
                }

                Cell cell = row.getCell(columnIndex);
                if (cell != null) {
                    double value = getCellValueAsDouble(cell);
                    if (!Double.isNaN(value)) {
                        dataList.add(value);
                    }
                }
            }

        } finally {
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
        }

        // Chuyển List sang Array
        return dataList.stream().mapToDouble(Double::doubleValue).toArray();
    }

    /**
     * Đọc dữ liệu từ sheet đầu tiên, cột đầu tiên
     */
    public static double[] readFromExcel(String filePath) throws IOException {
        return readFromExcel(filePath, 0, 0, true);
    }

    /**
     * Đọc dữ liệu từ nhiều cột
     */
    public static double[][] readMultipleColumns(String filePath, int sheetIndex,
                                                 int[] columnIndices, boolean hasHeader)
            throws IOException {

        List<List<Double>> allColumns = new ArrayList<>();
        for (int i = 0; i < columnIndices.length; i++) {
            allColumns.add(new ArrayList<>());
        }

        FileInputStream fis = null;
        Workbook workbook = null;

        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);

            if (filePath.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (filePath.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            } else {
                throw new IOException("File không phải định dạng Excel");
            }

            Sheet sheet = workbook.getSheetAt(sheetIndex);
            int startRow = hasHeader ? 1 : 0;

            for (Row row : sheet) {
                if (row.getRowNum() < startRow) {
                    continue;
                }

                for (int i = 0; i < columnIndices.length; i++) {
                    Cell cell = row.getCell(columnIndices[i]);
                    if (cell != null) {
                        double value = getCellValueAsDouble(cell);
                        if (!Double.isNaN(value)) {
                            allColumns.get(i).add(value);
                        }
                    }
                }
            }

        } finally {
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
        }

        // Chuyển sang mảng 2 chiều
        double[][] result = new double[columnIndices.length][];
        for (int i = 0; i < columnIndices.length; i++) {
            result[i] = allColumns.get(i).stream()
                    .mapToDouble(Double::doubleValue)
                    .toArray();
        }

        return result;
    }

    /**
     * Lấy giá trị cell dưới dạng double
     */
    private static double getCellValueAsDouble(Cell cell) {
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();

            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return Double.NaN;
                }

            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (IllegalStateException e) {
                    return Double.NaN;
                }

            case BLANK:
                return Double.NaN;

            default:
                return Double.NaN;
        }
    }

    /**
     * Hiển thị thông tin file Excel
     */
    public static void printExcelInfo(String filePath) throws IOException {
        FileInputStream fis = null;
        Workbook workbook = null;

        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);

            if (filePath.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (filePath.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            } else {
                throw new IOException("File không phải định dạng Excel");
            }

            System.out.println("\n THÔNG TIN FILE EXCEL:");
            System.out.println("   File: " + file.getName());
            System.out.println("   Số sheet: " + workbook.getNumberOfSheets());

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                System.out.printf("   Sheet %d: '%s' - %d dòng%n", i, sheet.getSheetName(), sheet.getLastRowNum() + 1);

                // Hiển thị header nếu có
                Row headerRow = sheet.getRow(0);
                if (headerRow != null) {
                    System.out.print("Cột: ");
                    for (Cell cell : headerRow) {
                        System.out.print(cell.getStringCellValue() + " | ");
                    }
                    System.out.println();
                }
            }
            System.out.println();

        } finally {
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
        }
    }

    /**
     * Tạo file Excel mẫu để test
     */
    public static void createSampleExcel(String outputPath) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("SensorData");

        // Tạo header
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Timestamp");
        headerRow.createCell(1).setCellValue("Temperature");
        headerRow.createCell(2).setCellValue("Humidity");
        headerRow.createCell(3).setCellValue("Pressure");

        // Tạo dữ liệu mẫu
        for (int i = 1; i <= 100; i++) {
            Row row = sheet.createRow(i);
            row.createCell(0).setCellValue("2024-01-" + String.format("%02d", (i % 30) + 1));
            row.createCell(1).setCellValue(20 + Math.random() * 15); // 20-35°C
            row.createCell(2).setCellValue(40 + Math.random() * 40); // 40-80%
            row.createCell(3).setCellValue(980 + Math.random() * 40); // 980-1020 hPa
        }

        // Lưu file
        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            workbook.write(fos);
        }
        workbook.close();

        System.out.println("Đã tạo file Excel mẫu: " + outputPath);
    }
}