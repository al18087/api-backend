package com.example.taskmanagement.users.domain;

import java.util.Optional;
import java.util.List;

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

    /**
     * ユーザー一覧を ID の昇順で取得する
     *
     * @param page ページ番号 (0始まり)
     * @param size 1ページあたりの件数
     * @return ユーザー一覧
     */
    List<User> listUsers(final int page, final int size);

    /**
     * ユーザーの総件数を取得する
     *
     * @return 総件数
     */
    long count();
}
