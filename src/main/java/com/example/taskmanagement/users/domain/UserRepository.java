package com.example.taskmanagement.users.domain;

import java.util.Optional;

/** 実装は infrastructure 層に置く。 */
public interface UserRepository {

    Optional<User> findById(long id);
}
