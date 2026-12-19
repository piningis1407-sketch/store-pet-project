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
class CustomDesignServiceChairBackrestTest {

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
    void generateImage_withNoChairBackrest_translatesChairBackrest() {
        Long designId = 59L;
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
                .comment("Вид спинки стула - без спинки")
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
                prompt.contains("Chair without a backrest.")
        ));
    }

    @Test
    void generateImage_withCurvedChromeMetalChairBackrest_translatesChairBackrest() {
        Long designId = 60L;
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
                .comment("Вид спинки стула - гнутая цельная из хромированного металла")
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
                        "One-piece curved backrest made of chrome-plated metal."
                )
        ));
    }

    @Test
    void generateImage_withSolidWoodOpenworkChairBackrest_translatesChairBackrest() {
        Long designId = 61L;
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
                .comment("Вид спинки стула - сплошная из массива с ажурным пропилом")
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
                        "Solid wood backrest with decorative openwork cutouts."
                )
        ));
    }

    @Test
    void generateImage_withWoodenSlattedChairBackrest_translatesChairBackrest() {
        Long designId = 62L;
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
                .comment("Вид спинки стула - решетчатая из дерева")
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
                prompt.contains("Wooden slatted backrest.")
        ));
    }

    @Test
    void generateImage_withFanShapedWoodenChairBackrest_translatesChairBackrest() {
        Long designId = 63L;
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
                .comment("Вид спинки стула - веерная с верхней перекладиной")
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
                        "Fan-shaped wooden backrest with a top rail."
                )
        ));
    }

    @Test
    void generateImage_withUnknownChairBackrest_preservesOriginalValue() {
        Long designId = 64L;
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
                .comment("Вид спинки стула - фигурная металлическая")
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
                prompt.contains("фигурная металлическая")
        ));
    }
}
