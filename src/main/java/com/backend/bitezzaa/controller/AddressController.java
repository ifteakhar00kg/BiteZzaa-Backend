package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.entity.Address;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.repository.AddressRepository;
import com.backend.bitezzaa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getUserAddresses(@AuthenticationPrincipal String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Map<String, Object>> addresses = addressRepository.findByUser(user)
                .stream()
                .map(addr -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", addr.getId() != null ? addr.getId().toString() : "");
                    map.put("addressLine", addr.getAddressLine() != null ? addr.getAddressLine() : "");
                    map.put("city", addr.getCity() != null ? addr.getCity() : "");
                    map.put("phone", addr.getPhone() != null ? addr.getPhone() : "");
                    map.put("label", addr.getLabel() != null ? addr.getLabel() : "Home");
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(addresses);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addAddress(@AuthenticationPrincipal String email,
                                                          @RequestBody Map<String, String> request) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = Address.builder()
                .user(user)
                .addressLine(request.get("addressLine"))
                .city(request.get("city"))
                .phone(request.get("phone"))
                .label(request.getOrDefault("label", "Home"))
                .recipientName(request.getOrDefault("recipientName", user.getFullName()))
                .isDefault(false)
                .build();

        address = addressRepository.save(address);

        Map<String, Object> response = new HashMap<>();
        response.put("id", address.getId() != null ? address.getId().toString() : "");
        response.put("addressLine", address.getAddressLine());
        response.put("city", address.getCity());
        response.put("phone", address.getPhone());
        response.put("label", address.getLabel());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable UUID id) {
        addressRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}