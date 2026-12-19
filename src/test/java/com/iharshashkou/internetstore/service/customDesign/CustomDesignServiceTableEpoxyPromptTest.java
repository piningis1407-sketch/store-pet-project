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
class CustomDesignServiceTableEpoxyPromptTest {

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
    void generateImage_shouldPreserveTableSpecificEpoxyInstructions() {
        Long designId = 7L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Столы")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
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
                prompt.contains("Handcrafted furniture table")
                        && prompt.contains("Tabletop thickness: 4 cm")
                        && prompt.contains("rectangular tabletop")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("Separate the solid wood into two sections.")
                        && prompt.contains("full thickness of the tabletop")
                        && !prompt.contains("wooden chair seat")
                        && !prompt.contains("wooden shelf board")
                        && !prompt.contains("wooden clock body")
        ));
    }

    @Test
    void generateImage_shouldPreserveTableInstructionsForTwoEpoxyRivers() {
        Long designId = 8L;
        String guestAccessToken = "test-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder()
                        .name("Столы")
                        .build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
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
                        && prompt.contains("rectangular tabletop")
                        && prompt.contains("Position both rivers freely and naturally")
                        && prompt.contains("Divide the solid wood into three sections.")
                        && prompt.contains("full thickness of the tabletop")
                        && !prompt.contains("Integrate both epoxy rivers naturally")
        ));
    }
}
