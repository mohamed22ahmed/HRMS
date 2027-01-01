package com.hrms.scheduling.entity;

import com.hrms.scheduling.ApiTest;
import com.hrms.scheduling.enums.AssignmentType;
import com.hrms.scheduling.enums.HolidayType;
import com.hrms.scheduling.enums.RotationType;
import com.hrms.scheduling.repository.HolidayCalendarAssignmentRepository;
import com.hrms.scheduling.repository.HolidayCalendarRepository;
import com.hrms.scheduling.repository.HolidayRepository;
import com.hrms.scheduling.repository.ShiftAssignmentRepository;
import com.hrms.scheduling.repository.ShiftRepository;
import com.hrms.scheduling.repository.ShiftRotationAssignmentRepository;
import com.hrms.scheduling.repository.ShiftRotationRepository;
import com.hrms.scheduling.repository.ShiftSwapRequestRepository;
import com.hrms.scheduling.repository.SpecialWorkingDayRepository;
import com.hrms.scheduling.repository.WorkScheduleAssignmentRepository;
import com.hrms.scheduling.repository.WorkScheduleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

// Do the entities fit the tables, and do the difficult cases work?
class EntitiesTest extends ApiTest {
    private static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");
    private static final LocalDate JANUARY_20 = LocalDate.of(2027, 1, 20);

    private final UUID karim = UUID.randomUUID();
    private final UUID sara = UUID.randomUUID();

    @Autowired private TransactionTemplate transaction;
    @Autowired private List<JpaRepository<? extends BaseEntity, UUID>> repositories;
    @Autowired private WorkScheduleRepository workScheduleRepository;
    @Autowired private WorkScheduleAssignmentRepository workScheduleAssignmentRepository;
    @Autowired private SpecialWorkingDayRepository specialWorkingDayRepository;
    @Autowired private HolidayCalendarRepository holidayCalendarRepository;
    @Autowired private HolidayRepository holidayRepository;
    @Autowired private HolidayCalendarAssignmentRepository holidayCalendarAssignmentRepository;
    @Autowired private ShiftRepository shiftRepository;
    @Autowired private ShiftAssignmentRepository shiftAssignmentRepository;
    @Autowired private ShiftRotationRepository shiftRotationRepository;
    @Autowired private ShiftRotationAssignmentRepository shiftRotationAssignmentRepository;
    @Autowired private ShiftSwapRequestRepository shiftSwapRequestRepository;

    @BeforeEach
    void logIn() {
        logInTo(company);
    }

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void everyTableWorksAndAnotherCompanySeesNothing() {
        fillEveryTable();

        assertThat(repositories).hasSize(15);
        assertThat(repositories).allSatisfy(repository -> assertThat(repository.findAll()).isNotEmpty()
                .allSatisfy(row -> assertThat(row.getTenantId()).isEqualTo(company)));

        logInTo(otherCompany);
        assertThat(repositories).allSatisfy(repository -> assertThat(repository.findAll()).isEmpty());
    }

    @Test
    void aWeekIsReplacedInOneStep() {
        UUID id = workScheduleRepository.save(officeHours()).getId();

        transaction.executeWithoutResult(all -> {
            WorkSchedule schedule = workScheduleRepository.findById(id).orElseThrow();
            schedule.setDays(List.of(workingDay(DayOfWeek.SUNDAY, 10, 16), workingDay(DayOfWeek.MONDAY, 10, 16)));
        });

        transaction.executeWithoutResult(all -> assertThat(workScheduleRepository.findById(id).orElseThrow().getDays())
                .extracting(WorkScheduleDay::getDayOfWeek, WorkScheduleDay::getStartTime)
                .containsExactly( // in the order of the week
                        tuple(DayOfWeek.MONDAY, LocalTime.of(10, 0)),
                        tuple(DayOfWeek.SUNDAY, LocalTime.of(10, 0))));
    }

    @Test
    void oneScheduleEndsAndTheNextOneStartsInOneStep() {
        WorkSchedule schedule = workScheduleRepository.save(officeHours());
        UUID first = workScheduleAssignmentRepository.save(follows(schedule, LocalDate.of(2027, 1, 1))).getId();

        transaction.executeWithoutResult(all -> {
            workScheduleAssignmentRepository.findById(first).orElseThrow().setEffectiveTo(LocalDate.of(2027, 1, 31));
            workScheduleAssignmentRepository.save(follows(schedule, LocalDate.of(2027, 2, 1)));
        });

        assertThat(workScheduleAssignmentRepository.findAll()).hasSize(2);
    }

    @Test
    void twoPeopleSwapTheirShiftsOnTheSameDay() {
        UUID evening = shiftAssignmentRepository.save(oneDay(shift("Evening", 14, 22), karim)).getId();
        UUID morning = shiftAssignmentRepository.save(oneDay(shift("Morning", 6, 14), sara)).getId();

        transaction.executeWithoutResult(all -> {
            shiftAssignmentRepository.findById(evening).orElseThrow().setEmployeeId(sara);
            shiftAssignmentRepository.findById(morning).orElseThrow().setEmployeeId(karim);
        });

        assertThat(shiftAssignmentRepository.findById(evening).orElseThrow().getEmployeeId()).isEqualTo(sara);
        assertThat(shiftAssignmentRepository.findById(morning).orElseThrow().getEmployeeId()).isEqualTo(karim);
    }

    // ---------- one row of each kind ----------

    private void fillEveryTable() {
        WorkSchedule schedule = workScheduleRepository.save(officeHours());
        workScheduleAssignmentRepository.save(follows(schedule, LocalDate.of(2027, 1, 1)));

        SpecialWorkingDay stockCount = new SpecialWorkingDay();
        stockCount.setDate(LocalDate.of(2027, 1, 16));
        stockCount.setName("Stock count");
        stockCount.setStartTime(LocalTime.of(10, 0));
        stockCount.setEndTime(LocalTime.of(14, 0));
        specialWorkingDayRepository.save(stockCount);

        HolidayCalendar egypt = new HolidayCalendar();
        egypt.setName("Egypt");
        egypt.setTimezone(CAIRO);
        holidayCalendarRepository.save(egypt);

        Holiday holiday = new Holiday();
        holiday.setCalendar(egypt);
        holiday.setName("National holiday");
        holiday.setType(HolidayType.PUBLIC);
        holiday.setStartDate(LocalDate.of(2027, 1, 25));
        holiday.setEndDate(LocalDate.of(2027, 1, 25));
        holidayRepository.save(holiday);

        HolidayCalendarAssignment branch = new HolidayCalendarAssignment();
        branch.setCalendar(egypt);
        branch.setAssignmentType(AssignmentType.BRANCH);
        branch.setAssignmentReferenceId(UUID.randomUUID());
        holidayCalendarAssignmentRepository.save(branch);

        Shift night = shift("Night", 22, 6);
        ShiftRotation guards = new ShiftRotation();
        guards.setName("Guards");
        guards.setRotationType(RotationType.CUSTOM);
        guards.setCycleLength(2);
        guards.setPattern(List.of(dayOfTheRound(1, night), dayOfTheRound(2, null)));
        shiftRotationRepository.save(guards);

        ShiftRotationAssignment turns = new ShiftRotationAssignment();
        turns.setRotation(guards);
        turns.setEmployeeId(karim);
        turns.setStartDate(LocalDate.of(2027, 1, 1));
        shiftRotationAssignmentRepository.save(turns);

        ShiftSwapRequest swap = new ShiftSwapRequest();
        swap.setRequesterEmployeeId(karim);
        swap.setTargetEmployeeId(sara);
        swap.setRequesterAssignment(shiftAssignmentRepository.save(oneDay(night, karim)));
        swap.setTargetAssignment(shiftAssignmentRepository.save(oneDay(night, sara)));
        swap.setReason("Birthday of my daughter");
        shiftSwapRequestRepository.save(swap);
    }

    private static WorkSchedule officeHours() {
        WorkScheduleDay friday = new WorkScheduleDay();
        friday.setDayOfWeek(DayOfWeek.FRIDAY);

        WorkSchedule schedule = new WorkSchedule();
        schedule.setName("Office hours");
        schedule.setTimezone(CAIRO);
        schedule.setDays(List.of(workingDay(DayOfWeek.SUNDAY, 9, 17), friday));
        return schedule;
    }

    private static WorkScheduleDay workingDay(DayOfWeek dayOfWeek, int from, int to) {
        WorkScheduleDay day = new WorkScheduleDay();
        day.setDayOfWeek(dayOfWeek);
        day.setWorkingDay(true);
        day.setStartTime(LocalTime.of(from, 0));
        day.setEndTime(LocalTime.of(to, 0));
        return day;
    }

    private WorkScheduleAssignment follows(WorkSchedule schedule, LocalDate from) {
        WorkScheduleAssignment assignment = new WorkScheduleAssignment();
        assignment.setSchedule(schedule);
        assignment.setEmployeeId(karim);
        assignment.setEffectiveFrom(from);
        return assignment;
    }

    private Shift shift(String name, int from, int to) {
        ShiftDay sunday = new ShiftDay();
        sunday.setDayOfWeek(DayOfWeek.SUNDAY);
        sunday.setWorkingDay(true);
        sunday.setStartTime(LocalTime.of(from, 0));
        sunday.setEndTime(LocalTime.of(to, 0));
        sunday.setCrossesMidnight(to <= from);

        ShiftBreak meal = new ShiftBreak();
        meal.setName("Meal");
        meal.setStartTime(LocalTime.of(from, 0).plusHours(4));
        meal.setEndTime(LocalTime.of(from, 0).plusHours(4).plusMinutes(30));
        meal.setPaid(true);

        Shift shift = new Shift();
        shift.setName(name);
        shift.setStartTime(LocalTime.of(from, 0));
        shift.setEndTime(LocalTime.of(to, 0));
        shift.setCrossesMidnight(to <= from);
        shift.setTimezone(CAIRO);
        shift.setDays(List.of(sunday));
        shift.setBreaks(List.of(meal));
        return shiftRepository.save(shift);
    }

    private static ShiftAssignment oneDay(Shift shift, UUID employee) {
        ShiftAssignment assignment = new ShiftAssignment();
        assignment.setShift(shift);
        assignment.setEmployeeId(employee);
        assignment.setShiftDate(JANUARY_20);
        assignment.setEffectiveFrom(JANUARY_20);
        return assignment;
    }

    private static ShiftRotationPattern dayOfTheRound(int number, Shift shift) {
        ShiftRotationPattern day = new ShiftRotationPattern();
        day.setCycleDay(number);
        day.setShift(shift);
        day.setDayOff(shift == null);
        return day;
    }

    private static void logInTo(UUID company) {
        Jwt token = Jwt.withTokenValue("stub").header("alg", "none")
                .subject(UUID.randomUUID().toString()).claim("tenant_id", company.toString()).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token, List.of()));
    }
}
