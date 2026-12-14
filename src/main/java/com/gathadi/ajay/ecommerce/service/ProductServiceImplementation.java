package com.gathadi.ajay.ecommerce.service;

import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductRequest;
import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductResponse;
import com.gathadi.ajay.ecommerce.exceptions.APIException;
import com.gathadi.ajay.ecommerce.exceptions.ResourceNotFoundException;
import com.gathadi.ajay.ecommerce.model.Category;
import com.gathadi.ajay.ecommerce.model.Product;
import com.gathadi.ajay.ecommerce.repository.CategoryRepository;
import com.gathadi.ajay.ecommerce.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImplementation implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Value("${project.images.directory}")
    private String path;

    @Override
    public ProductRequest addProduct(ProductRequest productRequest, Long categoryId) {
        if (productRepository.existsByProductNameIgnoreCase(productRequest.getProductName())) {
            throw new APIException("Product with the same name already exists", HttpStatus.CONFLICT);
        }

        Product product = modelMapper.map(productRequest, Product.class);
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        product.setCategory(category);
        product.setProductSpecialPrice(product.getProductPrice() - ((product.getProductDiscount() * 0.01) * product.getProductPrice()));
        Product savedProduct = productRepository.save(product);

        return mapToDTO(savedProduct);
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageable = paginationAndSorting(pageNumber, pageSize, sortBy, sortOrder);
        Page<Product> pageDetails = productRepository.findAll(pageable);

        List<Product> productList = pageDetails.getContent();

        if (productList.isEmpty()) {
            throw new APIException("No products found", HttpStatus.NO_CONTENT);
        }

        List<ProductRequest> productRequests = productList.stream()
                .map(eachProduct -> modelMapper.map(eachProduct, ProductRequest.class))
                .toList();

        return getProductResponse(productRequests, pageDetails);
    }

    @Override
    public ProductResponse getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        Pageable pageable = paginationAndSorting(pageNumber, pageSize, sortBy, sortOrder);
        Page<Product> productDetails = productRepository.findProductsByCategory(category, pageable);

        List<Product> productList = productDetails.getContent();

        if (productList.isEmpty()) {
            throw new APIException("No products found with category id: " + categoryId, HttpStatus.NO_CONTENT);
        }

        List<ProductRequest> productRequests = productList.stream()
                .map(eachProduct -> modelMapper.map(eachProduct, ProductRequest.class))
                .toList();

        return getProductResponse(productRequests, productDetails);
    }

    @Override
    public ProductResponse searchProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageable = paginationAndSorting(pageNumber, pageSize, sortBy, sortOrder);
        Page<Product> productDetails = productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%", pageable);

        List<Product> productList = productDetails.getContent();

        if (productList.isEmpty()) {
            throw new APIException("No products found with keyword " + keyword, HttpStatus.NOT_FOUND);
        }

        List<ProductRequest> productRequests = productList.stream()
                .map(currentProduct -> modelMapper.map(currentProduct, ProductRequest.class))
                .toList();

        return getProductResponse(productRequests, productDetails);
    }


    @Override
    public ProductRequest updateProduct(ProductRequest productRequest, Long productId) {
        Product product = modelMapper.map(productRequest, Product.class);
        Product productToBeUpdated = findProductById(productId);

        productToBeUpdated.setProductName(product.getProductName());
        productToBeUpdated.setProductDescription(product.getProductDescription());
        productToBeUpdated.setProductPrice(product.getProductPrice());
        productToBeUpdated.setProductQuantity(product.getProductQuantity());
        productToBeUpdated.setProductDiscount(product.getProductDiscount());
        productToBeUpdated.setProductSpecialPrice(product.getProductPrice() - ((product.getProductDiscount() * 0.01) * product.getProductPrice()));

        Product savedProduct = productRepository.save(productToBeUpdated);
        return mapToDTO(savedProduct);
    }

    @Override
    public ProductRequest patchProduct(ProductRequest productRequest, Long productId) {
        Product productToBePatched = findProductById(productId);

        if (productRequest.getProductName() != null) {
            productToBePatched.setProductName(productRequest.getProductName());
        }

        if (productRequest.getProductImage() != null) {
            productToBePatched.setProductImage(productRequest.getProductImage());
        }

        if (productRequest.getProductDescription() != null) {
            productToBePatched.setProductDescription(productRequest.getProductDescription());
        }

        if (productRequest.getProductQuantity() != null) {
            productToBePatched.setProductQuantity(productRequest.getProductQuantity());
        }

        if (productRequest.getProductPrice() != null) {
            productToBePatched.setProductPrice(productRequest.getProductPrice());
        }

        if (productRequest.getProductDiscount() != null) {
            double price = productRequest.getProductPrice() != null ?
                    productRequest.getProductPrice() : productToBePatched.getProductPrice();

            productToBePatched.setProductDiscount(productRequest.getProductDiscount());
            productToBePatched.setProductSpecialPrice(
                    price - (productRequest.getProductDiscount() * 0.01) * price
            );
        }

        if (productRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(productRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", productRequest.getCategoryId()));

            productToBePatched.setCategory(category);
        }

        Product savedProduct = productRepository.save(productToBePatched);
        return mapToDTO(savedProduct);
    }

    @Override
    public ProductRequest updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product product = findProductById(productId);
        String fileName = fileService.uploadImage(path, image);
        product.setProductImage(fileName);
        productRepository.save(product);
        return mapToDTO(product);
    }


    @Override
    public ProductRequest deleteProduct(Long productId) {
        Product product = findProductById(productId);
        productRepository.delete(product);
        return modelMapper.map(product, ProductRequest.class);
    }

    private ProductResponse getProductResponse(List<ProductRequest> productRequests, Page<Product> productDetails) {
        ProductResponse productResponse = new ProductResponse();
        productResponse.setProducts(productRequests);
        productResponse.setPageNumber(productDetails.getNumber());
        productResponse.setPageSize(productDetails.getSize());
        productResponse.setTotalProducts(productDetails.getTotalElements());
        productResponse.setTotalPages(productDetails.getTotalPages());
        productResponse.setLastPage(productDetails.isLast());
        return productResponse;
    }

    private Pageable paginationAndSorting(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return PageRequest.of(pageNumber, pageSize, sortByOrder);
    }

    private Product findProductById(Long productId) {
        return productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
    }

    private ProductRequest mapToDTO(Product product) {
        return modelMapper.map(product, ProductRequest.class);
    }
}
