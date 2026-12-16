package common.storage;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.steps.UserSteps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SessionStorage {
    private static final SessionStorage INSTANCE = new SessionStorage();

    private final LinkedHashMap<CreateUserRequest, UserSteps> userStepsMap = new LinkedHashMap<>();

    private final Map<Integer, List<AccountResponse>> userAccountsMap = new LinkedHashMap<>();

    private SessionStorage() {}

    public static void addUsers(List<CreateUserRequest> users) {
        for (CreateUserRequest user: users) {
            INSTANCE.userStepsMap.put(user, new UserSteps(user.getUsername(), user.getPassword()));
        }
    }

    public static void addAccount(int userNumber, AccountResponse account) {
        INSTANCE.userAccountsMap.computeIfAbsent(userNumber, key -> new ArrayList<>()).add(account);
    }

    /*
    Возавращаем объект CreateUserRequest по его порядковому номеру в списке созданных пользователей
    параметр индекс - порядковый номер, начиная с 1, а не с 0
    возвращаем объект CreateUserRequest, соотвествующий указанному порядковому номеру
     */
    public static CreateUserRequest getUser(int number) {
        return new ArrayList<>(INSTANCE.userStepsMap.keySet()).get(number - 1);
    }

    public static CreateUserRequest getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(INSTANCE.userStepsMap.values()).get(number - 1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static AccountResponse getAccount(int userNumber, int accountNumber) {
        return INSTANCE.userAccountsMap.get(userNumber).get(accountNumber - 1);
    }

    public static AccountResponse getAccount() {
        return getAccount(1);
    }

    public static AccountResponse getAccount(int userNumber) {
        return getAccount(userNumber, 1);
    }

    public static void clear() {
        INSTANCE.userStepsMap.clear();
        INSTANCE.userAccountsMap.clear();
    }
}
