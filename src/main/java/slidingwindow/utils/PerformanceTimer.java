package slidingwindow.utils;


import java.util.HashMap;
import java.util.Map;

public class PerformanceTimer {
    private Map<String, Long> startTimes;
    private Map<String, Long> durations;

    public PerformanceTimer() {
        this.startTimes = new HashMap<>();
        this.durations = new HashMap<>();
    }

    public void start(String taskName) {
        startTimes.put(taskName, System.nanoTime());
    }

    public void stop(String taskName) {
        if (!startTimes.containsKey(taskName)) {
            System.err.println("️ Cảnh báo: Task '" + taskName + "' chưa được start!");
            return;
        }

        long endTime = System.nanoTime();
        long duration = endTime - startTimes.get(taskName);
        durations.put(taskName, duration);
    }

    public double getDurationMs(String taskName) {
        if (!durations.containsKey(taskName)) {
            return -1;
        }
        return durations.get(taskName) / 1_000_000.0;
    }

    public double getDurationSeconds(String taskName) {
        return getDurationMs(taskName) / 1000.0;
    }

    public void printAllDurations() {
        System.out.println("BÁO CÁO THỜI GIAN THỰC THI ");

        if (durations.isEmpty()) {
            System.out.println("   (Chưa có dữ liệu thời gian)");
            return;
        }

        double totalMs = durations.values().stream()
                .mapToDouble(d -> d / 1_000_000.0)
                .sum();

        System.out.println();
        for (Map.Entry<String, Long> entry : durations.entrySet()) {
            String taskName = entry.getKey();
            double ms = entry.getValue() / 1_000_000.0;
            double percent = (ms / totalMs) * 100;

            System.out.printf("   %-40s : %10.2f ms  (%5.1f%%)%n",
                    taskName, ms, percent);
        }

        System.out.println("   " + "─".repeat(68));
        System.out.printf("   %-40s : %10.2f ms  (100.0%%)%n",
                "TỔNG THỜI GIAN", totalMs);
        System.out.printf("   %-40s : %10.3f giây%n",
                "", totalMs / 1000.0);
        System.out.println();
    }

    public void printDuration(String taskName) {
        double ms = getDurationMs(taskName);
        if (ms < 0) {
            System.out.println("     Task '" + taskName + "' không tồn tại!");
            return;
        }

        if (ms < 1) {
            System.out.printf("     %s: %.3f ms%n", taskName, ms);
        } else if (ms < 1000) {
            System.out.printf("     %s: %.2f ms%n", taskName, ms);
        } else {
            System.out.printf("     %s: %.2f giây%n", taskName, ms / 1000.0);
        }
    }

    public void reset() {
        startTimes.clear();
        durations.clear();
    }

    public static String formatDuration(double milliseconds) {
        if (milliseconds < 1) {
            return String.format("%.3f ms", milliseconds);
        } else if (milliseconds < 1000) {
            return String.format("%.2f ms", milliseconds);
        } else if (milliseconds < 60000) {
            return String.format("%.2f giây", milliseconds / 1000.0);
        } else {
            double seconds = milliseconds / 1000.0;
            int minutes = (int) (seconds / 60);
            double remainingSeconds = seconds % 60;
            return String.format("%d phút %.2f giây", minutes, remainingSeconds);
        }
    }
}