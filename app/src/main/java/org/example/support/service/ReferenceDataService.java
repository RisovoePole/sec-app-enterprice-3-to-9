package org.example.support.service;

import org.example.support.domain.entity.*;
import org.example.support.domain.enums.AgentStatus;
import org.example.support.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferenceDataService {
    private final CustomerRepository customerRepository;
    private final SupportAgentRepository agentRepository;
    private final TicketCategoryRepository categoryRepository;

    public ReferenceDataService(CustomerRepository customerRepository, SupportAgentRepository agentRepository, TicketCategoryRepository categoryRepository) {
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CustomerEntity createCustomer(String name, String email) { return customerRepository.save(new CustomerEntity(name, email)); }
    @Transactional
    public SupportAgentEntity createAgent(String name, String email, boolean active) { return agentRepository.save(new SupportAgentEntity(name, email, active ? AgentStatus.ACTIVE : AgentStatus.INACTIVE)); }
    @Transactional
    public TicketCategoryEntity createCategory(String name) { return categoryRepository.save(new TicketCategoryEntity(name)); }

    @Transactional(readOnly = true) public java.util.List<CustomerEntity> customers() { return customerRepository.findAll(); }
    @Transactional(readOnly = true) public java.util.List<SupportAgentEntity> agents() { return agentRepository.findAll(); }
    @Transactional(readOnly = true) public CustomerEntity getCustomer(Long id) { return customerRepository.findById(id).orElseThrow(() -> new org.example.support.exception.NotFoundException("Customer not found")); }
    @Transactional(readOnly = true) public SupportAgentEntity getAgent(Long id) { return agentRepository.findById(id).orElseThrow(() -> new org.example.support.exception.NotFoundException("Agent not found")); }
}
