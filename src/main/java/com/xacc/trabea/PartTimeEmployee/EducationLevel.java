package com.xacc.trabea.PartTimeEmployee;

import lombok.Getter;

@Getter
public enum EducationLevel {
    ELEMENTARY_SCHOOL("Elementary School (SD)"),
    JUNIOR_HIGH_SCHOOL("Junior High School (SMP)"),
    HIGH_SCHOOL("High School (SMA)"),
    BACHELOR("University – Bachelor (Kuliah – lulusan S1)"),
    MASTER("University – Master (Kuliah – lulusan S2)"),
    DOCTORATE("University – Doctorate (Kuliah – lulusan S3)");

    private final String label;

    EducationLevel(String label) {
        this.label = label;
    }
}
