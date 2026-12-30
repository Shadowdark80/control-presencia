package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Account;

import java.util.List;

public record AccountResponse(String employeeId, String username, String role, String createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.employeeId().toString(), account.username().value(), account.role().name(),
                account.createdAt().toString());
    }

    public static List<AccountResponse> from(List<Account> accounts) {
        return accounts.stream().map(AccountResponse::from).toList();
    }
}
