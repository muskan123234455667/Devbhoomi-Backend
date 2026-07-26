package net.codejava.repository;

import net.codejava.entity.FAQ;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FAQRepository extends JpaRepository<FAQ, Long> {

    List<FAQ> findAllByProduct_Id(Long productId);

    void deleteAllByProduct_Id(Long productId);
}
