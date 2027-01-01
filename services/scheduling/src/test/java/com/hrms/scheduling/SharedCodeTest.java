package com.hrms.scheduling;

import com.hrms.scheduling.entity.WorkSchedule;
import com.hrms.scheduling.entity.WorkScheduleAssignment;
import com.hrms.scheduling.exception.BadRequestException;
import com.hrms.scheduling.exception.ConflictException;
import com.hrms.scheduling.exception.EmployeeServiceException;
import com.hrms.scheduling.exception.ResourceNotFoundException;
import com.hrms.scheduling.repository.WorkScheduleAssignmentRepository;
import com.hrms.scheduling.repository.WorkScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasLength;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SharedCodeTest.BrokenController.class)
@ExtendWith(OutputCaptureExtension.class)
class SharedCodeTest extends ApiTest {

    @ParameterizedTest
    @CsvSource({
            "400, The end date is before the start date",
            "404, Holiday not found",
            "409, The calendar is assigned",
            "503, Employee service is not available. Try again later.",
            "500, An unexpected error occurred"
    })
    void everyErrorLooksTheSame(int code, String message) throws Exception {
        mockMvc.perform(get("/broken/" + code).with(hr(company)))
                .andExpect(status().is(code))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void anUnknownUrlLooksTheSameToo() throws Exception {
        mockMvc.perform(get("/api/v1/nothing-here").with(hr(company)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void sortingByAnUnknownFieldIsABadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/special-working-days?sort=nothing").with(hr(company)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("You can't sort by nothing"));
    }

    // The database checks some rules at the end of the transaction. For the caller, that's a conflict like the others.
    @Test
    void aRuleThatIsCheckedAtTheEndIsAConflictToo() throws Exception {
        mockMvc.perform(post("/broken/two-schedules-at-the-same-time").with(hr(company)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("The data conflicts with an existing record"));
    }

    // The gateway sends an id with every request. It's in our log and in our answer too.
    @Test
    void theRequestKeepsItsId(CapturedOutput log) throws Exception {
        mockMvc.perform(get("/broken/500").with(hr(company)).header("X-Correlation-Id", "from-the-gateway"))
                .andExpect(header().string("X-Correlation-Id", "from-the-gateway"));

        assertThat(log).contains("[from-the-gateway]").contains("only the log may show this");
    }

    @Test
    void aRequestWithoutAGoodIdGetsANewOne() throws Exception {
        mockMvc.perform(get("/broken/500")) // not logged in, and it still has one
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Correlation-Id", hasLength(36)));

        mockMvc.perform(get("/broken/500").header("X-Correlation-Id", "1\nERROR this line in the log is a lie"))
                .andExpect(header().string("X-Correlation-Id", hasLength(36)));
    }

    @RestController
    static class BrokenController {
        @Autowired
        private WorkScheduleRepository workScheduleRepository;
        @Autowired
        private WorkScheduleAssignmentRepository workScheduleAssignmentRepository;

        @PostMapping("/broken/two-schedules-at-the-same-time")
        @Transactional
        public void overlap() {
            WorkSchedule schedule = new WorkSchedule();
            schedule.setName("Office hours");
            schedule.setTimezone(ZoneId.of("Africa/Cairo"));
            workScheduleRepository.save(schedule);

            UUID karim = UUID.randomUUID();
            for (int i = 0; i < 2; i++) {
                WorkScheduleAssignment assignment = new WorkScheduleAssignment();
                assignment.setSchedule(schedule);
                assignment.setEmployeeId(karim);
                assignment.setEffectiveFrom(LocalDate.of(2027, 1, 1));
                workScheduleAssignmentRepository.save(assignment);
            }
        }

        @GetMapping("/broken/{code}")
        public void fail(@PathVariable int code) {
            throw switch (code) {
                case 400 -> new BadRequestException("The end date is before the start date");
                case 404 -> new ResourceNotFoundException("Holiday not found");
                case 409 -> new ConflictException("The calendar is assigned");
                case 503 -> new EmployeeServiceException("Employee service is not available. Try again later.", null);
                default -> new IllegalStateException("only the log may show this");
            };
        }
    }
}
