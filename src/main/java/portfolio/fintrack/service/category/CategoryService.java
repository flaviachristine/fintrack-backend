package portfolio.fintrack.service.category;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import portfolio.fintrack.dto.category.CategoryRequest;
import portfolio.fintrack.dto.category.CategoryResponse;
import portfolio.fintrack.entity.Category;
import portfolio.fintrack.entity.User;
import portfolio.fintrack.exception.BusinessException;
import portfolio.fintrack.exception.ResourceNotFoundException;
import portfolio.fintrack.repository.CategoryRepository;
import portfolio.fintrack.repository.TransactionRepository;
import portfolio.fintrack.service.auth.AuthenticatedUserService;

import java.util.List;

@RestController
@RequestMapping("api/category")
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final AuthenticatedUserService authenticatedUserService;

    private CategoryResponse toResponse(Category category){
        return new CategoryResponse(category.getId(), category.getName(), category.getType(), category.getColor());
    }

    private Category findOwnedCategory(Long id){
        User user = authenticatedUserService.getCurrentUser();

        return categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada: " + user));
    }

    public List<CategoryResponse> findAll(){
        User user = authenticatedUserService.getCurrentUser();

        return categoryRepository.findAllByUserId(user.getId()).stream().map(category -> toResponse(category)).toList();
    }

    public CategoryResponse create(CategoryRequest request){
        User user = authenticatedUserService.getCurrentUser();

        Category category = new Category();
        category.setName(request.name());
        category.setType(request.type());
        category.setColor(request.color());
        category.setUser(user);

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    public CategoryResponse update(Long id, CategoryRequest request){
        Category category = findOwnedCategory(id);

        category.setName(request.name());
        category.setType(request.type());
        category.setColor(request.color());

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    public void delete(Long id){
        Category category = findOwnedCategory(id);

        if(transactionRepository.existsByCategoryId(id)){
            throw new BusinessException("Categoria possui transações");
        }

        categoryRepository.delete(category);
    }
}
