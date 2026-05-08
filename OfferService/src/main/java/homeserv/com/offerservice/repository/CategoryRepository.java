package homeserv.com.offerservice.repository;

import homeserv.com.offerservice.domain.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndActiveTrue(String name);
    List<Category> findByActiveTrueOrderByNameAsc();
}
