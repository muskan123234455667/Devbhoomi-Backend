package net.codejava.repository;

import net.codejava.entity.Vendor;
import net.codejava.entity.User;
import net.codejava.enums.VendorStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
    Optional<Vendor> findByUser(User user);
    Optional<Vendor> findByUserId(Long userId);
    List<Vendor> findByStatus(VendorStatus status);
    boolean existsByUser(User user);
}
