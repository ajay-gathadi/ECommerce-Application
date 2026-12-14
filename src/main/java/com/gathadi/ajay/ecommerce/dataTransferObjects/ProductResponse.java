package com.gathadi.ajay.ecommerce.dataTransferObjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {
    private List<ProductRequest> products;
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalProducts;
    private Integer totalPages;
    private boolean lastPage;
}
