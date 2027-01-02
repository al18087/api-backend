package com.example.taskmanagement.common.domain;

import java.util.List;

/**
 * ページング取得した一覧の 1 ページ分。
 *
 * @param items 取得した要素
 * @param page ページ番号 (0始まり)
 * @param size 1ページあたりの件数
 * @param totalElements 総件数
 */
public record Page<T>(List<T> items, int page, int size, long totalElements) {

    /** 総ページ数。0 件の場合は 0 になる。 */
    public int totalPages() {
        return Math.toIntExact(Math.ceilDiv(totalElements, size));
    }
}
