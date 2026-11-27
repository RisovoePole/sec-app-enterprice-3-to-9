package org.example.support.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.example.support.dto.request.CreateCustomerRequest;
import org.example.support.dto.response.CustomerResponse;
import org.example.support.mapper.DtoMapper;
import org.example.support.service.ReferenceDataService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final ReferenceDataService refService;
    public CustomerController(ReferenceDataService refService) { this.refService = refService; }

    @GetMapping
    public List<CustomerResponse> list() { return refService.customers().stream().map(DtoMapper::toResponse).toList(); }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) { return DtoMapper.toResponse(refService.getCustomer(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest request) {
        return DtoMapper.toResponse(refService.createCustomer(request.name(), request.email()));
    }
}
