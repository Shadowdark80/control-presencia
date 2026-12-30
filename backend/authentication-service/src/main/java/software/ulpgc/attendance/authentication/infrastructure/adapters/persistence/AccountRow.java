package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

final class AccountRow {
    private AccountRow() {
    }

    static Account read(ResultSet row) throws SQLException {
        return Account.builder()
                .employeeId(row.getObject("employee_id", UUID.class))
                .username(new Username(row.getString("username")))
                .role(Role.valueOf(row.getString("role")))
                .passwordHash(row.getString("password_hash"))
                .createdAt(row.getObject("created_at", OffsetDateTime.class).toInstant())
                .build();
    }
}
