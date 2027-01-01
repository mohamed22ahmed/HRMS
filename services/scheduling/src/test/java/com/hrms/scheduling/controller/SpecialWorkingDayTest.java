package com.hrms.scheduling.controller;

import com.hrms.scheduling.ApiTest;
import com.hrms.scheduling.entity.OutboxEvent;
import com.hrms.scheduling.enums.EventType;
import com.hrms.scheduling.repository.OutboxEventRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SpecialWorkingDayTest extends ApiTest {
    private static final String URL = "/api/v1/special-working-days";

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void createOneAndReadItAgain() throws Exception {
        String id = createDay("2027-01-16", "Stock count");

        mockMvc.perform(get(URL + "/" + id).with(hr(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Special working day retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.tenant_id").value(company.toString()))
                .andExpect(jsonPath("$.data.date").value("2027-01-16"))
                .andExpect(jsonPath("$.data.name").value("Stock count"))
                .andExpect(jsonPath("$.data.start_time").value("10:00"))
                .andExpect(jsonPath("$.data.end_time").value("14:00"))
                .andExpect(jsonPath("$.data.created_by").value("00000000-0000-7000-8000-0000000000aa"))
                .andExpect(jsonPath("$.data.created_at").isNotEmpty());
    }

    @Test
    void changeOne() throws Exception {
        String id = createDay("2027-01-16", "Stock count");

        mockMvc.perform(put(URL + "/" + id).with(hr(company)).contentType(MediaType.APPLICATION_JSON)
                        .content(day("2027-01-23", "Stock count", "09:00", "15:30")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").value("2027-01-23"))
                .andExpect(jsonPath("$.data.end_time").value("15:30"));
        // The same date again is fine, because it's the same special working day.
        mockMvc.perform(put(URL + "/" + id).with(hr(company)).contentType(MediaType.APPLICATION_JSON)
                        .content(day("2027-01-23", "Big stock count", "09:00", "15:30")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Big stock count"));
    }

    @Test
    void deleteOne() throws Exception {
        String id = createDay("2027-01-16", "Stock count");

        mockMvc.perform(delete(URL + "/" + id).with(hr(company))).andExpect(status().isOk());

        mockMvc.perform(get(URL + "/" + id).with(hr(company)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Special working day not found"));
    }

    @Test
    void anotherCompanyCannotSeeChangeOrDeleteIt() throws Exception {
        String id = createDay("2027-01-16", "Only for us");

        mockMvc.perform(get(URL).with(hr(otherCompany)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.total_elements").value(0));
        mockMvc.perform(get(URL + "/" + id).with(hr(otherCompany))).andExpect(status().isNotFound());
        mockMvc.perform(put(URL + "/" + id).with(hr(otherCompany)).contentType(MediaType.APPLICATION_JSON)
                .content(day("2027-01-17", "Now it's ours", "10:00", "14:00"))).andExpect(status().isNotFound());
        mockMvc.perform(delete(URL + "/" + id).with(hr(otherCompany))).andExpect(status().isNotFound());

        mockMvc.perform(get(URL + "/" + id).with(hr(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Only for us"));
    }

    @Test
    void theCompanyInTheRequestDoesNotCount() throws Exception {
        save("""
                {"tenantId": "%s", "date": "2027-01-16", "name": "Stock count", "startTime": "10:00", "endTime": "14:00"}
                """.formatted(otherCompany))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.tenant_id").value(company.toString()));
    }

    @Test
    void aCompanyHasOnlyOneForEachDate() throws Exception {
        createDay("2027-01-16", "Stock count");
        String other = createDay("2027-01-23", "Open house");

        save(day("2027-01-16", "Training", "09:00", "12:00"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("There is already a special working day on this date"));
        mockMvc.perform(put(URL + "/" + other).with(hr(company)).contentType(MediaType.APPLICATION_JSON)
                .content(day("2027-01-16", "Open house", "10:00", "14:00"))).andExpect(status().isConflict());
        // Another company may work on the same date.
        mockMvc.perform(post(URL).with(hr(otherCompany)).contentType(MediaType.APPLICATION_JSON)
                .content(day("2027-01-16", "Training", "09:00", "12:00"))).andExpect(status().isCreated());
    }

    @Test
    void theEndMustBeAfterTheStart() throws Exception {
        for (String end : List.of("08:59", "09:00")) {
            save(day("2027-01-16", "Stock count", "09:00", end))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("The end time must be after the start time"));
        }
    }

    @Test
    void theAnswerSaysWhatIsMissing() throws Exception {
        save("{\"name\": \" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation errors"))
                .andExpect(jsonPath("$.errors.date").isNotEmpty())
                .andExpect(jsonPath("$.errors.name").isNotEmpty())
                .andExpect(jsonPath("$.errors.startTime").isNotEmpty())
                .andExpect(jsonPath("$.errors.endTime").isNotEmpty());
    }

    @Test
    void longListsComeInPages() throws Exception {
        for (int day = 5; day >= 1; day--) {
            createDay("2027-02-0" + day, "Day " + day);
        }

        mockMvc.perform(get(URL + "?page=1&size=2").with(hr(company)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Day 3"))
                .andExpect(jsonPath("$.page.number").value(1))
                .andExpect(jsonPath("$.page.size").value(2))
                .andExpect(jsonPath("$.page.total_elements").value(5))
                .andExpect(jsonPath("$.page.total_pages").value(3));
    }

    @Test
    void everythingNeedsItsPermission() throws Exception {
        String id = createDay("2027-01-16", "Stock count");
        UUID karim = UUID.randomUUID();
        String body = day("2027-01-16", "Stock count", "10:00", "14:00");

        mockMvc.perform(get(URL).with(employee(company, karim))).andExpect(status().isForbidden());
        mockMvc.perform(get(URL).with(employee(company, karim, "SCHEDULE_READ"))).andExpect(status().isOk());
        mockMvc.perform(get(URL + "/" + id).with(employee(company, karim))).andExpect(status().isForbidden());
        mockMvc.perform(post(URL).with(employee(company, karim, "SCHEDULE_READ"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mockMvc.perform(put(URL + "/" + id).with(employee(company, karim, "SCHEDULE_READ", "SCHEDULE_CREATE"))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mockMvc.perform(delete(URL + "/" + id).with(employee(company, karim, "SCHEDULE_READ", "SCHEDULE_UPDATE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void theMessageForTheOtherServicesIsSavedWithIt() throws Exception {
        String id = createDay("2027-01-16", "Stock count");
        save(day("2027-01-16", "The same date again", "09:00", "12:00")).andExpect(status().isConflict());

        List<OutboxEvent> messages = outboxEventRepository.findAll().stream()
                .filter(message -> message.getTenantId().equals(company)).toList();

        assertThat(messages).hasSize(1); // only for the one that was really saved
        assertThat(messages.getFirst().getEventType()).isEqualTo(EventType.SPECIAL_WORKING_DAY_CREATED);
        assertThat(messages.getFirst().getEntityId()).hasToString(id);
        assertThat(messages.getFirst().getOccurredAt()).isNotNull();
        assertThat(messages.getFirst().getSentAt()).isNull();
    }

    private String createDay(String date, String name) throws Exception {
        String answer = save(day(date, name, "10:00", "14:00"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(answer, "$.data.id");
    }

    private ResultActions save(String json) throws Exception {
        return mockMvc.perform(post(URL).with(hr(company)).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String day(String date, String name, String start, String end) {
        return """
                {"date": "%s", "name": "%s", "startTime": "%s", "endTime": "%s"}
                """.formatted(date, name, start, end);
    }
}
