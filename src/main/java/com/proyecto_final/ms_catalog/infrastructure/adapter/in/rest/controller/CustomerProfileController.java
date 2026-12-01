package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.*;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateCustomerProfileRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.UpdateCustomerProfileRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.CustomerProfileResponseDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper.CustomerProfileRestMapper;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customer-profiles")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CreateCustomerProfileUseCase createCustomerProfileUseCase;
    private final FindAllCustomerProfilesUseCase findAllCustomerProfilesUseCase;
    private final FindCustomerProfileByIdUseCase findCustomerProfileByIdUseCase;
    private final UpdateCustomerProfileUseCase updateCustomerProfileUseCase;
    private final DeleteCustomerProfileUseCase deleteCustomerProfileUseCase;
    private final CustomerProfileRestMapper customerProfileRestMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<CustomerProfileResponseDto> create(@Valid @RequestBody CreateCustomerProfileRequestDto request) {
        return createCustomerProfileUseCase.create(customerProfileRestMapper.toCreateDto(request))
                .map(customerProfileRestMapper::toResponse);
    }

    @GetMapping
    public Flowable<CustomerProfileResponseDto> findAll() {
        return findAllCustomerProfilesUseCase.findAll()
                .map(customerProfileRestMapper::toResponse);
    }

    @GetMapping("/{profileId}")
    public Single<CustomerProfileResponseDto> findById(@PathVariable("profileId") String profileId) {
        return findCustomerProfileByIdUseCase.findById(profileId)
                .map(customerProfileRestMapper::toResponse);
    }

    @PutMapping("/{profileId}")
    public Single<CustomerProfileResponseDto> update(
            @PathVariable("profileId") String profileId,
            @Valid @RequestBody UpdateCustomerProfileRequestDto request
    ) {
        return updateCustomerProfileUseCase.update(customerProfileRestMapper.toUpdateDto(profileId, request))
                .map(customerProfileRestMapper::toResponse);
    }

    @DeleteMapping("/{profileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Completable delete(@PathVariable("profileId") String profileId) {
        return deleteCustomerProfileUseCase.delete(profileId);
    }
}