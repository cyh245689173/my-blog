package com.example.pixelblog.common.constant;

import java.util.List;

/**
 * 计划类型常量（与 plans.type 字段取值一致）
 */
public final class PlanTypeConstants {

    public static final String YEAR = "YEAR";
    public static final String MONTH = "MONTH";
    public static final String WEEK = "WEEK";
    public static final String DAY = "DAY";

    /** 全部合法类型（固定顺序） */
    public static final List<String> ALL = List.of(YEAR, MONTH, WEEK, DAY);

    private PlanTypeConstants() {
    }

    public static boolean isAllowed(final String type) {
        return type != null && ALL.contains(type);
    }
}
