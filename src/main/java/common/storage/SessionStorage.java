package common.storage;

import api.models.AccountResponse;
import api.models.CreateUserRequest;
import api.requests.steps.UserSteps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SessionStorage {

     /* Thread Local - способ сделать SessionStorage потокобезопасным

    Каждый поток обращаясь к INSTANCE.get() получают свою КОПИЮ

    Map<Thread, SessionStorage>

    Тест1 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ1), работает с ними
    Тест2 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ2), работает с ними
    Тест3 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ3), работает с ними
     */

    private static final ThreadLocal<SessionStorage> INSTANCE = ThreadLocal.withInitial(SessionStorage::new);

    private final LinkedHashMap<CreateUserRequest, UserSteps> userStepsMap = new LinkedHashMap<>();

    private final Map<Integer, List<AccountResponse>> userAccountsMap = new LinkedHashMap<>();

    private SessionStorage() {}

    public static void addUsers(List<CreateUserRequest> users) {
        for (CreateUserRequest user: users) {
            INSTANCE.get().userStepsMap.put(user, new UserSteps(user.getUsername(), user.getPassword()));
        }
    }

    public static void addAccount(int userNumber, AccountResponse account) {
        INSTANCE.get().userAccountsMap.computeIfAbsent(userNumber, key -> new ArrayList<>()).add(account);
    }

    /*
    Возавращаем объект CreateUserRequest по его порядковому номеру в списке созданных пользователей
    параметр индекс - порядковый номер, начиная с 1, а не с 0
    возвращаем объект CreateUserRequest, соотвествующий указанному порядковому номеру
     */
    public static CreateUserRequest getUser(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.keySet()).get(number - 1);
    }

    public static CreateUserRequest getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.values()).get(number - 1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static AccountResponse getAccount(int userNumber, int accountNumber) {
        return INSTANCE.get().userAccountsMap.get(userNumber).get(accountNumber - 1);
    }

    public static AccountResponse getAccount() {
        return getAccount(1);
    }

    public static AccountResponse getAccount(int userNumber) {
        return getAccount(userNumber, 1);
    }

    public static void clear() {
        INSTANCE.remove();
    }
}
