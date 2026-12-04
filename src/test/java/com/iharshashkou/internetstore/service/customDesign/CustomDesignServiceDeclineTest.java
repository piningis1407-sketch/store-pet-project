package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.CustomDesignResponse;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.Product;
import com.iharshashkou.internetstore.entity.customDesignEntity.*;
import com.iharshashkou.internetstore.exception.CustomDesignValidationException;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import com.iharshashkou.internetstore.repository.ProductRepository;
import com.iharshashkou.internetstore.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceDeclineTest {

    @Mock
    private CustomDesignRepository customDesignRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomDesignPricingService pricingService;

    @Mock
    private CustomDesignValidationService validationService;

    @Mock
    private CloudflareWorkersAiClient cloudflareWorkersAiClient;

    @Mock
    private CustomDesignImageStorageService imageStorageService;

    @Mock
    private Category category;

    @InjectMocks
    private CustomDesignService customDesignService;

    @Test
    void declineCustomDesign_shouldAddProductToCatalogAndUpdateDesign() {
        Long designId = 1L;
        Long userId = 2L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.LIVING_ROOM)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .estimatedPrice(new BigDecimal("5000.00"))
                .finalPrice(new BigDecimal("5500.00"))
                .status(CustomDesignStatus.APPROVED)
                .createdAt(Instant.now())
                .build();

        when(category.getId()).thenReturn(1L);
        when(category.getName()).thenReturn("Столы");

        when(customDesignRepository.findByIdAndUser_IdForCatalog(
                designId, userId
        )).thenReturn(Optional.of(design));

        Product savedProduct = Product.builder()
                .id(10L)
                .name("Индивидуальный проект №1")
                .price(new BigDecimal("5500.00"))
                .stockQuantity(1)
                .category(category)
                .active(true)
                .build();

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        when(customDesignRepository.save(any(CustomDesign.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomDesignResponse response =
                customDesignService.declineCustomDesign(designId, userId);

        assertEquals(CustomDesignStatus.ADDED_TO_CATALOG, response.status());
        assertEquals(savedProduct, design.getCatalogProduct());

        verify(productRepository).save(argThat(product ->
                product.getName().equals("Индивидуальный проект №1")
                        && product.getPrice().compareTo(new BigDecimal("5500.00")) == 0
                        && product.getStockQuantity() == 1
                        && product.getCategory().equals(category)
                        && product.isActive()
        ));

        verify(customDesignRepository).save(design);
    }

    @Test
    void declineCustomDesign_shouldThrowExceptionWhenStatusIsNotApproved() {
        Long designId = 1L;
        Long userId = 2L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.SUBMITTED)
                .build();

        when(customDesignRepository.findByIdAndUser_IdForCatalog(
                designId, userId
        )).thenReturn(Optional.of(design));

        assertThrows(
                CustomDesignValidationException.class,
                () -> customDesignService.declineCustomDesign(designId, userId)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void declineCustomDesign_shouldThrowExceptionWhenFinalPriceIsNull() {
        Long designId = 1L;
        Long userId = 2L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(null)
                .build();

        when(customDesignRepository.findByIdAndUser_IdForCatalog(
                designId, userId
        )).thenReturn(Optional.of(design));

        assertThrows(
                CustomDesignValidationException.class,
                () -> customDesignService.declineCustomDesign(designId, userId)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void declineCustomDesign_shouldThrowExceptionWhenAlreadyAddedToCatalog() {
        Long designId = 1L;
        Long userId = 2L;

        Product existingProduct = Product.builder()
                .id(10L)
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(new BigDecimal("5500.00"))
                .catalogProduct(existingProduct)
                .build();

        when(customDesignRepository.findByIdAndUser_IdForCatalog(
                designId, userId
        )).thenReturn(Optional.of(design));

        assertThrows(
                CustomDesignValidationException.class,
                () -> customDesignService.declineCustomDesign(designId, userId)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void declineCustomDesign_shouldThrowExceptionWhenDesignNotFound() {
        Long designId = 1L;
        Long userId = 2L;

        when(customDesignRepository.findByIdAndUser_IdForCatalog(
                designId, userId
        )).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> customDesignService.declineCustomDesign(designId, userId)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

}