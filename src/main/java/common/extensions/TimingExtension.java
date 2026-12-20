package common.extensions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {

  private final Map<String, Long> startTimes = new ConcurrentHashMap<>();

  @Override
  public void beforeTestExecution(ExtensionContext extensionContext) throws Exception {
    String testId = extensionContext.getUniqueId();
    String testName =
        extensionContext.getRequiredTestClass().getName() + "." + extensionContext.getDisplayName();
    startTimes.put(testId, System.currentTimeMillis());
    System.out.println("Thread " + Thread.currentThread().getName() + ": Test started " + testName);
  }

  @Override
  public void afterTestExecution(ExtensionContext extensionContext) throws Exception {
    String testId = extensionContext.getUniqueId();
    String testName =
        extensionContext.getRequiredTestClass().getName() + "." + extensionContext.getDisplayName();
    Long testDuration = System.currentTimeMillis() - startTimes.get(testId);
    System.out.println(
        "Thread "
            + Thread.currentThread().getName()
            + ": Test finished "
            + testName
            + ", test duration "
            + testDuration
            + " ms");
  }
}
