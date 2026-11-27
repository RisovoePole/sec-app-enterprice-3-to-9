package org.example.support.config;

import org.example.support.domain.entity.*;
import org.example.support.domain.enums.AgentStatus;
import org.example.support.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class DemoDataConfig {
    @Bean
    CommandLineRunner seedData(CustomerRepository customers, SupportAgentRepository agents, TicketCategoryRepository categories) {
        return args -> {
            if (customers.count() == 0) customers.save(new CustomerEntity("Demo Customer", "demo.customer@example.com"));
            if (agents.count() == 0) agents.save(new SupportAgentEntity("Demo Agent", "demo.agent@support.local", AgentStatus.ACTIVE));
            if (categories.count() == 0) categories.save(new TicketCategoryEntity("General"));
        };
    }
}
