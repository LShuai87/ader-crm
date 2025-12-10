package com.ader.crm.customer.interfaces.web;

import com.ader.crm.common.api.Result;
import com.ader.crm.customer.domain.entity.Customer;
import com.ader.crm.customer.application.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "APIs for managing customers")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Create a new customer")
    public Result<Customer> createCustomer(@Valid @RequestBody Customer customer) {
        return Result.success(customerService.createCustomer(customer));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        return Result.success(customerService.getCustomerById(id));
    }

    @GetMapping
    @Operation(summary = "Get all customers")
    public Result<List<Customer>> getAllCustomers() {
        return Result.success(customerService.getAllCustomers());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update customer")
    public Result<Customer> updateCustomer(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        return Result.success(customerService.updateCustomer(id, customer));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete customer")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return Result.success();
    }
}
