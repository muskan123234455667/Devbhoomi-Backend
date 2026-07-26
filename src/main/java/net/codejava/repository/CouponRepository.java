package net.codejava.repository;

import net.codejava.entity.Coupon;
import net.codejava.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    boolean existsByCode(String code);
    Optional<Coupon> findByCode(String code);
    List<Coupon> findAllByVendor(Vendor vendor);
}
