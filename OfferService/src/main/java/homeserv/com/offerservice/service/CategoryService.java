package homeserv.com.offerservice.service;

import homeserv.com.offerservice.config.CacheConfig;
import homeserv.com.offerservice.domain.Category;
import homeserv.com.offerservice.dto.CategoryRequest;
import homeserv.com.offerservice.dto.CategoryResponse;
import homeserv.com.offerservice.exception.BadRequestException;
import homeserv.com.offerservice.repository.CategoryRepository;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public CategoryResponse create(CategoryRequest request) {
        String name = normalize(request.name());
        if (categoryRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new BadRequestException("Category already exists: " + name);
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(trimToNull(request.description()));
        category.setActive(request.active() == null || request.active());

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Cacheable(CacheConfig.CATEGORIES_CACHE)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    Category requireActiveCategory(String categoryName) {
        String name = normalize(categoryName);
        return categoryRepository.findByNameIgnoreCase(name)
                .filter(Category::isActive)
                .orElseThrow(() -> new BadRequestException("Active category not found: " + name));
    }

    private String normalize(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            throw new BadRequestException("Category name is required");
        }
        return normalized;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isBlank()) {
            return null;
        }
        return value.trim();
    }
}
