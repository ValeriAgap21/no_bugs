package generators;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.concurrent.ThreadLocalRandom;

public class RandomData {
    private RandomData() {}

    public static String getUsername() {
        return RandomStringUtils.randomAlphabetic(10);
    }

    public static String getPassword() {
        return RandomStringUtils.randomAlphabetic(3).toUpperCase() +
                RandomStringUtils.randomAlphabetic(5).toLowerCase() +
                RandomStringUtils.randomNumeric(3) +
                "%#";
    }

    public static String getName() {
        return RandomStringUtils.randomAlphabetic(10) +
                " " +
                RandomStringUtils.randomAlphabetic(10);
    }

    public static double getValidTransferAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }

    public static double getValidDepositAmount() {
        return ThreadLocalRandom.current().nextInt(1, 500001) / 100.0;
    }
}
