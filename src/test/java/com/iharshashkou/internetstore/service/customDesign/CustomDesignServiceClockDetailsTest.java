package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignBackground;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignShape;
import com.iharshashkou.internetstore.entity.customDesignEntity.EpoxyColor;
import com.iharshashkou.internetstore.entity.customDesignEntity.WoodType;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import com.iharshashkou.internetstore.repository.ProductRepository;
import com.iharshashkou.internetstore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceClockDetailsTest {

    @Mock
    private CustomDesignRepository customDesignRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomDesignPricingService pricingService;

    @Mock
    private CustomDesignValidationService validationService;

    @Mock
    private CloudflareWorkersAiClient cloudflareWorkersAiClient;

    @Mock
    private CustomDesignImageStorageService imageStorageService;

    @InjectMocks
    private CustomDesignService customDesignService;

    @Test
    void generateImage_shouldTranslateClockDial() {
        assertClockRequirementTranslated(
                "Вид циферблата - римские цифры.",
                "Clock face with Roman numerals."
        );
    }

    @Test
    void generateImage_shouldTranslateClockHandMaterial() {
        assertClockRequirementTranslated(
                "Материал стрелок - металлические.",
                "Metal clock hands."
        );
    }

    @Test
    void generateImage_shouldPreserveUnknownClockDial() {
        assertClockRequirementTranslated(
                "Вид циферблата - авторский геометрический узор.",
                "авторский геометрический узор"
        );
    }

    @Test
    void generateImage_shouldPreserveUnknownClockHandMaterial() {
        assertClockRequirementTranslated(
                "Материал стрелок - латунь с патиной.",
                "латунь с патиной"
        );
    }

    private void assertClockRequirementTranslated(
            String comment,
            String expectedTranslation
    ) {
        Long designId = 51L;
        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Часы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(false)
                .epoxyColor(null)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(4)
                .comment(comment)
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId), anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design)).thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains(expectedTranslation)
                        && !prompt.contains(comment)
        ));
    }
}
