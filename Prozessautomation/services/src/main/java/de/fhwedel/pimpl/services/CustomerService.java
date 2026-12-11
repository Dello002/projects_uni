package de.fhwedel.pimpl.services;

import de.fhwedel.pimpl.model.Address;
import de.fhwedel.pimpl.model.Customer;
import de.fhwedel.pimpl.repos.AddressRepo;
import de.fhwedel.pimpl.repos.CustomerRepo;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${spring.data.rest.basePath}/customers")
public class CustomerService {

    private CustomerRepo cust_repo;
    private AddressRepo addr_repo;

    public CustomerService(CustomerRepo cust_repo, AddressRepo addr_repo) {
        this.cust_repo = cust_repo;
        this.addr_repo = addr_repo;
    }

    public static class NoFreeAddressesLeft extends RuntimeException {}

    @ExceptionHandler({NoFreeAddressesLeft.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleNoAddressSlotsLeft(Exception exc) {
        return exc.toString();
    }

    public static class CustomerNotFound extends RuntimeException {}

    @ExceptionHandler({CustomerNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleCustomerNotFound(Exception exc) {
        return exc.toString();
    }

    @Transactional
    @PostMapping("/{cust_id}/addaddress")
    public Address addAddress(@PathVariable Integer cust_id, @Valid @RequestBody Address addr) { // @RequestParam
        Customer customer = cust_repo.findById(cust_id)
                                     .orElseThrow(CustomerNotFound::new);
        if (customer.getFreeaddr() > 0) {
            addr_repo.save(addr);
            customer.setFreeaddr(customer.getFreeaddr() - 1);
            customer.addAddress(addr);
            cust_repo.save(customer);
            return addr;
        } else {
            throw new NoFreeAddressesLeft();
        }
    }

}
