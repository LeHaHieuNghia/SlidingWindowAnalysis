package slidingwindow.algorithm;
import slidingwindow.model.WindowResult;
import slidingwindow.model.UtilityFunction;
import slidingwindow.utils.PerformanceTimer;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;


public class AdvancedSlidingWindow {
    private int windowSize;
    private int slideStep;
    private double[] data;
    private List<WindowResult> results;
    private PerformanceTimer timer;

    public AdvancedSlidingWindow(double[] data, int windowSize, int slideStep) {
        this.data = data;
        this.windowSize = windowSize;
        this.slideStep = slideStep;
        this.results = new ArrayList<>();
        this.timer = new PerformanceTimer();
    }

    public void computeWithCustomUtility(UtilityFunction utilityFunc) {
        timer.start("Tổng thời gian tính toán nâng cao");

        int windowId = 0;

        timer.start("Vòng lặp và tính utility");
        for (int i = 0; i <= data.length - windowSize; i += slideStep) {
            double[] windowData = extractWindow(i, i + windowSize - 1);
            double utility = utilityFunc.calculate(windowData);

            WindowResult result = new WindowResult(
                    windowId++, i, i + windowSize - 1, utility, windowData
            );
            results.add(result);
        }
        timer.stop("Vòng lặp và tính utility");

        timer.stop("Tổng thời gian tính toán nâng cao");
    }

    private double[] extractWindow(int start, int end) {
        int length = end - start + 1;
        double[] window = new double[length];
        System.arraycopy(data, start, window, 0, length);
        return window;
    }

    public List<WindowResult> getResults() {
        return results;
    }

    public PerformanceTimer getTimer() {
        return timer;
    }

    public WindowResult findMaxUtilityWindow() {
        timer.start("Tìm cửa sổ max utility");

        WindowResult max = null;
        if (!results.isEmpty()) {
            max = results.stream()
                    .max((w1, w2) -> Double.compare(w1.getAverageUtility(),
                            w2.getAverageUtility()))
                    .orElse(null);
        }

        timer.stop("Tìm cửa sổ max utility");
        return max;
    }

    public WindowResult findMinUtilityWindow() {
        timer.start("Tìm cửa sổ min utility");

        WindowResult min = null;
        if (!results.isEmpty()) {
            min = results.stream()
                    .min((w1, w2) -> Double.compare(w1.getAverageUtility(),
                            w2.getAverageUtility()))
                    .orElse(null);
        }

        timer.stop("Tìm cửa sổ min utility");
        return min;
    }

    public double getOverallAverageUtility() {
        return results.stream()
                .mapToDouble(WindowResult::getAverageUtility)
                .average()
                .orElse(0.0);
    }

    public void exportToCSV(String filename) throws IOException {
        timer.start("Xuất file CSV");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("WindowID,StartIndex,EndIndex,AverageUtility");

            for (WindowResult result : results) {
                writer.printf("%d,%d,%d,%.4f%n",
                        result.getWindowId(),
                        result.getStartIndex(),
                        result.getEndIndex(),
                        result.getAverageUtility());
            }
        }

        timer.stop("Xuất file CSV");

        System.out.println("Đã xuất kết quả ra file: " + filename);
        timer.printDuration("Xuất file CSV");
    }
}

