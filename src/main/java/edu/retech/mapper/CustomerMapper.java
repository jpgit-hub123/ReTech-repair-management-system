package edu.retech.mapper;

import edu.retech.model.Customer;
import edu.retech.model.dto.CustomerDTO;

public class CustomerMapper {

    private CustomerMapper(){
    }

    // DTO -> Model (New Customer)
    public static Customer toModelForSave(CustomerDTO customerDTO) {

        if (customerDTO == null) {
            return null;
        }

        return new Customer(
                customerDTO.getFullName(),
                customerDTO.getPhoneNumber(),
                customerDTO.getEmail(),
                customerDTO.getAddress()
        );
    }

    // DTO -> Model (Existing Customer)
    public static Customer toModelForUpdate(CustomerDTO customerDTO) {

        if (customerDTO == null) {
            return null;
        }

        return new Customer(
                customerDTO.getId(),
                customerDTO.getFullName(),
                customerDTO.getPhoneNumber(),
                customerDTO.getEmail(),
                customerDTO.getAddress()
        );
    }

    // Model -> DTO
    public static CustomerDTO toDTO(Customer customer) {

        if (customer == null) {
            return null;
        }

        return new CustomerDTO(
                customer.getCustomerId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress(),
                customer.isActive(),
                customer.getCreatedAt()
        );

    }
}
