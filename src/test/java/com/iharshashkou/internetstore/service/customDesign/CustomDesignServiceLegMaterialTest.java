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
class CustomDesignServiceLegMaterialTest {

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
    void generateImage_withForgedSteelLegs_translatesLegMaterial() {
        Long designId = 47L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из кованой стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Forged steel legs.")
        ));
    }

    @Test
    void generateImage_withChromePlatedSteelLegs_translatesLegMaterial() {
        Long designId = 48L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из хромированной стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Chrome-plated steel legs.")
        ));
    }

    @Test
    void generateImage_withSatinFinishedStainlessSteelLegs_translatesLegMaterial() {
        Long designId = 49L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из сатинированной стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Satin-finished stainless steel legs.")
        ));
    }

    @Test
    void generateImage_withAluminumLegs_translatesLegMaterial() {
        Long designId = 50L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из алюминия")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Aluminum legs.")
        ));
    }

    @Test
    void generateImage_withSolidWoodLegs_translatesLegMaterial() {
        Long designId = 51L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из массива дерева")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains(
                        "Solid wood legs matching the main furniture design."
                )
        ));
    }

    @Test
    void generateImage_withUnknownLegMaterial_preservesOriginalValue() {
        Long designId = 52L;
        byte[] imageBytes = new byte[]{1, 2, 3};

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
                .comment("Материал ножек стола из латуни")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("латуни")
        ));
    }

    @Test
    void generateImage_withForgedSteelChairLegs_translatesLegMaterial() {
        Long designId = 53L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из кованой стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Forged steel legs.")
        ));
    }

    @Test
    void generateImage_withChromePlatedSteelChairLegs_translatesLegMaterial() {
        Long designId = 54L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из хромированной стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Chrome-plated steel legs.")
        ));
    }

    @Test
    void generateImage_withSatinFinishedStainlessSteelChairLegs_translatesLegMaterial() {
        Long designId = 55L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из сатинированной стали")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Satin-finished stainless steel legs.")
        ));
    }

    @Test
    void generateImage_withAluminumChairLegs_translatesLegMaterial() {
        Long designId = 56L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из алюминия")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Aluminum legs.")
        ));
    }

    @Test
    void generateImage_withSolidWoodChairLegs_translatesLegMaterial() {
        Long designId = 57L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из массива дерева")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains(
                        "Solid wood legs matching the main furniture design."
                )
        ));
    }

    @Test
    void generateImage_withUnknownChairLegMaterial_preservesOriginalValue() {
        Long designId = 58L;
        byte[] imageBytes = new byte[]{1, 2, 3};

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(Category.builder().name("Стулья").build())
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Материал ножек стула из латуни")
                .status(CustomDesignStatus.GENERATED)
                .build();

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(cloudflareWorkersAiClient.generateImage(anyString()))
                .thenReturn(imageBytes);

        when(imageStorageService.saveImage(designId, imageBytes))
                .thenReturn("/api/custom-designs/" + designId + "/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("латуни")
        ));
    }
}
