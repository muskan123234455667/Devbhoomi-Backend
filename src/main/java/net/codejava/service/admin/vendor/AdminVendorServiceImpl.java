package net.codejava.service.admin.vendor;

import lombok.RequiredArgsConstructor;
import net.codejava.dto.VendorDto;
import net.codejava.entity.User;
import net.codejava.entity.Vendor;
import net.codejava.enums.UserRole;
import net.codejava.enums.VendorStatus;
import net.codejava.repository.UserRepository;
import net.codejava.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminVendorServiceImpl implements AdminVendorService {

    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;

    @Override
    public List<VendorDto> getAllVendors() {
        return vendorRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<VendorDto> getVendorsByStatus(String status) {
        VendorStatus vendorStatus = VendorStatus.valueOf(status.toUpperCase());
        return vendorRepository.findByStatus(vendorStatus).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public VendorDto approveVendor(Long vendorId) {
        Vendor vendor = getVendor(vendorId);
        vendor.setStatus(VendorStatus.APPROVED);
        vendor.setApprovedAt(LocalDateTime.now());

        // Upgrade user role to VENDOR
        User user = vendor.getUser();
        user.setRole(UserRole.VENDOR);
        userRepository.save(user);

        return toDto(vendorRepository.save(vendor));
    }

    @Override
    public VendorDto rejectVendor(Long vendorId) {
        Vendor vendor = getVendor(vendorId);
        vendor.setStatus(VendorStatus.REJECTED);
        vendor.setApprovedAt(null);
        return toDto(vendorRepository.save(vendor));
    }

    @Override
    public VendorDto suspendVendor(Long vendorId) {
        Vendor vendor = getVendor(vendorId);
        vendor.setStatus(VendorStatus.SUSPENDED);
        return toDto(vendorRepository.save(vendor));
    }

    @Override
    public void deleteVendor(Long vendorId) {
        vendorRepository.deleteById(vendorId);
    }

    private Vendor getVendor(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + id));
    }

    private VendorDto toDto(Vendor vendor) {
        VendorDto dto = new VendorDto();
        dto.setId(vendor.getId());
        dto.setUserId(vendor.getUser().getId());
        dto.setUserEmail(vendor.getUser().getEmail());
        dto.setBusinessName(vendor.getBusinessName());
        dto.setPhone(vendor.getPhone());
        dto.setAddress(vendor.getAddress());
        dto.setGstin(vendor.getGstin());
        dto.setStatus(vendor.getStatus());
        dto.setCreatedAt(vendor.getCreatedAt());
        dto.setApprovedAt(vendor.getApprovedAt());
        return dto;
    }
}
