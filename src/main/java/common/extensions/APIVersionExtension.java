package common.extensions;

import common.annotations.APIVersion;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;

    public class APIVersionExtension implements ExecutionCondition {

        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(
                ExtensionContext context) {

            APIVersion annotation = context.getElement()
                    .map(element -> element.getAnnotation(APIVersion.class))
                    .orElse(null);

            if (annotation == null) {
                return ConditionEvaluationResult.enabled(
                        "No API version restriction"
                );
            }

            String currentVersion = System.getProperty(
                    "api.version",
                    "with_database_with_fix"
            );

            boolean supported = Arrays.asList(annotation.value())
                    .contains(currentVersion);

            if (supported) {
                return ConditionEvaluationResult.enabled(
                        "Test supports API version: " + currentVersion
                );
            }

            return ConditionEvaluationResult.disabled(
                    "Test is not supported for API version: " + currentVersion
            );
        }
    }
