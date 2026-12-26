package com.example.pixelblog.common.result;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RestResultTest {

    @Test
    void success_withData_shouldWrapSuccessCode() {
        final RestResult<String> result = RestResult.success("payload");

        assertThat(result.getCode()).isZero();
        assertThat(result.getMessage()).isEqualTo("ok");
        assertThat(result.getData()).isEqualTo("payload");
    }

    @Test
    void success_withoutData_shouldReturnNullData() {
        final RestResult<Void> result = RestResult.success();

        assertThat(result.getCode()).isZero();
        assertThat(result.getData()).isNull();
    }

    @Test
    void error_withResultCode_shouldSetCodeAndMessage() {
        final RestResult<Void> result = RestResult.error(ResultCode.NOT_FOUND);

        assertThat(result.getCode()).isEqualTo(40400);
        assertThat(result.getMessage()).isEqualTo("资源不存在");
        assertThat(result.getData()).isNull();
    }

    @Test
    void resultCode_fromUnknownCode_shouldFallbackToInternalError() {
        assertThat(ResultCode.fromCode(99999)).isEqualTo(ResultCode.INTERNAL_ERROR);
        assertThat(ResultCode.fromCode(40400)).isEqualTo(ResultCode.NOT_FOUND);
    }

    @Test
    void pageResult_of_withConverter_shouldConvertRecords() {
        final Page<String> source = new Page<>(2, 5);
        source.setRecords(List.of("a", "bb"));
        source.setTotal(12);

        final PageResult<Integer> result = PageResult.of(source, String::length);

        assertThat(result.getList()).containsExactly(1, 2);
        assertThat(result.getTotal()).isEqualTo(12);
        assertThat(result.getPage()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(5);
    }
}
