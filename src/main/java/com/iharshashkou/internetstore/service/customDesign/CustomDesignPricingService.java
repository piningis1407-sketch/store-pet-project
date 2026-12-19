package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.CreateCustomDesignRequest;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomDesignPricingService {

    private final CategoryRepository categoryRepository;

    private static final BigDecimal TABLE_PRICE_PER_M2 =
            BigDecimal.valueOf(750);

    private static final BigDecimal EPOXY_PRICE_PER_M2 =
            BigDecimal.valueOf(400);

    private static final BigDecimal CHAIR_BASE_PRICE =
            BigDecimal.valueOf(280);

    private static final BigDecimal SHELF_PRICE_PER_M2 =
            BigDecimal.valueOf(650);

    private static final BigDecimal SHELF_MIN_PRICE =
            BigDecimal.valueOf(100);

    private static final BigDecimal CLOCK_BASE_PRICE =
            BigDecimal.valueOf(60);

    private static final BigDecimal CLOCK_PRICE_PER_M2 =
            BigDecimal.valueOf(550);

    private static final BigDecimal STANDARD_THICKNESS_CM =
            BigDecimal.valueOf(4);

    private static final BigDecimal CM2_PER_M2 =
            BigDecimal.valueOf(10000);

    private static final BigDecimal DISCOUNT =
            new BigDecimal("0.88");

    private static final BigDecimal PI =
            new BigDecimal("3.14159265358979323846");

    public BigDecimal calculatePrice(CreateCustomDesignRequest request) {

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found: " + request.categoryId()
                ));

        BigDecimal price = switch (category.getType()) {
            case TABLE -> calculateTablePrice(request);
            case CHAIR -> CHAIR_BASE_PRICE;
            case OTHER -> calculateOtherPrice(request, category);
        };

        return price.multiply(DISCOUNT)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateOtherPrice(
            CreateCustomDesignRequest request,
            Category category
    ) {
        String categoryName = category.getName()
                .toLowerCase(Locale.ROOT);

        if (categoryName.contains("полк")) {
            return calculateShelfPrice(request);
        }

        if (categoryName.contains("час")) {
            return calculateClockPrice(request);
        }

        throw new IllegalArgumentException(
                "Unsupported product category: " + category.getName()
        );
    }

    private BigDecimal calculateTablePrice(
            CreateCustomDesignRequest request
    ) {
        BigDecimal area = calculateArea(request);

        BigDecimal thicknessCoefficient =
                BigDecimal.valueOf(request.heightCm())
                        .divide(
                                STANDARD_THICKNESS_CM,
                                8,
                                RoundingMode.HALF_UP
                        );

        BigDecimal woodCoefficient = switch (request.woodType()) {
            case OAK -> BigDecimal.valueOf(1.00);
            case WALNUT -> BigDecimal.valueOf(1.33);
            case ASH -> BigDecimal.valueOf(0.93);
            case BIRCH -> BigDecimal.valueOf(0.80);
            case KARAGACH -> BigDecimal.valueOf(1.20);
        };

        BigDecimal shapeCoefficient = switch (request.shape()) {
            case RECTANGULAR -> BigDecimal.valueOf(1.00);
            case ROUND -> BigDecimal.valueOf(1.20);
            case OVAL -> BigDecimal.valueOf(1.27);
            case SQUARE -> BigDecimal.valueOf(1.07);
            case IRREGULAR -> BigDecimal.valueOf(1.47);
        };

        BigDecimal price = area
                .multiply(TABLE_PRICE_PER_M2)
                .multiply(thicknessCoefficient)
                .multiply(woodCoefficient)
                .multiply(shapeCoefficient);

        if (Boolean.TRUE.equals(request.epoxyEnabled())) {
            price = price.add(area.multiply(EPOXY_PRICE_PER_M2));
        }

        return price;
    }

    private BigDecimal calculateShelfPrice(
            CreateCustomDesignRequest request
    ) {
        BigDecimal price = calculateArea(request)
                .multiply(SHELF_PRICE_PER_M2);

        return price.max(SHELF_MIN_PRICE);
    }

    private BigDecimal calculateClockPrice(
            CreateCustomDesignRequest request
    ) {
        BigDecimal price = CLOCK_BASE_PRICE.add(
                calculateArea(request).multiply(CLOCK_PRICE_PER_M2)
        );

        if (Boolean.TRUE.equals(request.epoxyEnabled())) {
            price = price.add(
                    calculateArea(request).multiply(EPOXY_PRICE_PER_M2)
            );
        }

        return price;
    }

    private BigDecimal calculateArea(
            CreateCustomDesignRequest request
    ) {
        BigDecimal areaCm2;

        switch (request.shape()) {
            case ROUND -> {
                BigDecimal diameter =
                        BigDecimal.valueOf(request.diameterCm());

                areaCm2 = PI.multiply(diameter.multiply(diameter))
                        .divide(
                                BigDecimal.valueOf(4),
                                10,
                                RoundingMode.HALF_UP
                        );
            }

            case OVAL -> {
                BigDecimal length =
                        BigDecimal.valueOf(request.lengthCm());

                BigDecimal width =
                        BigDecimal.valueOf(request.widthCm());

                areaCm2 = PI.multiply(length).multiply(width)
                        .divide(
                                BigDecimal.valueOf(4),
                                10,
                                RoundingMode.HALF_UP
                        );
            }

            case RECTANGULAR, SQUARE, IRREGULAR -> {
                BigDecimal length =
                        BigDecimal.valueOf(request.lengthCm());

                BigDecimal width =
                        BigDecimal.valueOf(request.widthCm());

                areaCm2 = length.multiply(width);
            }

            default -> throw new IllegalArgumentException(
                    "Неизвестная форма изделия"
            );
        }

        return areaCm2.divide(
                CM2_PER_M2,
                10,
                RoundingMode.HALF_UP
        );
    }
}