package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.repository.CategoryRepository;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import com.iharshashkou.internetstore.repository.ProductRepository;
import com.iharshashkou.internetstore.repository.UserRepository;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignBackground;
import com.iharshashkou.internetstore.entity.customDesignEntity.DesignShape;
import com.iharshashkou.internetstore.entity.customDesignEntity.EpoxyColor;
import com.iharshashkou.internetstore.entity.customDesignEntity.WoodType;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceEpoxyPromptTest {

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
    void generateImage_withCrystalClearEpoxyTransparency_translatesRequirement() {
        Long designId = 20L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Прозрачность эпоксидной смолы после заливки - кристально прозрачная.")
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
                prompt.contains("Blue-pigmented epoxy resin")
                        && prompt.contains("Maximum optical clarity")
                        && prompt.contains("crystal-clear transparency")
                        && prompt.contains("Preserve the selected epoxy color")
        ));
    }

    @Test
    void generateImage_withSemiTransparentEpoxy_translatesRequirement() {
        Long designId = 21L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Прозрачность эпоксидной смолы после заливки - полупрозрачная.")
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
                prompt.contains("Semi-transparent epoxy resin")
                        && prompt.contains("moderate light transmission")
                        && prompt.contains("Preserve the selected epoxy color")
        ));
    }

    @Test
    void generateImage_withSmokyEpoxyTransparency_translatesRequirement() {
        Long designId = 22L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Прозрачность эпоксидной смолы после заливки - дымчатая.")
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
                prompt.contains("Smoky translucent appearance")
                        && prompt.contains("subtle misty depth")
                        && prompt.contains("Preserve the selected epoxy color")
        ));
    }

    @Test
    void generateImage_withOpaqueEpoxyTransparency_translatesRequirement() {
        Long designId = 23L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Прозрачность эпоксидной смолы после заливки - непрозрачная.")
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
                prompt.contains("Fully opaque epoxy resin")
                        && prompt.contains("no visible transparency")
                        && prompt.contains("Preserve the selected epoxy color")
        ));
    }

    @Test
    void generateImage_withDriedFlowersInclusion_translatesRequirement() {
        Long designId = 24L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - сухоцветы."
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
                prompt.contains("Carefully arranged dried flowers")
                        && prompt.contains("fully embedded inside the epoxy resin")
                        && prompt.contains("beneath its surface")
        ));
    }

    @Test
    void generateImage_withNaturalInclusions_translatesRequirement() {
        Long designId = 25L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - "
                                + "галька, кварцевый песок и ракушки."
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
                prompt.contains("Decorative pebbles")
                        && prompt.contains("quartz sand")
                        && prompt.contains("seashells")
                        && prompt.contains("completely beneath its surface")
        ));
    }

    @Test
    void generateImage_withMapsAndMiniatureBottles_translatesRequirement() {
        Long designId = 26L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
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
        ));
    }

    @Test
    void generateImage_withChildrensToysInclusions_translatesRequirement() {
        Long designId = 27L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Включения в эпоксидную смолу - детские игрушки."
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
                prompt.contains("Small decorative children's toys")
                        && prompt.contains("embedded")
                        && prompt.contains("completely beneath its surface")
        ));
    }

    @Test
    void generateImage_withOceanWavesEffect_translatesRequirement() {
        Long designId = 28L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект моря с волнами и пеной."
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
                prompt.contains("A realistic ocean effect")
                        && prompt.contains("flowing blue waves")
                        && prompt.contains("delicate white sea foam")
                        && prompt.contains("exclusively within the epoxy resin")
        ));
    }

    @Test
    void generateImage_withPearlescentEffect_translatesRequirement() {
        Long designId = 29L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект перламутра."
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
                prompt.contains("subtle pearlescent shimmer")
                        && prompt.contains("iridescent reflections")
                        && prompt.contains("within the epoxy resin")
        ));
    }

    @Test
    void generateImage_withSilverMetallicEffect_translatesRequirement() {
        Long designId = 30L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект серебрянного металлика."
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
                prompt.contains("metallic silver effect")
                        && prompt.contains("soft reflective highlights")
                        && prompt.contains("within the epoxy resin")
        ));
    }

    @Test
    void generateImage_withGoldenGlitterEffect_translatesRequirement() {
        Long designId = 31L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект золотого глиттера."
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
                prompt.contains("golden glitter effect")
                        && prompt.contains("fine sparkling particles")
                        && prompt.contains("within the epoxy resin")
        ));
    }

    @Test
    void generateImage_withDisabledEpoxy_doesNotIncludeTransparencyRequirements() {
        Long designId = 32L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Прозрачность эпоксидной смолы после заливки - кристально прозрачная."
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
                prompt.contains("Epoxy resin: disabled")
                        && !prompt.contains("Maximum optical clarity")
                        && !prompt.contains("crystal-clear transparency")
        ));
    }

    @Test
    void generateImage_withDisabledEpoxy_doesNotIncludeInclusionRequirements() {
        Long designId = 33L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Внутри эпоксидной смолы при заливке необходимо гармонично расположить не выступающие на поверхность сухоцветы."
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
                prompt.contains("Epoxy resin: disabled")
                        && !prompt.contains("Carefully arranged dried flowers")
                        && !prompt.contains("fully embedded inside the epoxy resin")
        ));
    }

    @Test
    void generateImage_withDisabledEpoxy_doesNotIncludeEffectRequirements() {
        Long designId = 34L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment(
                        "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект моря с волнами и пеной."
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
                prompt.contains("Epoxy resin: disabled")
                        && !prompt.contains("A realistic ocean effect")
                        && !prompt.contains("flowing blue waves")
                        && !prompt.contains("delicate white sea foam")
        ));
    }

    @Test
    void generateImage_withDisabledEpoxy_preservesNonEpoxyRequirements() {
        Long designId = 35L;

        byte[] imageBytes = {1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Столы").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Финишное покрытие массива - масло + воск.")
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
                prompt.contains("Epoxy resin: disabled")
                        && prompt.contains("oil and wax")
        ));
    }
}