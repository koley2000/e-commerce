package com.pravat.e_commerce.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.AddressResponse;
import com.pravat.e_commerce.model.Address;
import com.pravat.e_commerce.service.AddressService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    
    private final AddressService addressService;

    @GetMapping("/getall")
    public ResponseEntity<List<AddressResponse>> address() {
       try {
           List<AddressResponse> address = addressService.getAllAddresses();
           return ResponseEntity.ok(address);
       } catch (ResponseStatusException e) {
           throw e;
       } catch (Exception e) {
           throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch addresses");
       }
    }
    
    @GetMapping("/getbyid")
    public ResponseEntity<AddressResponse> getAddressById(@RequestParam("id") String id) {
        try {
            AddressResponse address = addressService.getAddressById(UUID.fromString(id));
            return ResponseEntity.ok(address);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid address id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch address");
        }
    }

    @PostMapping("/add")
    public ResponseEntity<AddressResponse> saveAddress(@Valid @RequestBody Address address) {
        try {
            AddressResponse savedAddress = addressService.saveAddress(address);
            return ResponseEntity.ok(savedAddress);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save address");
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteAddress(@RequestParam("id") String id) {
        try {
            Boolean result = addressService.deleteAddress(UUID.fromString(id));
            if (result) {
                return ResponseEntity.ok("Address deleted successfully");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete address");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid address id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete address");
        }
    }

    @PutMapping("/update")
    public ResponseEntity<AddressResponse> updateAddress(@Valid @RequestBody Address address, @RequestParam("id") String id) {
        try {
            AddressResponse addressResponse = addressService.updateAddress(address, UUID.fromString(id));
            return ResponseEntity.ok(addressResponse);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid address id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update address");
        }
    }
    
}
