package com.lucasbarbosarocha.hexagonal.adapters;

import com.lucasbarbosarocha.hexagonal.adapters.in.consumer.mapper.CustomerMessageMapper;
import com.lucasbarbosarocha.hexagonal.adapters.in.consumer.message.CustomerMessage;
import com.lucasbarbosarocha.hexagonal.adapters.in.controller.mapper.CustomerMapper;
import com.lucasbarbosarocha.hexagonal.adapters.out.repository.mapper.CustomerEntityMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerMappersTest {

    @Test
    void keepsCpfValidationResultFromKafkaMessageToDatabaseAndResponse() {
        var message = new CustomerMessage("1", "Ana", "79000000", "00000000000", true);
        var entityMapper = Mappers.getMapper(CustomerEntityMapper.class);

        var customer = Mappers.getMapper(CustomerMessageMapper.class).toCustomer(message);
        var entity = entityMapper.toCustomerEntity(customer);
        var response = Mappers.getMapper(CustomerMapper.class).toCustomerResponse(entityMapper.toCustomer(entity));

        assertTrue(customer.getIsValidCpf());
        assertTrue(entity.getIsValidCpf());
        assertTrue(response.getIsValidCpf());
    }
}
