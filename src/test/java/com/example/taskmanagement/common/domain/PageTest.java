package com.example.taskmanagement.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PageTest {

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 1", "20, 1", "21, 2"})
    void 総ページ数は端数を切り上げる(final long totalElements, final int expected) {
        assertThat(new Page<>(List.of(), 0, 20, totalElements).totalPages()).isEqualTo(expected);
    }
}
