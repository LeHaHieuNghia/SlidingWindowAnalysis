package slidingwindow.utils;


import java.util.Random;

public class DataGenerator {

    public static double[] generateSensorData(int size) {
        double[] data = new double[size];
        Random random = new Random(42);

        for (int i = 0; i < size; i++) {
            data[i] = 50 + 10 * Math.sin(i * 0.1) + random.nextGaussian() * 5;
        }

        return data;
    }

    public static double[] generateRandomData(int size, double min, double max) {
        double[] data = new double[size];
        Random random = new Random();

        for (int i = 0; i < size; i++) {
            data[i] = min + random.nextDouble() * (max - min);
        }

        return data;
    }
}