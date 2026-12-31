package com.example.taskmanagement.users.domain;

import java.util.Optional;

/** 実装は infrastructure 層に置く。 */
public interface UserRepository {

    /**
     * ユーザーを作成する
     * 
     * @param name ユーザー名
     * @param email メールアドレス
     * @return 作成されたユーザー
     */
    User create(final String name, final String email);

    Optional<User> findById(long id);

    /**
     * ユーザーを更新する
     * 
     * @param id ユーザーID
     * @param name ユーザー名
     * @param email メールアドレス
     * @return 更新されたユーザー
     */
    Optional<User> update(final long id, final String name, final String email);
}
