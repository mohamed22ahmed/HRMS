package com.hrms.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

// The rules that the database checks by itself. They also help when two people save at the same moment,
// because then both of them pass the check in our code.
class DatabaseRulesTest extends ApiTest {
    private final UUID karim = UUID.randomUUID();
    private final UUID sara = UUID.randomUUID();

    @Autowired
    private JdbcTemplate sql;

    @Test
    void aNameComesOnlyOnceInACompany() {
        workSchedule(company);
        calendar(company);
        shift(company);
        rotation(company);

        refused("uk_work_schedules_name", () -> workSchedule(company));
        refused("uk_holiday_calendars_name", () -> calendar(company));
        refused("uk_shifts_name", () -> shift(company));
        refused("uk_shift_rotations_name", () -> rotation(company));

        workSchedule(otherCompany); // another company may use the same name
    }

    @Test
    void aWeekHasEveryDayOnlyOnce() {
        UUID schedule = workSchedule(company);
        UUID shift = shift(company);
        String days = "work_schedule_days";
        insert(days, "schedule_id", schedule, "day_of_week", 7, "is_working_day", true, "start_time", "09:00", "end_time", "17:00");
        insert(days, "schedule_id", schedule, "day_of_week", 5, "is_working_day", false);
        insert("shift_days", "shift_id", shift, "day_of_week", 5, "is_working_day", false);

        refused("uk_work_schedule_days_day", () -> insert(days, "schedule_id", schedule, "day_of_week", 7, "is_working_day", false));
        refused("chk_work_schedule_days_day_of_week", () -> insert(days, "schedule_id", schedule, "day_of_week", 8, "is_working_day", false));
        refused("uk_shift_days_day", () -> insert("shift_days", "shift_id", shift, "day_of_week", 5, "is_working_day", false));
        refused("chk_shift_days_day_of_week", () -> insert("shift_days", "shift_id", shift, "day_of_week", 0, "is_working_day", false));
    }

    @Test
    void aWorkingDayHasHoursAndAFreeDayHasNone() {
        UUID schedule = workSchedule(company);
        String days = "work_schedule_days";

        refused("chk_work_schedule_days_hours", () -> insert(days, "schedule_id", schedule, "day_of_week", 1, "is_working_day", true));
        refused("chk_work_schedule_days_hours", () -> insert(days, "schedule_id", schedule, "day_of_week", 1, "is_working_day", true, "start_time", "09:00"));
        refused("chk_work_schedule_days_hours", () -> insert(days, "schedule_id", schedule, "day_of_week", 1, "is_working_day", true, "start_time", "17:00", "end_time", "09:00"));
        refused("chk_work_schedule_days_hours", () -> insert(days, "schedule_id", schedule, "day_of_week", 1, "is_working_day", false, "start_time", "09:00", "end_time", "17:00"));
        refused("chk_special_working_days_hours", () -> insert("special_working_days", "date", "2027-01-16", "name", "Stock count", "start_time", "14:00", "end_time", "10:00"));
    }

    @Test
    void aNightShiftEndsOnTheNextDay() {
        UUID shift = insert("shifts", "name", "Night", "start_time", "22:00", "end_time", "06:00", "timezone", "Africa/Cairo", "crosses_midnight", true);
        insert("shift_days", "shift_id", shift, "day_of_week", 1, "is_working_day", true, "start_time", "23:00", "end_time", "07:00", "crosses_midnight", true);
        insert("shift_breaks", "shift_id", shift, "name", "Tea", "start_time", "23:50", "end_time", "00:10", "is_paid", true);

        refused("chk_shifts_crosses_midnight", () -> insert("shifts", "name", "Late", "start_time", "22:00", "end_time", "06:00", "timezone", "Africa/Cairo", "crosses_midnight", false));
        refused("chk_shifts_crosses_midnight", () -> insert("shifts", "name", "Early", "start_time", "06:00", "end_time", "14:00", "timezone", "Africa/Cairo", "crosses_midnight", true));
        refused("chk_shift_days_hours", () -> insert("shift_days", "shift_id", shift, "day_of_week", 2, "is_working_day", true, "start_time", "23:00", "end_time", "07:00", "crosses_midnight", false));
        refused("chk_shift_breaks_times", () -> insert("shift_breaks", "shift_id", shift, "name", "No time", "start_time", "02:00", "end_time", "02:00", "is_paid", true));
    }

    @Test
    void theSameHolidayComesOnlyOnceInACalendar() {
        UUID calendar = calendar(company);
        String[] year2027 = {"2027-01-25", "2027-01-25"};
        holiday(calendar, "National holiday", "PUBLIC", year2027);
        holiday(calendar, "Founders' day", "COMPANY", year2027); // two different holidays on one day are fine
        holiday(calendar, "National holiday", "PUBLIC", "2028-01-25", "2028-01-25");

        refused("uk_holidays_name", () -> holiday(calendar, "National holiday", "PUBLIC", year2027));
        refused("chk_holidays_dates", () -> holiday(calendar, "Spring", "OTHER", "2027-03-10", "2027-03-09"));
        refused("chk_holidays_type", () -> holiday(calendar, "Spring", "PARTY", "2027-03-10", "2027-03-10"));
    }

    @Test
    void aBranchFollowsOnlyOneCalendar() {
        UUID egypt = calendar(company);
        UUID canada = insert("holiday_calendars", "name", "Canada", "timezone", "America/Toronto");
        UUID cairo = UUID.randomUUID();
        insert("holiday_calendar_assignments", "calendar_id", egypt, "assignment_type", "BRANCH", "assignment_reference_id", cairo);

        refused("uk_holiday_calendar_assignments_reference", () -> insert("holiday_calendar_assignments",
                "calendar_id", canada, "assignment_type", "BRANCH", "assignment_reference_id", cairo));
    }

    @Test
    void nobodyFollowsTwoSchedulesAtTheSameTime() {
        UUID schedule = workSchedule(company);
        String table = "work_schedule_assignments";
        insert(table, "schedule_id", schedule, "employee_id", karim, "effective_from", "2027-01-01", "effective_to", "2027-01-31");
        insert(table, "schedule_id", schedule, "employee_id", karim, "effective_from", "2027-02-01"); // no last day: it goes on
        insert(table, "schedule_id", schedule, "employee_id", sara, "effective_from", "2027-01-01");

        refused("ex_work_schedule_assignments_overlap", () -> insert(table, "schedule_id", schedule, "employee_id", karim, "effective_from", "2027-01-31", "effective_to", "2027-01-31"));
        refused("ex_work_schedule_assignments_overlap", () -> insert(table, "schedule_id", schedule, "employee_id", karim, "effective_from", "2030-01-01"));
        refused("chk_work_schedule_assignments_dates", () -> insert(table, "schedule_id", schedule, "employee_id", karim, "effective_from", "2026-12-02", "effective_to", "2026-12-01"));
    }

    @Test
    void nobodyHasTwoShiftsAtTheSameTime() {
        UUID shift = shift(company);
        String table = "shift_assignments";
        insert(table, "shift_id", shift, "employee_id", karim, "effective_from", "2027-02-01", "effective_to", "2027-02-28");
        insert(table, "shift_id", shift, "employee_id", karim, "shift_date", "2027-02-10", "effective_from", "2027-02-10"); // one day inside the period
        insert(table, "shift_id", shift, "employee_id", sara, "shift_date", "2027-02-10", "effective_from", "2027-02-10");

        refused("uk_shift_assignments_day", () -> insert(table, "shift_id", shift, "employee_id", karim, "shift_date", "2027-02-10", "effective_from", "2027-02-10"));
        refused("ex_shift_assignments_overlap", () -> insert(table, "shift_id", shift, "employee_id", karim, "effective_from", "2027-02-28"));
        refused("chk_shift_assignments_dates", () -> insert(table, "shift_id", shift, "employee_id", karim, "effective_from", "2027-04-02", "effective_to", "2027-04-01"));
        // For one day, effective_from is the same day, and effective_to stays empty.
        refused("chk_shift_assignments_dates", () -> insert(table, "shift_id", shift, "employee_id", karim, "shift_date", "2027-04-01", "effective_from", "2027-04-02"));
        refused("chk_shift_assignments_dates", () -> insert(table, "shift_id", shift, "employee_id", karim, "shift_date", "2027-04-01", "effective_from", "2027-04-01", "effective_to", "2027-04-01"));
    }

    @Test
    void aRotationHasEveryDayOnceAndADayOffHasNoShift() {
        UUID rotation = rotation(company);
        UUID shift = shift(company);
        String table = "shift_rotation_patterns";
        insert(table, "rotation_id", rotation, "cycle_day", 1, "shift_id", shift, "is_day_off", false);
        insert(table, "rotation_id", rotation, "cycle_day", 2, "is_day_off", true);

        refused("uk_shift_rotation_patterns_cycle_day", () -> insert(table, "rotation_id", rotation, "cycle_day", 1, "is_day_off", true));
        refused("chk_shift_rotation_patterns_cycle_day", () -> insert(table, "rotation_id", rotation, "cycle_day", 0, "is_day_off", true));
        refused("chk_shift_rotation_patterns_day_off", () -> insert(table, "rotation_id", rotation, "cycle_day", 3, "shift_id", shift, "is_day_off", true));
        refused("chk_shift_rotation_patterns_day_off", () -> insert(table, "rotation_id", rotation, "cycle_day", 3, "is_day_off", false));
        refused("chk_shift_rotations_cycle_length", () -> insert("shift_rotations", "name", "Nothing", "rotation_type", "CUSTOM", "cycle_length", 0));
    }

    @Test
    void nobodyFollowsTwoRotationsAtTheSameTime() {
        UUID rotation = rotation(company);
        String table = "shift_rotation_assignments";
        insert(table, "rotation_id", rotation, "employee_id", karim, "start_date", "2027-01-01");
        insert(table, "rotation_id", rotation, "employee_id", sara, "start_date", "2027-01-03");

        refused("ex_shift_rotation_assignments_overlap", () -> insert(table, "rotation_id", rotation, "employee_id", karim, "start_date", "2027-06-01"));
        refused("chk_shift_rotation_assignments_dates", () -> insert(table, "rotation_id", rotation, "employee_id", UUID.randomUUID(), "start_date", "2027-01-02", "end_date", "2027-01-01"));
    }

    @Test
    void aSwapNeedsTwoPeopleAndTwoShifts() {
        UUID shift = shift(company);
        UUID first = insert("shift_assignments", "shift_id", shift, "employee_id", karim, "shift_date", "2027-01-20", "effective_from", "2027-01-20");
        UUID second = insert("shift_assignments", "shift_id", shift, "employee_id", sara, "shift_date", "2027-01-20", "effective_from", "2027-01-20");
        swap(karim, sara, first, second, "PENDING");

        refused("chk_shift_swap_requests_people", () -> swap(karim, karim, first, second, "PENDING"));
        refused("chk_shift_swap_requests_shifts", () -> swap(karim, sara, first, first, "PENDING"));
        refused("chk_shift_swap_requests_status", () -> swap(karim, sara, first, second, "MAYBE"));
        refused("chk_shift_swap_requests_approved_by", () -> swap(karim, sara, first, second, "APPROVED")); // who said yes?
    }

    @Test
    void whatIsInUseCannotBeDeleted() {
        UUID schedule = workSchedule(company);
        insert("work_schedule_assignments", "schedule_id", schedule, "employee_id", karim, "effective_from", "2027-01-01");

        refused("fk_work_schedule_assignments_schedule", () -> sql.update("DELETE FROM work_schedules WHERE id = ?", schedule));
    }

    @Test
    void nobodyCanUseTheDataOfAnotherCompany() {
        UUID theirSchedule = workSchedule(otherCompany);
        UUID theirCalendar = calendar(otherCompany);
        UUID theirShift = shift(otherCompany);
        UUID theirRotation = rotation(otherCompany);
        UUID ourRotation = rotation(company);
        UUID ourShift = shift(company);
        UUID theirs = insertFor(otherCompany, "shift_assignments", "shift_id", theirShift, "employee_id", sara, "shift_date", "2027-01-20", "effective_from", "2027-01-20");
        UUID ours = insert("shift_assignments", "shift_id", ourShift, "employee_id", karim, "shift_date", "2027-01-20", "effective_from", "2027-01-20");

        refused("fk_work_schedule_days_schedule", () -> insert("work_schedule_days", "schedule_id", theirSchedule, "day_of_week", 1, "is_working_day", false));
        refused("fk_work_schedule_assignments_schedule", () -> insert("work_schedule_assignments", "schedule_id", theirSchedule, "employee_id", karim, "effective_from", "2027-01-01"));
        refused("fk_holidays_calendar", () -> holiday(theirCalendar, "Our holiday", "COMPANY", "2027-01-25", "2027-01-25"));
        refused("fk_holiday_calendar_assignments_calendar", () -> insert("holiday_calendar_assignments", "calendar_id", theirCalendar, "assignment_type", "EMPLOYEE", "assignment_reference_id", karim));
        refused("fk_shift_days_shift", () -> insert("shift_days", "shift_id", theirShift, "day_of_week", 1, "is_working_day", false));
        refused("fk_shift_breaks_shift", () -> insert("shift_breaks", "shift_id", theirShift, "name", "Lunch", "start_time", "12:00", "end_time", "13:00", "is_paid", false));
        refused("fk_shift_assignments_shift", () -> insert("shift_assignments", "shift_id", theirShift, "employee_id", karim, "effective_from", "2027-01-01"));
        refused("fk_shift_rotation_patterns_rotation", () -> insert("shift_rotation_patterns", "rotation_id", theirRotation, "cycle_day", 1, "is_day_off", true));
        refused("fk_shift_rotation_patterns_shift", () -> insert("shift_rotation_patterns", "rotation_id", ourRotation, "cycle_day", 1, "shift_id", theirShift, "is_day_off", false));
        refused("fk_shift_rotation_assignments_rotation", () -> insert("shift_rotation_assignments", "rotation_id", theirRotation, "employee_id", karim, "start_date", "2027-01-01"));
        refused("fk_shift_swap_requests_target_assignment", () -> swap(karim, sara, ours, theirs, "PENDING"));
        refused("fk_shift_swap_requests_requester_assignment", () -> swap(sara, karim, theirs, ours, "PENDING"));
    }

    // ---------- one row of each kind ----------

    private UUID workSchedule(UUID company) {
        return insertFor(company, "work_schedules", "name", "Office hours", "timezone", "Africa/Cairo");
    }

    private UUID calendar(UUID company) {
        return insertFor(company, "holiday_calendars", "name", "Egypt", "timezone", "Africa/Cairo");
    }

    private UUID shift(UUID company) {
        return insertFor(company, "shifts", "name", "Morning", "start_time", "06:00", "end_time", "14:00", "timezone", "Africa/Cairo", "crosses_midnight", false);
    }

    private UUID rotation(UUID company) {
        return insertFor(company, "shift_rotations", "name", "Guards", "rotation_type", "CUSTOM", "cycle_length", 6);
    }

    private UUID holiday(UUID calendar, String name, String type, String... dates) {
        return insert("holidays", "calendar_id", calendar, "name", name, "type", type, "start_date", dates[0], "end_date", dates[1]);
    }

    private UUID swap(UUID requester, UUID target, UUID first, UUID second, String status) {
        return insert("shift_swap_requests", "requester_employee_id", requester, "target_employee_id", target,
                "requester_assignment_id", first, "target_assignment_id", second, "status", status);
    }

    private UUID insert(String table, Object... namesAndValues) {
        return insertFor(company, table, namesAndValues);
    }

    private UUID insertFor(UUID company, String table, Object... namesAndValues) {
        Map<String, Object> row = new LinkedHashMap<>();
        UUID id = UUID.randomUUID();
        row.put("id", id);
        row.put("tenant_id", company);
        for (int i = 0; i < namesAndValues.length; i += 2) {
            row.put((String) namesAndValues[i], namesAndValues[i + 1]);
        }

        // Texts such as '2027-01-16' stay without a type, so PostgreSQL reads them as a date or a time.
        String values = String.join(", ", row.values().stream()
                .map(value -> value instanceof String text ? "'" + text.replace("'", "''") + "'" : "?").toList());
        sql.update("INSERT INTO " + table + " (" + String.join(", ", row.keySet()) + ") VALUES (" + values + ")",
                row.values().stream().filter(value -> !(value instanceof String)).toArray());
        return id;
    }

    private static void refused(String rule, Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("\"" + rule + "\"");
    }
}
