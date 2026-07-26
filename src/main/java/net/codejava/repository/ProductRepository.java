package net.codejava.repository;

import net.codejava.entity.Product;
import net.codejava.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByActiveTrue();
    List<Product> findAllByNameContainingAndActiveTrue(String title);
    List<Product> findTop4ByCategory_IdAndIdNotAndActiveTrue(Long categoryId, Long productId);
    List<Product> findAllByVendorAndActiveTrue(Vendor vendor);
    Optional<Product> findByIdAndActiveTrue(Long id);
}
