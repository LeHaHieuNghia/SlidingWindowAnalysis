package slidingwindow.model;


public class WindowResult {
    private int windowId;
    private int startIndex;
    private int endIndex;
    private double averageUtility;
    private double[] windowData;

    public WindowResult(int windowId, int startIndex, int endIndex,
                        double averageUtility, double[] windowData) {
        this.windowId = windowId;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.averageUtility = averageUtility;
        this.windowData = windowData;
    }

    public int getWindowId() { return windowId; }
    public int getStartIndex() { return startIndex; }
    public int getEndIndex() { return endIndex; }
    public double getAverageUtility() { return averageUtility; }
    public double[] getWindowData() { return windowData; }

    @Override
    public String toString() {
        return String.format("Window %d [%d-%d]: Avg Utility = %.2f",
                windowId, startIndex, endIndex, averageUtility);
    }
}
