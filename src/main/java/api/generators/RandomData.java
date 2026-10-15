package api.generators;

import com.github.curiousoddman.rgxgen.RgxGen;

import java.util.concurrent.ThreadLocalRandom;

public class RandomData {
    private RandomData() {}

    public static double getValidTransferAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }

    public static double getValidDepositAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }

    public static double getDepositAmountAboveLimit() {
        return ThreadLocalRandom.current().nextInt(500001, 700001) / 100.0;
    }

    public static String getInvalidName() {
        return new RgxGen("[A-Za-z]{2,5}[0-9]{2,4}").generate();
    }

    public static double getValidTransferAmount(double maxAmount) {
        int maxTransfer = (int) Math.round(maxAmount * 100);

        return ThreadLocalRandom.current()
                .nextInt(2, maxTransfer + 1) / 100.0;
    }
}
