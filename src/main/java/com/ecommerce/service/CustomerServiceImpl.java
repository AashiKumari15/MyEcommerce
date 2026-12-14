package com.ecommerce.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.model.Customer;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @Override
    public void saveCustomer(Customer customer) {
        InputChecks.validate(customer);
        customerDAO.saveCustomer(customer);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    @Override
    public Customer getCustomerById(int id) {
        Customer result = customerDAO.getCustomerById(id);
        if (result == null) throw new com.ecommerce.dao.MissingRecordException();
        return result;
    }

    @Override
    public void updateCustomer(Customer customer) {
        InputChecks.validate(customer);
        customerDAO.updateCustomer(customer);
    }

    @Override
    public void deleteCustomer(int id) {
        customerDAO.deleteCustomer(id);
    }

@Override
public List<Customer> searchCustomers(Integer id, String email, String phone) {
    return customerDAO.searchCustomers(id, email, phone);
}

}