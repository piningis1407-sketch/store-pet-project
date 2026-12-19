package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.entity.customDesignEntity.*;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import com.iharshashkou.internetstore.repository.ProductRepository;
import com.iharshashkou.internetstore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.iharshashkou.internetstore.entity.Category;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceCategoryNotTableEpoxyPromptTest {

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
    void generateImage_shouldUseChairSpecificEpoxyInstructions() {
        Long designId = 1L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Стулья")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(2)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде одной извилистой реки, "
                                + "проходящей через всю длину и делящей изделие на 2 части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        String guestAccessToken = "test-guest-token";

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("wooden chair seat")
                        && prompt.contains("Chair seat thickness: 2 cm")
                        && prompt.contains("chair seat")
                        && prompt.contains("Create one complete functional handcrafted furniture chair")
                        && !prompt.contains("round tabletop")
                        && prompt.contains("without changing the product structure")
        ));
    }

    @Test
    void generateImage_shouldUseChairSpecificInstructionsForTwoEpoxyRivers() {
        Long designId = 2L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Стулья")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(2)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде двух извилистых "
                                + "несвязанных рек, проходящих через всю длину "
                                + "и делящих изделие на 3 примерно симметричные части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Create two separate, non-connected winding epoxy")
                        && prompt.contains("wooden chair seat")
                        && prompt.contains("Integrate both epoxy rivers naturally")
                        && !prompt.contains("Divide the solid wood into three sections")
                        && prompt.contains("Chair seat thickness: 2 cm")
        ));
    }

    @Test
    void generateImage_shouldUseShelfSpecificEpoxyInstructions() {
        Long designId = 3L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Полки")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(80)
                .widthCm(20)
                .heightCm(3)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде одной извилистой реки, "
                                + "проходящей через всю длину и делящей изделие на 2 части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Handcrafted wooden wall shelves")
                        && prompt.contains("wooden shelf board")
                        && prompt.contains("Shelf board thickness: 3 cm")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("without changing the product structure")
                        && prompt.contains("not a tabletop")
                        && !prompt.contains("rectangular tabletop")
        ));
    }

    @Test
    void generateImage_shouldUseShelfSpecificInstructionsForTwoEpoxyRivers() {
        Long designId = 4L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Полки")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(80)
                .widthCm(20)
                .heightCm(3)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде двух извилистых "
                                + "несвязанных рек, проходящих через всю длину "
                                + "и делящих изделие на 3 примерно симметричные части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Create two separate, non-connected winding epoxy")
                        && prompt.contains("wooden shelf board")
                        && prompt.contains("Shelf board thickness: 3 cm")
                        && prompt.contains("Integrate both epoxy rivers naturally")
                        && !prompt.contains("Divide the solid wood into three sections")
                        && !prompt.contains("rectangular tabletop")
        ));
    }

    @Test
    void generateImage_shouldUseClockSpecificEpoxyInstructions() {
        Long designId = 5L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Часы")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(3)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде одной извилистой реки, "
                                + "проходящей через всю длину и делящей изделие на 2 части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Handcrafted decorative wall clock")
                        && prompt.contains("wooden clock body")
                        && prompt.contains("Clock body thickness: 3 cm")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("without changing the product structure")
                        && prompt.contains("not a table or shelf")
                        && !prompt.contains("round tabletop")
        ));
    }

    @Test
    void generateImage_shouldUseClockSpecificInstructionsForTwoEpoxyRivers() {
        Long designId = 6L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Часы")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(3)
                .comment(
                        "Эпоксидную смолу необходимо залить "
                                + "по всей толщине изделия в виде двух извилистых "
                                + "несвязанных рек, проходящих через всю длину "
                                + "и делящих изделие на 3 примерно симметричные части"
                )
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        byte[] imageBytes = new byte[]{1, 2, 3};

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(
                designId,
                null,
                guestAccessToken
        );

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Create two separate, non-connected winding epoxy")
                        && prompt.contains("wooden clock body")
                        && prompt.contains("Clock body thickness: 3 cm")
                        && prompt.contains("Integrate both epoxy rivers naturally")
                        && !prompt.contains("Divide the solid wood into three sections")
                        && !prompt.contains("round tabletop")
        ));
    }
}
