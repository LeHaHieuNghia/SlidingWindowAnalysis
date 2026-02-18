package slidingwindow.utils;


import slidingwindow.model.UtilityFunction;
import java.util.Arrays;

public class UtilityFunctions {

    public static final UtilityFunction AVERAGE = data -> {
        double sum = 0;
        for (double value : data) {
            sum += value;
        }
        return sum / data.length;
    };

    public static final UtilityFunction WEIGHTED_AVERAGE = data -> {
        double sum = 0;
        double weightSum = 0;
        for (int i = 0; i < data.length; i++) {
            double weight = (i + 1);
            sum += data[i] * weight;
            weightSum += weight;
        }
        return sum / weightSum;
    };

    public static final UtilityFunction MAX = data -> {
        double max = data[0];
        for (double value : data) {
            if (value > max) max = value;
        }
        return max;
    };

    public static final UtilityFunction MIN = data -> {
        double min = data[0];
        for (double value : data) {
            if (value < min) min = value;
        }
        return min;
    };

    public static final UtilityFunction STANDARD_DEVIATION = data -> {
        double mean = AVERAGE.calculate(data);
        double sumSquaredDiff = 0;
        for (double value : data) {
            sumSquaredDiff += Math.pow(value - mean, 2);
        }
        return Math.sqrt(sumSquaredDiff / data.length);
    };

    public static final UtilityFunction MEDIAN = data -> {
        double[] sorted = data.clone();
        Arrays.sort(sorted);
        int middle = sorted.length / 2;
        if (sorted.length % 2 == 0) {
            return (sorted[middle - 1] + sorted[middle]) / 2.0;
        } else {
            return sorted[middle];
        }
    };

    public static final UtilityFunction RANGE = data -> {
        return MAX.calculate(data) - MIN.calculate(data);
    };
}