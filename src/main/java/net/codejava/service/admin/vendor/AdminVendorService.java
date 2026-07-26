package net.codejava.service.admin.vendor;

import net.codejava.dto.VendorDto;
import java.util.List;

public interface AdminVendorService {
    List<VendorDto> getAllVendors();
    List<VendorDto> getVendorsByStatus(String status);
    VendorDto approveVendor(Long vendorId);
    VendorDto rejectVendor(Long vendorId);
    VendorDto suspendVendor(Long vendorId);
    void deleteVendor(Long vendorId);
}
