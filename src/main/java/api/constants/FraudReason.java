package api.constants;

public class FraudReason {
    FraudReason() {}
    public static final String LOW_RISK = "Low risk transaction";
    public static final String HIGH_RISK = "High risk transaction";
    public static final String MANUAL_CHECK_REQUIRED = "Manual check required";
    public static final String VERIFICATION_REQUIRED = "Additional verification required";
    public static final String UNEXPECTED_ERROR =  "Unexpected error during fraud check: %d";
    public static final String SERVICE_UNAVAILABLE =  "Fraud detection service is currently unavailable";

    public static final double LOW_RISK_SCORE = 0.2;
    public static final double MEDIUM_RISK_SCORE = 0.6;
    public static final double HIGH_RISK_SCORE = 0.9;
}
