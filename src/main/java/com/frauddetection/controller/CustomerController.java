package com.frauddetection.controller;

import com.frauddetection.dto.CustomerDTO;
import com.frauddetection.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API Controller for customer operations.
 * Provides endpoints for creating and retrieving customers.
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Create a new customer.
     * 
     * @param customerDTO Customer data with name, email, phone
     * @return Created customer with auto-generated customerId
     */
    @PostMapping
    public ResponseEntity<CustomerDTO> createCustomer(@RequestBody CustomerDTO customerDTO) {
        log.info("Creating customer: {}", customerDTO.getName());
        CustomerDTO customer = customerService.createCustomer(customerDTO);
        
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    /**
     * Get customer by customer ID string.
     * 
     * @param customerId The customer ID
     * @return Customer details
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable String customerId) {
        log.info("Retrieving customer: {}", customerId);
        CustomerDTO customer = customerService.getCustomerByCustomerId(customerId);
        
        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

}
