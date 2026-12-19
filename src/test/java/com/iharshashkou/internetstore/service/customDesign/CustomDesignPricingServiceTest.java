package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.CreateCustomDesignRequest;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.CategoryType;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignBackground;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignShape;
import com.iharshashkou.internetstore.entity.customDesignEntity.WoodType;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.lenient;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomDesignPricingServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    private CustomDesignPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new CustomDesignPricingService(categoryRepository);

        mockCategory(1L, "Столы", CategoryType.TABLE);
        mockCategory(2L, "Стулья", CategoryType.CHAIR);
        mockCategory(3L, "Полки", CategoryType.OTHER);
        mockCategory(4L, "Часы", CategoryType.OTHER);
    }

    @Test
    void calculatesPriceForEveryWoodType() {
        Map<WoodType, BigDecimal> expectedPrices = Map.of(
                WoodType.OAK, new BigDecimal("495.00"),
                WoodType.WALNUT, new BigDecimal("658.35"),
                WoodType.ASH, new BigDecimal("460.35"),
                WoodType.BIRCH, new BigDecimal("396.00"),
                WoodType.KARAGACH, new BigDecimal("594.00")
        );

        expectedPrices.forEach((woodType, expectedPrice) -> {
            CreateCustomDesignRequest request = createRequest(
                    1L,
                    woodType,
                    DesignShape.RECTANGULAR,
                    false
            );

            assertPrice(expectedPrice, request);
        });
    }

    @Test
    void calculatesPriceForEveryShape() {
        Map<DesignShape, BigDecimal> expectedPrices = Map.of(
                DesignShape.ROUND, new BigDecimal("777.54"),
                DesignShape.RECTANGULAR, new BigDecimal("495.00"),
                DesignShape.OVAL, new BigDecimal("493.74"),
                DesignShape.SQUARE, new BigDecimal("529.65"),
                DesignShape.IRREGULAR, new BigDecimal("727.65")
        );

        expectedPrices.forEach((shape, expectedPrice) -> {
            CreateCustomDesignRequest request = createRequest(
                    1L,
                    WoodType.OAK,
                    shape,
                    false
            );

            assertPrice(expectedPrice, request);
        });
    }

    @Test
    void appliesEpoxyPriceOnlyWhenEnabledForTables() {
        CreateCustomDesignRequest withoutEpoxy = createRequest(
                1L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false
        );

        CreateCustomDesignRequest withEpoxy = createRequest(
                1L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                true
        );

        assertPrice(new BigDecimal("495.00"), withoutEpoxy);
        assertPrice(new BigDecimal("706.20"), withEpoxy);
    }

    @Test
    void calculatesFixedPriceForChair() {
        CreateCustomDesignRequest request = createRequest(
                2L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false
        );

        assertPrice(new BigDecimal("246.40"), request);
    }

    @Test
    void calculatesShelfPriceWithMinimumValue() {
        CreateCustomDesignRequest smallShelf = createRequest(
                3L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false,
                20,
                20,
                4,
                null
        );

        CreateCustomDesignRequest largeShelf = createRequest(
                3L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false,
                100,
                60,
                4,
                null
        );

        assertPrice(new BigDecimal("88.00"), smallShelf);
        assertPrice(new BigDecimal("343.20"), largeShelf);
    }

    @Test
    void calculatesClockPriceWithBasePriceAndArea() {
        CreateCustomDesignRequest request = createRequest(
                4L,
                WoodType.OAK,
                DesignShape.ROUND,
                false,
                null,
                null,
                4,
                30
        );

        assertPrice(new BigDecimal("87.01"), request);
    }

    @Test
    void addsEpoxyPriceToClockOnlyWhenEnabled() {
        CreateCustomDesignRequest withoutEpoxy = createRequest(
                4L,
                WoodType.OAK,
                DesignShape.ROUND,
                false,
                null,
                null,
                4,
                30
        );

        CreateCustomDesignRequest withEpoxy = createRequest(
                4L,
                WoodType.OAK,
                DesignShape.ROUND,
                true,
                null,
                null,
                4,
                30
        );

        assertPrice(new BigDecimal("87.01"), withoutEpoxy);
        assertPrice(new BigDecimal("111.89"), withEpoxy);
    }

    @Test
    void throwsExceptionWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        CreateCustomDesignRequest request = createRequest(
                99L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false
        );

        assertThrows(
                EntityNotFoundException.class,
                () -> pricingService.calculatePrice(request)
        );
    }

    @Test
    void throwsExceptionForUnsupportedOtherCategory() {
        mockCategory(5L, "Декор", CategoryType.OTHER);

        CreateCustomDesignRequest request = createRequest(
                5L,
                WoodType.OAK,
                DesignShape.RECTANGULAR,
                false
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculatePrice(request)
        );
    }

    private void mockCategory(
            Long id,
            String name,
            CategoryType type
    ) {
        Category category = Category.builder()
                .id(id)
                .name(name)
                .type(type)
                .build();

        lenient().when(categoryRepository.findById(id))
                .thenReturn(Optional.of(category));
    }

    private void assertPrice(
            BigDecimal expected,
            CreateCustomDesignRequest request
    ) {
        assertEquals(
                expected,
                pricingService.calculatePrice(request)
        );
    }

    private CreateCustomDesignRequest createRequest(
            Long categoryId,
            WoodType woodType,
            DesignShape shape,
            Boolean epoxyEnabled
    ) {
        return createRequest(
                categoryId,
                woodType,
                shape,
                epoxyEnabled,
                shape == DesignShape.ROUND ? null : 100,
                shape == DesignShape.ROUND ? null : 60,
                5,
                shape == DesignShape.ROUND ? 100 : null
        );
    }

    private CreateCustomDesignRequest createRequest(
            Long categoryId,
            WoodType woodType,
            DesignShape shape,
            Boolean epoxyEnabled,
            Integer length,
            Integer width,
            Integer height,
            Integer diameter
    ) {
        return new CreateCustomDesignRequest(
                categoryId,
                woodType,
                shape,
                epoxyEnabled,
                null,
                DesignBackground.NEUTRAL,
                length,
                width,
                height,
                diameter,
                null
        );
    }
}