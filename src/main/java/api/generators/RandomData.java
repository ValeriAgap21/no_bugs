package api.generators;

import java.util.concurrent.ThreadLocalRandom;

public class RandomData {
    private RandomData() {}

    public static double getValidTransferAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }

    public static double getValidDepositAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }

    public static double getValidTransferAmount(double maxAmount) {
        int maxTransfer = (int) Math.round(maxAmount * 100);

        return ThreadLocalRandom.current()
                .nextInt(1, maxTransfer + 1) / 100.0;
    }
}
