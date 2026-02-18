package slidingwindow;

        import slidingwindow.algorithm.AdvancedSlidingWindow;
        import slidingwindow.algorithm.SlidingWindow;
        import slidingwindow.model.WindowResult;
        import slidingwindow.utils.*;
        import java.io.File;
        import java.util.DoubleSummaryStatistics;
        import java.util.List;
        import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        PerformanceTimer mainTimer = new PerformanceTimer();
        mainTimer.start("Toàn bộ chương trình");

        printHeader();

        Scanner scanner = new Scanner(System.in);

        // CHỌN NGUỒN DỮ LIỆU
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║           CHỌN NGUỒN DỮ LIỆU                              ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println("1. Tạo dữ liệu mẫu tự động");
        System.out.println("2. Đọc từ file Excel (.xlsx, .xls)");
        System.out.println("3. Tạo file Excel mẫu để test");
        System.out.print("\nLựa chọn của bạn (1-3): ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // consume newline

        double[] data = null;

        try {
            mainTimer.start("Load dữ liệu");

            switch (choice) {
                case 1:
                    // Dữ liệu tự động
                    System.out.print("Nhập số lượng điểm dữ liệu (100-10000): ");
                    int size = scanner.nextInt();
                    data = DataGenerator.generateSensorData(size);
                    System.out.println("Đã tạo " + data.length + " điểm dữ liệu");
                    break;

                case 2:
                    // Đọc từ Excel
                    System.out.print("Nhập đường dẫn file Excel: ");
                    String filePath = scanner.nextLine().trim();

                    // Kiểm tra file tồn tại
                    File file = new File(filePath);
                    if (!file.exists()) {
                        System.err.println("File không tồn tại: " + filePath);
                        return;
                    }

                    // Hiển thị thông tin file
                    ExcelReader.printExcelInfo(filePath);

                    System.out.print("Nhập index sheet (0 = sheet đầu tiên): ");
                    int sheetIndex = scanner.nextInt();

                    System.out.print("Nhập index cột chứa dữ liệu (0 = cột A): ");
                    int columnIndex = scanner.nextInt();

                    System.out.print("File có header không? (true/false): ");
                    boolean hasHeader = scanner.nextBoolean();

                    data = ExcelReader.readFromExcel(filePath, sheetIndex, columnIndex, hasHeader);
                    System.out.println("Đã đọc " + data.length + " điểm dữ liệu từ Excel");

                    // Hiển thị 10 giá trị đầu tiên
                    System.out.println("\n10 giá trị đầu tiên:");
                    for (int i = 0; i < Math.min(10, data.length); i++) {
                        System.out.printf("   [%d]: %.2f%n", i, data[i]);
                    }
                    break;

                case 3:
                    // Tạo file mẫu
                    System.out.print("Nhập tên file để tạo (vd: sample_data.xlsx): ");
                    String outputFile = scanner.nextLine().trim();
                    ExcelReader.createSampleExcel(outputFile);
                    System.out.println("\nBạn có thể chạy lại chương trình và chọn option 2 để đọc file này.");
                    return;

                default:
                    System.err.println("Lựa chọn không hợp lệ!");
                    return;
            }

            mainTimer.stop("Load dữ liệu");

        } catch (Exception e) {
            System.err.println("Lỗi khi load dữ liệu: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        if (data == null || data.length == 0) {
            System.err.println("Không có dữ liệu để xử lý!");
            return;
        }

        // CẤU HÌNH THAM SỐ
        System.out.println("CẤU HÌNH THAM SỐ");

        System.out.print("Nhập kích thước cửa sổ (window size): ");
        int windowSize = scanner.nextInt();

        System.out.print("Nhập bước trượt (slide step): ");
        int slideStep = scanner.nextInt();

        System.out.println("\nTHÔNG TIN DỮ LIỆU:");
        System.out.println("   - Tổng số điểm dữ liệu: " + data.length);
        System.out.println("   - Kích thước cửa sổ: " + windowSize);
        System.out.println("   - Bước trượt: " + slideStep);
        System.out.println("   - Số cửa sổ dự kiến: " + ((data.length - windowSize) / slideStep + 1));
        mainTimer.printDuration("Load dữ liệu");
        System.out.println();

        // PHÂN TÍCH
        mainTimer.start("Phân tích cơ bản");
        runBasicAnalysis(data, windowSize, slideStep);
        mainTimer.stop("Phân tích cơ bản");

        mainTimer.start("Phân tích nâng cao");
        runAdvancedAnalysis(data, windowSize, slideStep);
        mainTimer.stop("Phân tích nâng cao");

        // BÁO CÁO TỔNG
        mainTimer.stop("Toàn bộ chương trình");
        System.out.println("\n" + "=".repeat(60));
        mainTimer.printAllDurations();

        scanner.close();
    }

    private static void printHeader() {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║  PHÂN TÍCH DỮ LIỆU VỚI SLIDING WINDOW - EXCEL SUPPORT     ║");
        System.out.println("║              Apache NetBeans Version                      ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void runBasicAnalysis(double[] data, int windowSize, int slideStep) {
        System.out.println("   PHÂN TÍCH CƠ BẢN");

        SlidingWindow sw = new SlidingWindow(data, windowSize, slideStep);
        sw.computeWindows();

        List<WindowResult> results = sw.getResults();

        System.out.println("\n5 cửa sổ đầu tiên:");
        for (int i = 0; i < Math.min(5, results.size()); i++) {
            System.out.println("   " + results.get(i));
        }

        System.out.println("\nTổng số cửa sổ đã tạo: " + results.size());

        System.out.println("\nTHỜI GIAN THỰC THI CHI TIẾT:");
        sw.getTimer().printDuration("Tổng thời gian tính toán");
        sw.getTimer().printDuration("Vòng lặp trượt cửa sổ");

        System.out.println();
    }

    private static void runAdvancedAnalysis(double[] data, int windowSize, int slideStep) {
        System.out.println("   PHÂN TÍCH NÂNG CAO");

        AdvancedSlidingWindow adv = new AdvancedSlidingWindow(data, windowSize, slideStep);
        adv.computeWithCustomUtility(UtilityFunctions.AVERAGE);

        System.out.println("\nTHỐNG KÊ:");
        System.out.printf("   - Utility trung bình: %.2f%n", adv.getOverallAverageUtility());

        WindowResult maxWindow = adv.findMaxUtilityWindow();
        WindowResult minWindow = adv.findMinUtilityWindow();

        System.out.println("\n   Cửa sổ CAO NHẤT: " + maxWindow);
        System.out.println("   Cửa sổ THẤP NHẤT: " + minWindow);

        try {
            String outputFile = "sliding_window_results.csv";
            adv.exportToCSV(outputFile);
        } catch (Exception e) {
            System.err.println("Lỗi khi xuất file: " + e.getMessage());
        }

        System.out.println("\nTHỜI GIAN THỰC THI CHI TIẾT:");
        adv.getTimer().printDuration("Tổng thời gian tính toán nâng cao");
        adv.getTimer().printDuration("Vòng lặp và tính utility");
        adv.getTimer().printDuration("Tìm cửa sổ max utility");
        adv.getTimer().printDuration("Tìm cửa sổ min utility");
        adv.getTimer().printDuration("Xuất file CSV");

        analyzeResults(adv.getResults());
    }

    private static void analyzeResults(List<WindowResult> results) {
        System.out.println(" \n  PHÂN TÍCH CHI TIẾT");

        DoubleSummaryStatistics stats = results.stream()
                .mapToDouble(WindowResult::getAverageUtility)
                .summaryStatistics();

        System.out.printf("\nSố liệu thống kê:%n");
        System.out.printf("   - Số cửa sổ: %d%n", stats.getCount());
        System.out.printf("   - Trung bình: %.2f%n", stats.getAverage());
        System.out.printf("   - Cao nhất: %.2f%n", stats.getMax());
        System.out.printf("   - Thấp nhất: %.2f%n", stats.getMin());

        double threshold = stats.getAverage();
        long highCount = results.stream()
                .filter(w -> w.getAverageUtility() > threshold)
                .count();

        System.out.printf("\n   Cửa sổ có utility > trung bình: %d (%.1f%%)%n",
                highCount, (highCount * 100.0 / stats.getCount()));


        System.out.println("\n PHÂN TÍCH HOÀN TẤT!");
    }
}
