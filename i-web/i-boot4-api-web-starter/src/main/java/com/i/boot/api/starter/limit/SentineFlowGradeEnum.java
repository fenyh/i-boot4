package com.i.boot.api.starter.limit;

import lombok.Getter;

@Getter
public enum SentineFlowGradeEnum {

    FLOW_GRADE_THREAD(0),
    FLOW_GRADE_QPS(1);

    private final int grade;

    SentineFlowGradeEnum(int grade) {
        this.grade = grade;
    }

}
