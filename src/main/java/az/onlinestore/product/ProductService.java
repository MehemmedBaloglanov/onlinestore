package az.onlinestore.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse create(CreateProductRequest request);

    ProductResponse getById(Long id);

    Page<ProductResponse> getAll(Pageable pageable);

    ProductResponse update(Long id, UpdateProductRequest request);

    ProductResponse restock(Long id, RestockRequest request);

    void delete(Long id);
}
