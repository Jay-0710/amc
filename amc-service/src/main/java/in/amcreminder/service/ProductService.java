package in.amcreminder.service;

import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Product;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateProductRequest;
import in.amcreminder.model.request.UpdateProductRequest;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.ProductDto;
import in.amcreminder.repository.ProductDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductDao productDao;
    private final IAmcRequestContextFacade contextFacade;

    public ProductDto createProduct(CreateProductRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Product product = Product.builder()
                .companyId(companyId)
                .businessTypeCode(StringUtils.isNotBlank(request.getBusinessTypeCode()) ? request.getBusinessTypeCode().trim().toUpperCase() : "GENERAL")
                .productName(request.getProductName().trim())
                .productCategory(request.getProductCategory() != null ? request.getProductCategory().trim() : "GENERAL")
                .description(request.getDescription())
                .unit(StringUtils.isNotBlank(request.getUnit()) ? request.getUnit().trim() : "PIECE")
                .sellingPrice(request.getSellingPrice())
                .isReturnableAsset(request.isReturnableAsset())
                .returnableAssetType(request.getReturnableAssetType())
                .active(true)
                .build();

        product = productDao.insert(product, userInfo);
        log.info("Product created: id={}, name={}, companyId={}, businessType={}",
                product.get_id(), product.getProductName(), companyId, product.getBusinessTypeCode());
        return mapToDto(product);
    }

    public List<ProductDto> listByCategory(String category) {
        String companyId = contextFacade.getCompanyId();
        return productDao.findByCategory(category, companyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PaginatedResponse<ProductDto> searchProducts(String category, String search, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<Product> products = productDao.searchProducts(companyId, category, search, page, size);
        long total = productDao.countSearchProducts(companyId, category, search);

        List<ProductDto> dtos = products.stream().map(this::mapToDto).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public ProductDto getProductById(String id) {
        String companyId = contextFacade.getCompanyId();
        Product product = productDao.findByIdForCompany(id, companyId);
        if (product == null) {
            throw AmcException.notFound("Product not found with id: " + id);
        }
        return mapToDto(product);
    }

    public ProductDto updateProduct(String id, UpdateProductRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        Product product = productDao.findByIdForCompany(id, companyId);
        if (product == null) {
            throw AmcException.notFound("Product not found with id: " + id);
        }

        if (request.getProductName() != null) product.setProductName(request.getProductName().trim());
        if (request.getProductCategory() != null) product.setProductCategory(request.getProductCategory().trim());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getUnit() != null) product.setUnit(request.getUnit().trim());
        if (request.getSellingPrice() != null) product.setSellingPrice(request.getSellingPrice());
        if (request.getActive() != null) product.setActive(request.getActive());

        product = productDao.update(product, UserInfoFactory.create(currentUser));
        return mapToDto(product);
    }

    public void deactivateProduct(String id) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        Product product = productDao.findByIdForCompany(id, companyId);
        if (product == null) {
            throw AmcException.notFound("Product not found with id: " + id);
        }

        product.setActive(false);
        productDao.update(product, UserInfoFactory.create(currentUser));
    }

    private ProductDto mapToDto(Product p) {
        return ProductDto.builder()
                .id(p.get_id())
                .companyId(p.getCompanyId())
                .businessTypeCode(p.getBusinessTypeCode())
                .productName(p.getProductName())
                .productCategory(p.getProductCategory())
                .description(p.getDescription())
                .unit(p.getUnit())
                .sellingPrice(p.getSellingPrice())
                .isReturnableAsset(p.isReturnableAsset())
                .returnableAssetType(p.getReturnableAssetType())
                .active(p.isActive())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
