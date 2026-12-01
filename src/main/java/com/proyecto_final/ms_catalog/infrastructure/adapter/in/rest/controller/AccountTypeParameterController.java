package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_catalog.application.port.in.use_cases.*;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.CreateAccountTypeParameterRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.request.UpdateAccountTypeParameterRequestDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response.AccountTypeParameterResponseDto;
import com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.mapper.AccountTypeParameterRestMapper;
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
@RequestMapping("/account-type-parameters")
@RequiredArgsConstructor
public class AccountTypeParameterController {

    private final CreateAccountTypeParameterUseCase createAccountTypeParameterUseCase;
    private final FindAllAccountTypeParametersUseCase findAllAccountTypeParametersUseCase;
    private final FindAccountTypeParameterByIdUseCase findAccountTypeParameterByIdUseCase;
    private final UpdateAccountTypeParameterUseCase updateAccountTypeParameterUseCase;
    private final DeleteAccountTypeParameterUseCase deleteAccountTypeParameterUseCase;
    private final AccountTypeParameterRestMapper accountTypeParameterRestMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Single<AccountTypeParameterResponseDto> create(
            @Valid @RequestBody CreateAccountTypeParameterRequestDto request) {
        return createAccountTypeParameterUseCase.create(accountTypeParameterRestMapper.toCreateDto(request))
                .map(accountTypeParameterRestMapper::toResponse);
    }

    @GetMapping
    public Flowable<AccountTypeParameterResponseDto> findAll() {
        return findAllAccountTypeParametersUseCase.findAll()
                .map(accountTypeParameterRestMapper::toResponse);
    }

    @GetMapping("/{parameterId}")
    public Single<AccountTypeParameterResponseDto> findById(@PathVariable("parameterId") String parameterId) {
        return findAccountTypeParameterByIdUseCase.findById(parameterId)
                .map(accountTypeParameterRestMapper::toResponse);
    }

    @PutMapping("/{parameterId}")
    public Single<AccountTypeParameterResponseDto> update(
            @PathVariable("parameterId") String parameterId,
            @Valid @RequestBody UpdateAccountTypeParameterRequestDto request
    ) {
        return updateAccountTypeParameterUseCase
                .update(accountTypeParameterRestMapper.toUpdateDto(parameterId, request))
                .map(accountTypeParameterRestMapper::toResponse);
    }

    @DeleteMapping("/{parameterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Completable delete(@PathVariable("parameterId") String parameterId) {
        return deleteAccountTypeParameterUseCase.delete(parameterId);
    }
}
