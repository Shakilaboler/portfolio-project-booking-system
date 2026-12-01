package com.kenzie.appserver.service;

import com.kenzie.appserver.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateParserTest {

    @Test
    void parsesIsoDate() {
        assertThat(DateParser.parse("dob", "1990-03-15")).isEqualTo(LocalDate.of(1990, 3, 15));
    }

    @Test
    void parsesUsDate() {
        assertThat(DateParser.parse("dob", "03/15/1990")).isEqualTo(LocalDate.of(1990, 3, 15));
    }

    @Test
    void trimsSpaces() {
        assertThat(DateParser.parse("dob", "  1990-03-15 ")).isEqualTo(LocalDate.of(1990, 3, 15));
    }

    @Test
    void acceptsLeapDayInLeapYear() {
        assertThat(DateParser.parse("date", "2024-02-29")).isEqualTo(LocalDate.of(2024, 2, 29));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2023-02-29", "2023-02-30", "13/01/2020", "02/30/2020", "1990-3-15", "tomorrow", "15-03-1990"})
    void rejectsImpossibleOrUnknownDates(String input) {
        assertThatThrownBy(() -> DateParser.parse("dob", input))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("dob must be a valid date");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingDate(String input) {
        assertThatThrownBy(() -> DateParser.parse("date", input))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("date is required.");
    }

    @Test
    void tryParseReturnsEmptyForBadStoredData() {
        assertThat(DateParser.tryParse("not a date")).isEmpty();
        assertThat(DateParser.tryParse(null)).isEmpty();
    }

    @Test
    void formatsAsIso() {
        assertThat(DateParser.format(LocalDate.of(2024, 1, 5))).isEqualTo("2024-01-05");
        assertThat(DateParser.format(null)).isNull();
    }
}
