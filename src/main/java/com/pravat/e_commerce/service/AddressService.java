package com.pravat.e_commerce.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.AddressResponse;
import com.pravat.e_commerce.model.Address;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.AddressRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AddressService {

    private UUID getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        return user.getId();
    }
    
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional
    public AddressResponse saveAddress(Address address) {
        User user = userRepository.findById(getUser())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        address.setUser(user);

        Address saved = addressRepository.save(address);
        return AddressResponse.builder()
                .id(saved.getId())
                .street(saved.getStreet())
                .city(saved.getCity())
                .state(saved.getState())
                .zipCode(saved.getZipCode())
                .country(saved.getCountry())
                .userId(saved.getUser().getId())
                .build();
    }   

    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses() {
        return addressRepository.findAll().stream()
                .filter(address -> address.getUser().getId().equals(getUser()))
                .map(address -> AddressResponse.builder()
                        .id(address.getId())
                        .street(address.getStreet())
                        .city(address.getCity())
                        .state(address.getState())
                        .zipCode(address.getZipCode())
                        .country(address.getCountry())
                        .userId(address.getUser().getId())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddressById(UUID id) {
        return addressRepository.findById(id)
                .filter(address -> address.getUser().getId().equals(getUser()))
                .map(address -> AddressResponse.builder()
                        .id(address.getId())
                        .street(address.getStreet())
                        .city(address.getCity())
                        .state(address.getState())
                        .zipCode(address.getZipCode())
                        .country(address.getCountry())
                        .userId(address.getUser().getId())
                        .build())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
    }

    @Transactional
    public AddressResponse updateAddress(Address address, UUID id) {
        User currentUser = userRepository.findById(getUser())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        Address existingAddress = addressRepository.findByIdAndUserId(id, currentUser.getId());
        if (existingAddress == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found");
        }

        existingAddress.setStreet(address.getStreet());
        existingAddress.setCity(address.getCity());
        existingAddress.setState(address.getState());
        existingAddress.setZipCode(address.getZipCode());
        existingAddress.setCountry(address.getCountry());
        existingAddress.setUser(currentUser);

       addressRepository.save(existingAddress);
       AddressResponse response = getAddressById(id);
       return response;
    }   

    @Transactional
    public Boolean deleteAddress(UUID id) {
        if (!addressRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found");
        }
        addressRepository.deleteById(id);
        return true;
    }
}
