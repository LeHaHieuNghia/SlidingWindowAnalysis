package slidingwindow.algorithm;
import slidingwindow.model.WindowResult;
import slidingwindow.utils.PerformanceTimer;
import java.util.ArrayList;
import java.util.List;

public class SlidingWindow {
    private int windowSize;
    private int slideStep;
    private double[] data;
    private List<WindowResult> results;
    private PerformanceTimer timer;

    public SlidingWindow(double[] data, int windowSize, int slideStep) {
        this.data = data;
        this.windowSize = windowSize;
        this.slideStep = slideStep;
        this.results = new ArrayList<>();
        this.timer = new PerformanceTimer();
    }

    public void computeWindows() {
        timer.start("Tổng thời gian tính toán");

        int windowId = 0;

        timer.start("Vòng lặp trượt cửa sổ");
        for (int i = 0; i <= data.length - windowSize; i += slideStep) {
            int startIndex = i;
            int endIndex = i + windowSize - 1;

            double[] windowData = extractWindow(startIndex, endIndex);
            double avgUtility = calculateAverageUtility(windowData);

            WindowResult result = new WindowResult(
                    windowId++, startIndex, endIndex, avgUtility, windowData
            );
            results.add(result);
        }
        timer.stop("Vòng lặp trượt cửa sổ");

        timer.stop("Tổng thời gian tính toán");
    }

    private double[] extractWindow(int start, int end) {
        int windowLength = end - start + 1;
        double[] window = new double[windowLength];

        for (int i = 0; i < windowLength; i++) {
            window[i] = data[start + i];
        }

        return window;
    }

    private double calculateAverageUtility(double[] windowData) {
        double sum = 0.0;
        for (double value : windowData) {
            sum += value;
        }
        return sum / windowData.length;
    }

    public List<WindowResult> getResults() {
        return results;
    }

    public PerformanceTimer getTimer() {
        return timer;
    }

    public void printResults() {
        System.out.println("=== KẾT QUẢ PHÂN TÍCH CỬA SỔ GIẢM DẦN ===");
        System.out.println("Tổng số cửa sổ: " + results.size());
        System.out.println("Kích thước cửa sổ: " + windowSize);
        System.out.println("Bước trượt: " + slideStep);

        System.out.println("\n  Thời gian thực thi: " +
                PerformanceTimer.formatDuration(timer.getDurationMs("Tổng thời gian tính toán")));

        System.out.println("\n--- CHI TIẾT TỪNG CỬA SỔ ---");
        for (WindowResult result : results) {
            System.out.println(result);
        }
    }
}