package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.CustomDesignResponse;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.customDesignEntity.*;
import com.iharshashkou.internetstore.exception.CustomDesignValidationException;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceGenerateImageTest {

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
    void generateImage_withValidDesign_generatesAndSavesImage() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] expectedImage = {1, 2, 3};
        String expectedImageUrl = "/api/custom-designs/5/image";

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(expectedImage);

        when(imageStorageService.saveImage(designId, expectedImage))
                .thenReturn(expectedImageUrl);

        when(customDesignRepository.save(design))
                .thenReturn(design);

        CustomDesignResponse result = customDesignService.generateImage(
                designId,
                null,
                "guest-token"
        );

        assertEquals(expectedImageUrl, result.imageUrl());

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Handcrafted furniture table")
                        && prompt.contains("Natural solid oak wood")
                        && prompt.contains("120 cm")
                        && prompt.contains("70 cm")
                        && prompt.contains("Tabletop thickness: 4 cm")
        ));

        verify(imageStorageService).saveImage(designId, expectedImage);
        verify(customDesignRepository).save(design);
    }

    @Test
    void generateImage_withInvalidStatus_throwsValidationException() {
        Long designId = 5L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.SUBMITTED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        assertThrows(
                CustomDesignValidationException.class,
                () -> customDesignService.generateImage(
                        designId,
                        null,
                        "guest-token"
                )
        );

        verifyNoInteractions(cloudflareWorkersAiClient);
        verifyNoInteractions(imageStorageService);
        verify(customDesignRepository, never()).save(any());
    }

    @Test
    void generateImage_withEmptyImageBytes_throwsIllegalStateException() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(new byte[0]);

        assertThrows(
                IllegalStateException.class,
                () -> customDesignService.generateImage(
                        designId,
                        null,
                        "guest-token"
                )
        );

        verify(imageStorageService, never()).saveImage(anyLong(), any());
        verify(customDesignRepository, never()).save(any());
    }

    @Test
    void generateImage_withNullImageBytes_throwsIllegalStateException() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> customDesignService.generateImage(
                        designId,
                        null,
                        "guest-token"
                )
        );

        verify(imageStorageService, never()).saveImage(anyLong(), any());
        verify(customDesignRepository, never()).save(any());
    }

    @Test
    void generateImage_whenImageStorageFails_doesNotSaveDesign() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] imageBytes = {1, 2, 3};

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenThrow(new RuntimeException("Storage error"));

        assertThrows(
                RuntimeException.class,
                () -> customDesignService.generateImage(
                        designId,
                        null,
                        "guest-token"
                )
        );

        verify(imageStorageService).saveImage(designId, imageBytes);
        verify(customDesignRepository, never()).save(any());
    }

    @Test
    void generateImage_withEpoxyLightingWish_translatesWishToEnglish() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Выполнить подсветку эпоксидной смолы с использованием эпоксидной ленты.")
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] imageBytes = {1, 2, 3};

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/5/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Add integrated LED strip lighting")
                        && prompt.contains("incorporated into the resin design")
        ));
    }

    @Test
    void generateImage_withLoftStyleWish_translatesWishToEnglish() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Изделие должно соответствовать стилю лофт.")
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] imageBytes = {1, 2, 3};

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/5/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("industrial loft style")
                        && prompt.contains("natural solid wood")
                        && prompt.contains("metal elements")
        ));
    }

    @Test
    void generateImage_withMultipleFreeTextWishes_translatesAllWishes() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("""
                    Выполнить подсветку эпоксидной смолы с использованием эпоксидной ленты.
                    Изделие должно соответствовать стилю лофт.
                    """)
                .status(CustomDesignStatus.GENERATED)
                .build();

        byte[] imageBytes = {1, 2, 3};

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/5/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Add integrated LED strip lighting")
                        && prompt.contains("industrial loft style")
                        && prompt.contains("metal elements")
        ));
    }
}