package api.constants;


public class TransferMessage {

    private TransferMessage() {}

    public static final String APPROVED =
            "Transfer approved and processed immediately";

    public static final String BLOCKED =
            "Transfer blocked due to fraud detection";

    public static final String MANUAL_REVIEW_REQUIRED =
            "Transfer requires manual review";

    public static final String VERIFICATION_REQUIRED =
            "Additional verification required";
}
