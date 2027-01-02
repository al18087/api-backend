package com.example.taskmanagement.users.infrastructure;

import com.example.taskmanagement.users.domain.EmailAlreadyUsedException;
import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcUserRepository implements UserRepository {

    private final JdbcClient jdbcClient;

    JdbcUserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public User create(final String name, final String email) {
        try {
            return jdbcClient.sql("""
                    INSERT INTO users (name, email) VALUES (:name, :email)
                    RETURNING id, name, email, created_at, updated_at
                    """)
                    .param("name", name)
                    .param("email", email)
                    .query(JdbcUserRepository::toUser)
                    .single();
        } catch (final DuplicateKeyException e) {
            throw new EmailAlreadyUsedException();
        }
    }

    @Override
    public Optional<User> findById(long id) {
        return jdbcClient.sql("SELECT id, name, email, created_at, updated_at FROM users WHERE id = :id")
                .param("id", id)
                .query(JdbcUserRepository::toUser)
                .optional();
    }

    @Override
    public Optional<User> update(final long id, final String name, final String email) {
        try {
            return jdbcClient.sql("""
                    UPDATE users SET name = :name, email = :email, updated_at = now()
                    WHERE id = :id
                    RETURNING id, name, email, created_at, updated_at
                    """)
                    .param("name", name)
                    .param("email", email)
                    .param("id", id)
                    .query(JdbcUserRepository::toUser)
                    .optional();
        } catch (final DuplicateKeyException e) {
            throw new EmailAlreadyUsedException();
        }
    }

    @Override
    public List<User> listUsers(final int page, final int size) {
        final long offset = (long) page * size;
        return jdbcClient.sql("""
                SELECT id, name, email, created_at, updated_at
                FROM users
                ORDER BY id
                LIMIT :size OFFSET :offset
                """)
                .param("size", size)
                .param("offset", offset)
                .query(JdbcUserRepository::toUser)
                .list();
    }

    @Override
    public long count() {
        return jdbcClient.sql("SELECT COUNT(*) FROM users")
                .query(Long.class)
                .single();
    }

    private static User toUser(final ResultSet rs, final int rowNum) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class));
    }
}
