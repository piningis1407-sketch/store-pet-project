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
class CustomDesignServiceImagePromptTest {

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
    void generateImage_withChairCategory_addsChairInstructions() {
        Long designId = 5L;

        Category category = Category.builder()
                .name("Стулья")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(45)
                .widthCm(45)
                .heightCm(80)
                .comment("Вид спинки стула - без спинки.")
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
                prompt.contains("Handcrafted furniture chair")
                        && prompt.contains("Create one complete functional handcrafted furniture chair")
                        && prompt.contains("If no backrest is specified, do not add one")
                        && prompt.contains("Chair without a backrest")
        ));
    }

    @Test
    void generateImage_withShelfCategory_addsShelfInstructions() {
        Long designId = 6L;

        Category category = Category.builder()
                .name("Полки")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(100)
                .widthCm(25)
                .heightCm(4)
                .comment("""
                    Количество полок - 3.
                    Способ крепления полок - с помощью кронштейнов.
                    Расположение полок - лесенкой.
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
                .thenReturn("/api/custom-designs/6/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Create one complete functional handcrafted wall shelving unit")
                        && prompt.contains("Include exactly the specified number of shelves")
                        && prompt.contains("Follow the specified shelf arrangement and mounting method")
                        && prompt.contains("Ensure realistic shelf thickness and structurally stable mounting")
        ));
    }

    @Test
    void generateImage_withClockCategory_addsClockInstructions() {
        Long designId = 7L;

        Category category = Category.builder()
                .name("Часы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(40)
                .heightCm(4)
                .comment("""
                    Вид циферблата - римские цифры.
                    Материал стрелок - металлические.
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
                .thenReturn("/api/custom-designs/7/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Handcrafted decorative wall clock")
                        && prompt.contains("Create one complete functional handcrafted decorative wall clock")
                        && prompt.contains("Clock face with Roman numerals")
                        && prompt.contains("Metal clock hands")
                        && prompt.contains("Diameter: 40 cm")
        ));
    }

    @Test
    void generateImage_withTableCategory_addsTableInstructions() {
        Long designId = 8L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.WALNUT)
                .shape(DesignShape.RECTANGULAR)
                .epoxyEnabled(false)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("""
                    Кромка массива - живая кромка.
                    Финишное покрытие массива - масло + воск.
                    Материал ножек стола из кованой стали.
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
                .thenReturn("/api/custom-designs/8/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Handcrafted furniture table")
                        && prompt.contains("Create a functional handcrafted furniture table")
                        && prompt.contains("Natural live edge")
                        && prompt.contains("Natural protective oil and wax finish")
                        && prompt.contains("Forged steel legs")
                        && prompt.contains("Natural solid American walnut wood")
        ));
    }

    @Test
    void generateImage_withOneEpoxyRiver_addsCorrectInstructions() {
        Long designId = 9L;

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
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части.")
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
                .thenReturn("/api/custom-designs/9/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Blue-pigmented epoxy resin")
                        && !prompt.contains("ONE_RIVER")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("extend through the full thickness of the tabletop")
                        && prompt.contains("Separate the solid wood into two sections")
        ));
    }

    @Test
    void generateImage_withTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 10L;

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
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/10/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Blue-pigmented epoxy resin")
                        && prompt.contains("two separate")
                        && prompt.contains("non-connected")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("Divide the solid wood into three sections")
        ));
    }

    @Test
    void generateImage_withRoundShapeAndOneEpoxyRiver_addsCorrectInstructions() {
        Long designId = 11L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.WALNUT)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(100)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части.")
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
                .thenReturn("/api/custom-designs/11/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Round shape")
                        && prompt.contains("Diameter: 100 cm")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("round tabletop")
                        && prompt.contains("extend through the full thickness of the tabletop")
                        && !prompt.contains("Length:")
                        && !prompt.contains("Width:")
        ));
    }

    @Test
    void generateImage_withSquareShapeAndOneEpoxyRiver_addsCorrectInstructions() {
        Long designId = 12L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.SQUARE)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(100)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части.")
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
                .thenReturn("/api/custom-designs/12/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Square shape")
                        && prompt.contains("Length: 100 cm")
                        && !prompt.contains("Width:")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("square tabletop")
                        && prompt.contains("extend through the full thickness of the tabletop")
        ));
    }

    @Test
    void generateImage_withOvalShapeAndOneEpoxyRiver_addsCorrectInstructions() {
        Long designId = 13L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.OVAL)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части.")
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
                .thenReturn("/api/custom-designs/13/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Oval shape")
                        && prompt.contains("Length: 120 cm")
                        && prompt.contains("Width: 70 cm")
                        && prompt.contains("Create one winding epoxy resin river")
                        && prompt.contains("oval tabletop")
                        && prompt.contains("extend through the full thickness of the tabletop")
        ));
    }

    @Test
    void generateImage_withIrregularShapeAndOneEpoxyRiver_addsCorrectInstructions() {
        Long designId = 14L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.KARAGACH)
                .shape(DesignShape.IRREGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(150)
                .widthCm(80)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части.")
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
                .thenReturn("/api/custom-designs/14/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Custom organic shape with natural live edges")
                        && prompt.contains("Natural solid elm wood")
                        && prompt.contains("Length: 150 cm")
                        && prompt.contains("Width: 80 cm")
                        && prompt.contains("Create one organic winding epoxy resin river")
                        && prompt.contains("natural contours of the irregular wooden tabletop")
                        && prompt.contains("extend through the full thickness of the tabletop")
                        && prompt.contains("Separate the solid wood into two sections")
        ));
    }

    @Test
    void generateImage_withRoundShapeAndTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 15L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.WALNUT)
                .shape(DesignShape.ROUND)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .diameterCm(100)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/15/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Round shape")
                        && prompt.contains("Diameter: 100 cm")
                        && prompt.contains("two separate")
                        && prompt.contains("round tabletop")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("three sections")
                        && !prompt.contains("Length:")
                        && !prompt.contains("Width:")
        ));
    }

    @Test
    void generateImage_withSquareShapeAndTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 16L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.SQUARE)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(100)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/16/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Square shape")
                        && prompt.contains("Length: 100 cm")
                        && !prompt.contains("Width:")
                        && prompt.contains("two separate")
                        && prompt.contains("square tabletop")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("three sections")
        ));
    }

    @Test
    void generateImage_withOvalShapeAndTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 17L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.OAK)
                .shape(DesignShape.OVAL)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(120)
                .widthCm(70)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/17/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Oval shape")
                        && prompt.contains("Length: 120 cm")
                        && prompt.contains("Width: 70 cm")
                        && prompt.contains("two separate")
                        && prompt.contains("oval tabletop")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("three sections")
        ));
    }

    @Test
    void generateImage_withIrregularShapeAndTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 18L;

        Category category = Category.builder()
                .name("Столы")
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .category(category)
                .woodType(WoodType.KARAGACH)
                .shape(DesignShape.IRREGULAR)
                .epoxyEnabled(true)
                .epoxyColor(EpoxyColor.BLUE)
                .background(DesignBackground.NEUTRAL)
                .lengthCm(150)
                .widthCm(80)
                .heightCm(4)
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/18/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Custom organic shape with natural live edges")
                        && prompt.contains("Length: 150 cm")
                        && prompt.contains("Width: 80 cm")
                        && prompt.contains("two separate")
                        && prompt.contains("irregular wooden tabletop")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("three sections")
        ));
    }

    @Test
    void generateImage_withRectangularShapeAndTwoEpoxyRivers_addsCorrectInstructions() {
        Long designId = 19L;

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
                .comment("Эпоксидную смолу необходимо залить по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части.")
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
                .thenReturn("/api/custom-designs/19/image");

        when(customDesignRepository.save(design))
                .thenReturn(design);

        customDesignService.generateImage(designId, null, "guest-token");

        verify(cloudflareWorkersAiClient).generateImage(argThat(prompt ->
                prompt.contains("Rectangular shape")
                        && prompt.contains("Length: 120 cm")
                        && prompt.contains("Width: 70 cm")
                        && prompt.contains("two separate")
                        && prompt.contains("rectangular tabletop")
                        && prompt.contains("full thickness of the tabletop")
                        && prompt.contains("three sections")
        ));
    }
}
