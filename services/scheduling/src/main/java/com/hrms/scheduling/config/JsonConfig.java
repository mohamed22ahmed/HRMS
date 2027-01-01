package com.hrms.scheduling.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;

@Configuration
public class JsonConfig {

    // Times look like 09:00, in the requests and in the answers.
    @Bean
    JsonMapperBuilderCustomizer hoursAndMinutes() {
        return json -> json.withConfigOverride(LocalTime.class, time ->
                time.setFormat(JsonFormat.Value.forPattern("HH:mm")));
    }
}
