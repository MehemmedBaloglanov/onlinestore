package az.onlinestore.product;

import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {

    static Specification<Product> isActive(){
        return ((root, query, criteriaBuilder) -> criteriaBuilder.isTrue(root.get("active")));
    }
}
