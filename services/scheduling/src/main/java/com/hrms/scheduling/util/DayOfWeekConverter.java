package com.hrms.scheduling.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.DayOfWeek;

// The requests say SUNDAY, and the tables say 7. Monday is 1. This works by itself for every DayOfWeek in an entity.
@Converter(autoApply = true)
public class DayOfWeekConverter implements AttributeConverter<DayOfWeek, Integer> {

    @Override
    public Integer convertToDatabaseColumn(DayOfWeek day) {
        return day == null ? null : day.getValue();
    }

    @Override
    public DayOfWeek convertToEntityAttribute(Integer number) {
        return number == null ? null : DayOfWeek.of(number);
    }
}
