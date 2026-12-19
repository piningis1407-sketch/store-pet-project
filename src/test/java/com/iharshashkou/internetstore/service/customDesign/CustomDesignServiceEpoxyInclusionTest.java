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
class CustomDesignServiceEpoxyInclusionTest {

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
    void generateImage_shouldTranslateCardsAndAlcoholBottlesInclusions() {
        Long designId = 51L;
        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.GREEN)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - "
                                + "карты и бутылки от дорогого алкоголя."
                )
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
                prompt.contains("Decorative playing cards")
                        && prompt.contains("miniature premium")
                        && prompt.contains("fully encapsulated inside")
                        && prompt.contains(
                        "their entire bodies and caps fully submerged"
                )
                        && prompt.contains(
                        "No part of any bottle or card may protrude"
                )
                        && prompt.contains(
                        "smooth, perfectly level and glossy"
                )
                        && !prompt.contains(
                        "карты и бутылки от дорогого алкоголя"
                )
        ));
    }

    @Test
    void generateImage_shouldTranslateDriedFlowersInclusions() {
        assertInclusionTranslated(
                "сухоцветы",
                "Carefully arranged dried flowers fully embedded "
                        + "inside the epoxy resin, beneath its surface."
        );
    }

    @Test
    void generateImage_shouldTranslateStonesQuartzSandAndSeashellsInclusions() {
        assertInclusionTranslated(
                "галька, кварцевый песок и ракушки",
                "Decorative pebbles, quartz sand and "
                        + "seashells embedded inside the epoxy resin, "
                        + "completely beneath its surface."
        );
    }

    @Test
    void generateImage_shouldTranslateChildrenToysInclusions() {
        assertInclusionTranslated(
                "детские игрушки",
                "Small decorative children's toys embedded "
                        + "inside the epoxy resin, completely "
                        + "beneath its surface."
        );
    }

    @Test
    void generateImage_shouldIgnoreInclusionsWhenEpoxyIsDisabled() {
        Long designId = 51L;
        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .epoxyColor(null)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - "
                                + "карты и бутылки от дорогого алкоголя."
                )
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
                !prompt.contains("Decorative playing cards")
                        && !prompt.contains("miniature premium")
                        && !prompt.contains(
                        "карты и бутылки от дорогого алкоголя"
                )
        ));
    }

    private void assertInclusionTranslated(
            String inclusion,
            String expectedTranslation
    ) {
        Long designId = 51L;
        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.GREEN)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - "
                                + inclusion + "."
                )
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
                        && !prompt.contains(inclusion)
        ));
    }
}
