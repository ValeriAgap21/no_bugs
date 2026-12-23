package ui.pages;

import java.math.BigDecimal;
import java.util.Locale;
import lombok.Getter;

@Getter
public enum BankAlert {
  USER_CREATED_SUCCESSFULLY("✅ User created successfully!"),
  USERNAME_MUST_BE_BETWEEN_3_AND_15_CHARACTERS("Username must be between 3 and 15 characters"),
  NEW_ACCOUNT_CREATED("✅ New Account Created! Account Number: "),
  SUCCESSFULLY_DEPOSITED("✅ Successfully deposited $%s to account %s!"),
  DEPOSIT_MUST_BE_LESS_OR_EQUAL_5000("❌ Please deposit less or equal to 5000$."),
  ENTER_A_VALID_AMOUNT("❌ Please enter a valid amount."),
  NAME_UPDATED_SUCCESSFULLY("✅ Name updated successfully!"),
  ENTER_A_VALID_NAME("❌ Please enter a valid name."),
  NAME_MUST_CONTAIN_TWO_WORDS_WITH_LETTER_ONLY("Name must contain two words with letters only"),
  SUCCESSFULLY_TRANSFERRED("✅ Successfully transferred $%s to account %s!"),
  FILL_ALL_FIELDS_AND_CONFIRM("❌ Please fill all fields and confirm."),
  INVALID_TRANSFER("Invalid transfer: insufficient funds or invalid accounts"),
  REPEAT_TRANSFER_SUCCESSFUL("✅ Transfer of $%s successful from Account %d to %d!");

  private final String message;

  BankAlert(String message) {
    this.message = message;
  }

  public String getMessage(Object... args) {
    Object[] formattedArgs = args.clone();

    if (this == SUCCESSFULLY_DEPOSITED
            || this == SUCCESSFULLY_TRANSFERRED) {
      formattedArgs[0] = BigDecimal
              .valueOf(((Number) args[0]).doubleValue())
              .stripTrailingZeros()
              .toPlainString();
    }

    return String.format(Locale.US, message, formattedArgs);
  }
}
