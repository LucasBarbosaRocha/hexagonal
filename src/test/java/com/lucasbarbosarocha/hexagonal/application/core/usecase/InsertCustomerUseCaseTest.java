package com.lucasbarbosarocha.hexagonal.application.core.usecase;

import com.lucasbarbosarocha.hexagonal.application.core.domain.Address;
import com.lucasbarbosarocha.hexagonal.application.core.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The core runs with plain Java fakes: no Spring, database or broker. */
class InsertCustomerUseCaseTest {

    @Test
    void savesCustomerWithAddressAndSendsCpfForValidation() {
        var address = new Address("Rua Exemplo");
        List<Customer> saved = new ArrayList<>();
        List<String> sentCpfs = new ArrayList<>();
        var useCase = new InsertCustomerUseCase(zipCode -> address, saved::add, sentCpfs::add);

        var customer = new Customer();
        customer.setCpf("00000000000");
        useCase.insert(customer, "79000000");

        assertEquals(List.of(customer), saved);
        assertSame(address, saved.get(0).getAddress());
        assertFalse(saved.get(0).getIsValidCpf());
        assertEquals(List.of("00000000000"), sentCpfs);
    }
}
