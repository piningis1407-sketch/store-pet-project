package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.*;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.Product;
import com.iharshashkou.internetstore.entity.User;
import com.iharshashkou.internetstore.entity.customDesignEntity.*;
import com.iharshashkou.internetstore.exception.CustomDesignValidationException;
import com.iharshashkou.internetstore.repository.CategoryRepository;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import com.iharshashkou.internetstore.repository.ProductRepository;
import com.iharshashkou.internetstore.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import java.math.BigDecimal;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomDesignService {

    private final CustomDesignRepository customDesignRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CustomDesignPricingService pricingService;
    private final CustomDesignValidationService validationService;
    private final CloudflareWorkersAiClient cloudflareWorkersAiClient;
    private final CustomDesignImageStorageService imageStorageService;

    private final SecureRandom secureRandom = new SecureRandom();

    public CreateCustomDesignResponse createDesign(
            Long userId,
            CreateCustomDesignRequest request
    ) {
        // Проверяем параметры проекта.
        validationService.validateDimensions(request);

        // Проверяем существование и активность категории.
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Категория не найдена")
                );

        if (!category.isActive()) {
            throw new CustomDesignValidationException(
                    "Выбранная категория недоступна"
            );
        }

        // Если пользователь авторизован, привязываем проект к аккаунту.
        User user = null;

        if (userId != null) {
            user = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Пользователь не найден")
                    );
        }

        // Рассчитываем предварительную стоимость.
        BigDecimal estimatedPrice = pricingService.calculatePrice(request);

        CustomDesign design = CustomDesign.builder()
                .user(user)
                .category(category)
                .woodType(request.woodType())
                .shape(request.shape())
                .epoxyEnabled(request.epoxyEnabled())
                .epoxyColor(request.epoxyColor())
                .background(request.background())
                .lengthCm(request.lengthCm())
                .widthCm(request.widthCm())
                .heightCm(request.heightCm())
                .diameterCm(request.diameterCm())
                .comment(request.comment())
                .estimatedPrice(estimatedPrice)
                .status(CustomDesignStatus.GENERATED)
                .build();

        String guestAccessToken = null;

        if (user == null) {
            guestAccessToken = generateGuestToken();
            design.setGuestTokenHash(hashGuestToken(guestAccessToken));
        }

        design = customDesignRepository.save(design);

        return new CreateCustomDesignResponse(
                getDesignResponse(design),
                guestAccessToken
        );
    }

    public CustomDesignResponse generateImage(
            Long designId,
            Long userId,
            String guestAccessToken
    ) {
        // Проверяем владельца проекта.
        CustomDesign design = getDesignForImageGeneration(
                designId,
                userId,
                guestAccessToken,
                false
        );

        // Изображение можно создавать только для нового проекта.
        if (design.getStatus() != CustomDesignStatus.GENERATED) {
            throw new CustomDesignValidationException(
                    "Генерировать изображение можно только для созданного проекта"
            );
        }

        // Формируем описание для AI.
        String prompt = buildImagePrompt(design);

        // Генерируем изображение через Cloudflare.
        byte[] imageBytes = cloudflareWorkersAiClient.generateImage(prompt);

        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalStateException(
                    "Cloudflare вернул пустое изображение"
            );
        }

        // Сохраняем изображение на локальный диск.
        String imageUrl = imageStorageService.saveImage(
                design.getId(),
                imageBytes
        );

        // Сохраняем путь к изображению в базе данных.
        design.setImageUrl(imageUrl);

        design = customDesignRepository.save(design);

        return getDesignResponse(design);
    }

    public byte[] getImage(
            Long designId,
            Long userId,
            String guestAccessToken,
            boolean isAdmin
    ) {
        CustomDesign design = getDesignForImageGeneration(
                designId,
                userId,
                guestAccessToken,
                isAdmin
        );

        if (design.getImageUrl() == null || design.getImageUrl().isBlank()) {
            throw new EntityNotFoundException(
                    "Изображение проекта ещё не создано"
            );
        }

        return imageStorageService.getImage(designId);
    }

    public CustomDesignResponse getGuestDesign(
            Long designId,
            String guestAccessToken
    ) {

        if (guestAccessToken == null || guestAccessToken.isBlank()) {
            throw new CustomDesignValidationException(
                    "Необходимо указать токен доступа"
            );
        }

        String tokenHash = hashGuestToken(guestAccessToken);

        CustomDesign design = customDesignRepository
                .findByIdAndGuestTokenHash(
                        designId,
                        tokenHash
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Проект не найден")
                );

        return getDesignResponse(design);
    }

    public List<CustomDesignResponse> getUserDesigns(Long userId) {

        return customDesignRepository
                .findAllByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::getDesignResponse)
                .toList();
    }

    public CustomDesignResponse getUserDesign(
            Long userId,
            Long designId
    ) {
        CustomDesign design = customDesignRepository
                .findByIdAndUser_Id(designId, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Проект не найден")
                );

        return getDesignResponse(design);
    }

    public List<CustomDesignAdminResponse> getAllDesigns() {

        return customDesignRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::getAdminDesignResponse)
                .toList();
    }

    public CustomDesignAdminResponse reviewDesign(
            Long designId,
            ReviewCustomDesignRequest request
    ) {
        CustomDesign design = customDesignRepository.findById(designId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Проект не найден")
                );

        if (design.getStatus() != CustomDesignStatus.SUBMITTED) {
            throw new CustomDesignValidationException(
                    "Рассматривать можно только отправленные проекты"
            );
        }

        if (request.status() != CustomDesignStatus.APPROVED
                && request.status() != CustomDesignStatus.REJECTED) {
            throw new CustomDesignValidationException(
                    "Допустимые статусы: APPROVED или REJECTED"
            );
        }

        if (request.status() == CustomDesignStatus.APPROVED
                && request.finalPrice() == null) {
            throw new CustomDesignValidationException(
                    "Для одобрения проекта необходимо указать окончательную стоимость"
            );
        }

        if (request.status() == CustomDesignStatus.REJECTED
                && request.finalPrice() != null) {
            throw new CustomDesignValidationException(
                    "Для отклонённого проекта нельзя указывать окончательную стоимость"
            );
        }

        design.setStatus(request.status());
        design.setFinalPrice(request.finalPrice());
        design.setAdminComment(request.adminComment());

        design = customDesignRepository.save(design);

        return getAdminDesignResponse(design);
    }

    public CustomDesignResponse claimGuestDesign(
            Long designId,
            Long userId,
            String guestAccessToken
    ) {
        if (guestAccessToken == null || guestAccessToken.isBlank()) {
            throw new CustomDesignValidationException(
                    "Необходимо указать токен доступа"
            );
        }

        String tokenHash = hashGuestToken(guestAccessToken);

        CustomDesign design = customDesignRepository
                .findByIdAndUserIsNullAndGuestTokenHash(
                        designId,
                        tokenHash
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Проект не найден")
                );

        if (design.getStatus() != CustomDesignStatus.GENERATED) {
            throw new CustomDesignValidationException(
                    "Привязать можно только созданный проект"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Пользователь не найден")
                );

        design.setUser(user);
        design.setGuestTokenHash(null);

        design = customDesignRepository.save(design);

        return getDesignResponse(design);
    }

    public CustomDesignResponse submitDesign(
            Long designId,
            Long userId,
            String guestAccessToken
    ) {
        CustomDesign design;

        if (userId != null) {
            // Сначала проверяем, принадлежит ли проект пользователю
            design = customDesignRepository
                    .findByIdAndUser_Id(designId, userId)
                    .orElse(null);

            // Если проект не принадлежит пользователю,
            // проверяем, не был ли он создан гостем
            if (design == null) {
                if (guestAccessToken == null || guestAccessToken.isBlank()) {
                    throw new EntityNotFoundException("Проект не найден");
                }

                String tokenHash = hashGuestToken(guestAccessToken);

                design = customDesignRepository
                        .findByIdAndUserIsNullAndGuestTokenHash(
                                designId,
                                tokenHash
                        )
                        .orElseThrow(() ->
                                new EntityNotFoundException("Проект не найден")
                        );

                // Привязываем гостевой проект к аккаунту
                User user = userRepository.findById(userId)
                        .orElseThrow(() ->
                                new EntityNotFoundException("Пользователь не найден")
                        );

                design.setUser(user);
                design.setGuestTokenHash(null);
            }
        } else {
            if (guestAccessToken == null || guestAccessToken.isBlank()) {
                throw new CustomDesignValidationException(
                        "Необходимо указать токен доступа"
                );
            }

            String tokenHash = hashGuestToken(guestAccessToken);

            design = customDesignRepository
                    .findByIdAndUserIsNullAndGuestTokenHash(
                            designId,
                            tokenHash
                    )
                    .orElseThrow(() ->
                            new EntityNotFoundException("Проект не найден")
                    );
        }

        if (design.getStatus() != CustomDesignStatus.GENERATED) {
            throw new CustomDesignValidationException(
                    "На рассмотрение можно отправить только созданный проект"
            );
        }

        design.setStatus(CustomDesignStatus.SUBMITTED);

        design = customDesignRepository.save(design);

        return getDesignResponse(design);
    }

    public CustomDesignResponse declineCustomDesign(
            Long designId,
            Long userId
    ) {
        CustomDesign design = customDesignRepository
                .findByIdAndUser_IdForCatalog(designId, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("AI-проект не найден")
                );

        if (design.getStatus() != CustomDesignStatus.APPROVED) {
            throw new CustomDesignValidationException(
                    "Отказаться можно только от согласованного проекта"
            );
        }

        if (design.getFinalPrice() == null) {
            throw new CustomDesignValidationException(
                    "У проекта не указана окончательная стоимость"
            );
        }

        if (design.getCatalogProduct() != null) {
            throw new CustomDesignValidationException(
                    "Проект уже добавлен в каталог"
            );
        }

        Product product = Product.builder()
                .name("Индивидуальный проект №" + design.getId())
                .description(buildCatalogDescription(design))
                .price(design.getFinalPrice())
                .stockQuantity(1)
                .imageUrl(design.getImageUrl())
                .category(design.getCategory())
                .active(true)
                .build();

        product = productRepository.save(product);

        design.setCatalogProduct(product);
        design.setStatus(CustomDesignStatus.ADDED_TO_CATALOG);

        design = customDesignRepository.save(design);

        return getDesignResponse(design);
    }

    private CustomDesignResponse getDesignResponse(CustomDesign design) {
        return new CustomDesignResponse(
                design.getId(),
                design.getCategory().getId(),
                design.getCategory().getName(),
                design.getWoodType(),
                design.getShape(),
                design.isEpoxyEnabled(),
                design.getEpoxyColor(),
                design.getBackground(),
                design.getLengthCm(),
                design.getWidthCm(),
                design.getHeightCm(),
                design.getDiameterCm(),
                design.getComment(),
                design.getAdminComment(),
                design.getImageUrl(),
                design.getEstimatedPrice(),
                design.getFinalPrice(),
                design.getStatus(),
                design.getCreatedAt()
        );
    }

    private String generateGuestToken() {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    private String hashGuestToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "Не удалось создать хеш токена", ex
            );
        }
    }

    private CustomDesignAdminResponse getAdminDesignResponse(
            CustomDesign design
    ) {
        User user = design.getUser();

        return new CustomDesignAdminResponse(
                design.getId(),
                user != null ? user.getId() : null,
                user != null ? user.getName() : null,
                user != null ? user.getEmail() : null,
                design.getCategory().getId(),
                design.getCategory().getName(),
                design.getWoodType(),
                design.getShape(),
                design.isEpoxyEnabled(),
                design.getEpoxyColor(),
                design.getBackground(),
                design.getLengthCm(),
                design.getWidthCm(),
                design.getHeightCm(),
                design.getDiameterCm(),
                design.getComment(),
                design.getAdminComment(),
                design.getImageUrl(),
                design.getEstimatedPrice(),
                design.getFinalPrice(),
                design.getStatus(),
                design.getCreatedAt()
        );
    }

    private CustomDesign getDesignForImageGeneration(
            Long designId,
            Long userId,
            String guestAccessToken,
            boolean isAdmin
    ) {
        if (isAdmin) {
            return customDesignRepository.findById(designId)
                    .orElseThrow(() ->
                            new EntityNotFoundException("Проект не найден")
                    );
        }

        if (userId != null) {
            return customDesignRepository
                    .findByIdAndUser_Id(designId, userId)
                    .or(() -> customDesignRepository.findByIdAndStatus(
                            designId,
                            CustomDesignStatus.ADDED_TO_CATALOG
                    ))
                    .orElseThrow(() ->
                            new EntityNotFoundException("Проект не найден")
                    );
        }

        if (guestAccessToken == null || guestAccessToken.isBlank()) {
            return customDesignRepository
                    .findByIdAndStatus(
                            designId,
                            CustomDesignStatus.ADDED_TO_CATALOG
                    )
                    .orElseThrow(() ->
                            new CustomDesignValidationException(
                                    "Необходимо указать токен доступа"
                            )
                    );
        }

        String tokenHash = hashGuestToken(guestAccessToken);

        return customDesignRepository
                .findByIdAndGuestTokenHash(designId, tokenHash)
                .or(() -> customDesignRepository.findByIdAndStatus(
                        designId,
                        CustomDesignStatus.ADDED_TO_CATALOG
                ))
                .orElseThrow(() ->
                        new EntityNotFoundException("Проект не найден")
                );
    }

    private String buildImagePrompt(CustomDesign design) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("""
            Create a highly realistic professional product photograph
            of a handcrafted furniture piece made from solid wood
            and epoxy resin when specified.

            The object must accurately follow these design parameters:
            """);

        prompt.append("\nCategory: ")
                .append(translateCategory(
                        design.getCategory().getName()
                ));

        prompt.append("\n\nProduct construction requirements:\n")
                .append(buildCategoryInstructions(
                        design.getCategory().getName()
                ));

        prompt.append("\nWood type: ")
                .append(translateWoodType(design.getWoodType()));

        prompt.append("\nShape: ")
                .append(translateShape(design.getShape()));

        if (design.isEpoxyEnabled()) {
            prompt.append("\nEpoxy resin: enabled");
            prompt.append("\nEpoxy color: ")
                    .append(translateEpoxyColor(design.getEpoxyColor()));
        } else {
            prompt.append("\nEpoxy resin: disabled");
            prompt.append("\nDo not use epoxy resin anywhere in the product. ");
            prompt.append("Use solid natural wood only.");
        }

        prompt.append("\nDimensions:");

        if (design.getShape() == DesignShape.ROUND) {
            prompt.append("\nDiameter: ")
                    .append(design.getDiameterCm())
                    .append(" cm");
        } else {
            prompt.append("\nLength: ")
                    .append(design.getLengthCm())
                    .append(" cm");

            if (design.getShape() != DesignShape.SQUARE) {
                prompt.append("\nWidth: ")
                        .append(design.getWidthCm())
                        .append(" cm");
            }
        }

        prompt.append("""

        Strict dimensional requirements:
        Preserve the specified dimensions and proportions.
        Do not arbitrarily change the object's size, thickness,
        shape or overall proportions.
        """);

        if (design.getHeightCm() != null) {
            String thicknessLabel = switch (
                    design.getCategory().getName().toLowerCase()
                    ) {
                case String category when category.contains("стол") ->
                        "Tabletop thickness";

                case String category when category.contains("стул") ->
                        "Chair seat thickness";

                case String category when category.contains("полк") ->
                        "Shelf board thickness";

                case String category when category.contains("час") ->
                        "Clock body thickness";

                default -> "Object thickness";
            };

            prompt.append("\n")
                    .append(thicknessLabel)
                    .append(": ")
                    .append(design.getHeightCm())
                    .append(" cm");
        }

        prompt.append("\nBackground: ")
                .append(translateBackground(design.getBackground()));

        String additionalRequirements =
                translateAdditionalRequirements(
                        design.getComment(),
                        design.getCategory().getName(),
                        design.getShape(),
                        design.isEpoxyEnabled()
                );

        if (!additionalRequirements.isBlank()) {
            prompt.append("\nAdditional design requirements:")
                    .append(additionalRequirements);
        }

        prompt.append("""

        Design accuracy requirements:
        Follow all specified design options exactly.
        Do not add unrequested decorative elements,
        structural components or accessories.
        Do not omit any specified design features.
        """);

        prompt.append("""

            Show one complete finished handcrafted object.
            Preserve realistic wood grain, natural wood texture,
            detailed craftsmanship and realistic epoxy resin.
            Premium furniture product photography, natural lighting,
            high detail, professional composition.
            No text, no logos, no watermarks.
            """);

        return prompt.toString();
    }

    private String translateWoodType(WoodType woodType) {
        return switch (woodType) {
            case OAK -> "Natural solid oak wood";
            case WALNUT -> "Natural solid American walnut wood";
            case ASH -> "Natural solid ash wood";
            case BIRCH -> "Natural solid birch wood";
            case KARAGACH -> "Natural solid elm wood";
        };
    }

    private String translateShape(DesignShape shape) {
        return switch (shape) {
            case ROUND -> "Round shape";
            case RECTANGULAR -> "Rectangular shape";
            case OVAL -> "Oval shape";
            case SQUARE -> "Square shape";
            case IRREGULAR ->
                    "Custom organic shape with natural live edges";
        };
    }

    private String translateEpoxyColor(EpoxyColor color) {
        return switch (color) {
            case TRANSPARENT ->
                    "Colorless transparent epoxy resin";

            case BLUE ->
                    "Blue-pigmented epoxy resin";

            case GREEN ->
                    "Green-pigmented epoxy resin";

            case BLACK ->
                    "Black-pigmented epoxy resin";

            case AMBER ->
                    "Amber-pigmented epoxy resin";

            case RED ->
                    "Red-pigmented epoxy resin";
        };
    }

    private String translateBackground(DesignBackground background) {
        return switch (background) {
            case INTERIOR -> "Stylish modern interior";
            case LIVING_ROOM -> "Elegant living room interior";
            case KITCHEN -> "Modern kitchen interior";
            case TERRACE -> "Outdoor terrace setting";
            case NATURE -> "Natural outdoor environment";
            case WORKSHOP -> "Woodworking workshop setting";
            case NEUTRAL -> "Clean neutral studio background";
        };
    }

    private String buildCategoryInstructions(String categoryName) {
        String category = categoryName.toLowerCase();

        if (category.contains("стол")) {
            return """
            Create a functional handcrafted furniture table.
            Include one complete tabletop with realistic thickness
            and structurally stable legs or supports.
            Follow the specified leg material and tabletop design.
            Ensure realistic furniture proportions and construction.
            Do not add extra tabletops or unnecessary supports.
            """;
        }

        if (category.contains("стул")) {
            return """
            Create one complete functional handcrafted furniture chair.
            The main wooden component must be a chair seat, not a tabletop.
            Include exactly one seat with realistic ergonomic dimensions.
            Include structurally stable legs suitable for a chair.
            Follow the specified backrest design exactly.
            If no backrest is specified, do not add one.
            Do not create a table, stool-like side table or other furniture.
            Do not add armrests unless explicitly requested.
            Ensure realistic chair proportions and functional construction.
            """;
        }

        if (category.contains("час")) {
            return """
            Create one complete functional handcrafted decorative wall clock.
            The product must be a wall-mounted clock, not a table or shelf.
            Include exactly one wooden clock body with the specified shape.
            Include exactly one clock face with the specified dial style.
            Use the specified clock hand material.
            Include realistic clock hands attached to the center of the dial.
            Preserve the specified clock dimensions and proportions.
            Do not add extra dials, numerals, clock faces or decorative elements
            that were not requested.
            Ensure the result clearly looks like a functional wall clock.
            """;
        }

        if (category.contains("полк")) {
            return """
            Create one complete functional handcrafted wall shelving unit.
            The product must consist of individual wooden shelves,
            not a tabletop or a freestanding table.
            Include exactly the specified number of shelves.
            Follow the specified shelf arrangement and mounting method.
            Ensure realistic shelf thickness and structurally stable mounting.
            Use appropriate supports or brackets only when specified.
            Preserve the specified overall dimensions and proportions.
            Do not add extra shelves, legs or unnecessary decorative elements.
            """;
        }

        return """
        Create a functional handcrafted furniture or decorative object.
        Follow the specified product category, shape and dimensions.
        Preserve realistic construction, material properties
        and functional proportions.
        Do not invent additional structural components
        or decorative elements.
        """;
    }

    private String translateEpoxyPourType(String value) {
        return switch (value.trim()) {
            case "по верхней поверхности изделия толщиной 5 мм" ->
                    "A continuous 5 mm thick epoxy resin coating "
                            + "covering the entire top surface.";

            case "по всей толщине изделия в виде одной извилистой реки, проходящей через всю длину и делящей изделие на 2 части" ->
                    "ONE_RIVER";

            case "по всей толщине изделия в виде двух извилистых несвязанных рек, проходящих через всю длину и делящих изделие на 3 примерно симметричные части" ->
                    "TWO_RIVERS";

            default -> value;
        };
    }

    private String buildEpoxyPourInstructions(
            String pourType,
            String categoryName,
            DesignShape shape
    ) {
        String surface = translateEpoxySurface(categoryName);
        boolean isTable = categoryName.toLowerCase().contains("стол");

        String divisionInstruction = isTable
                ? "Separate the solid wood into two sections."
                : "Integrate the epoxy resin naturally into the wooden surface without changing the product structure.";

        String twoRiversDivisionInstruction = isTable
                ? "Divide the solid wood into three sections."
                : "Integrate both epoxy rivers naturally into the wooden surface without changing the product structure.";
        if ("ONE_RIVER".equals(pourType)) {
            return switch (shape) {
                case ROUND ->
                        "Create one winding epoxy resin river "
                                + "with a natural, freely flowing path "
                                + "harmoniously integrated into the round "+surface+". "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + divisionInstruction;

                case RECTANGULAR ->
                        "Create one winding epoxy resin river "
                                + "with a natural, freely flowing path "
                                + "across the rectangular "+surface+". "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + divisionInstruction;

                case SQUARE ->
                        "Create one winding epoxy resin river "
                                + "with a natural, freely flowing path "
                                + "harmoniously integrated into the square "+surface+". "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + divisionInstruction;

                case OVAL ->
                        "Create one winding epoxy resin river "
                                + "with a smooth, natural flowing path "
                                + "harmoniously integrated into the oval "+surface+". "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + divisionInstruction;

                case IRREGULAR ->
                        "Create one organic winding epoxy resin river "
                                + "following the natural contours of the irregular "
                                + "wooden "+surface+". "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + divisionInstruction;
            };
        }

        if ("TWO_RIVERS".equals(pourType)) {
            return switch (shape) {
                case ROUND ->
                        "Create two separate, non-connected winding epoxy "
                                + "resin rivers with natural, freely flowing paths "
                                + "harmoniously integrated into the round "+surface+". "
                                + "Position both rivers freely and naturally across the "+surface+". "
                                + "Keep them completely separate and non-connected. "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + twoRiversDivisionInstruction;

                case RECTANGULAR ->
                        "Create two separate, non-connected winding epoxy "
                                + "resin rivers with natural, freely flowing paths "
                                + "across the rectangular "+surface+". "
                                + "Position both rivers freely and naturally across the "+surface+". "
                                + "Keep them completely separate and non-connected. "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + twoRiversDivisionInstruction;

                case SQUARE ->
                        "Create two separate, non-connected winding epoxy "
                                + "resin rivers with natural, freely flowing paths "
                                + "harmoniously integrated into the square "+surface+". "
                                + "Position both rivers freely and naturally across the "+surface+". "
                                + "Keep them completely separate and non-connected. "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + twoRiversDivisionInstruction;

                case OVAL ->
                        "Create two separate, non-connected winding epoxy "
                                + "resin rivers with smooth, natural flowing paths "
                                + "harmoniously integrated into the oval "+surface+". "
                                + "Position both rivers freely and naturally across the "+surface+". "
                                + "Keep them completely separate and non-connected. "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + twoRiversDivisionInstruction;

                case IRREGULAR ->
                        "Create two separate, non-connected organic winding "
                                + "epoxy resin rivers following the natural contours "
                                + "of the irregular wooden "+surface+". "
                                + "Position both rivers freely and naturally across the "+surface+". "
                                + "Keep them completely separate and non-connected. "
                                + "The epoxy resin must extend through the full thickness "
                                + "of the "+surface+", not just form a surface coating. "
                                + twoRiversDivisionInstruction;
            };
        }

        return pourType;
    }

    private String translateEpoxyTransparency(String value) {
        return switch (value) {
            case "кристально прозрачная" ->
                    "Maximum optical clarity with crystal-clear "
                            + "transparency. Preserve the selected "
                            + "epoxy color and its natural hue.";

            case "полупрозрачная" ->
                    "Semi-transparent epoxy resin with moderate "
                            + "light transmission. Preserve the selected "
                            + "epoxy color and its natural hue.";

            case "дымчатая" ->
                    "Smoky translucent appearance with subtle "
                            + "misty depth. Preserve the selected "
                            + "epoxy color and its natural hue.";

            case "непрозрачная" ->
                    "Fully opaque epoxy resin with no visible "
                            + "transparency. Preserve the selected "
                            + "epoxy color.";

            default -> value;
        };
    }

    private String translateEpoxyInclusion(String value) {
        return switch (value) {
            case "сухоцветы" ->
                    "Carefully arranged dried flowers fully embedded "
                            + "inside the epoxy resin, beneath its surface.";

            case "галька, кварцевый песок и ракушки" ->
                    "Decorative pebbles, quartz sand and "
                            + "seashells embedded inside the epoxy resin, "
                            + "completely beneath its surface.";

            case "карты и бутылки от дорогого алкоголя" ->
                    "Decorative playing cards and miniature premium "
                            + "alcohol bottles fully encapsulated inside "
                            + "the transparent epoxy resin. The bottles must "
                            + "lie completely flat within the resin, with "
                            + "their entire bodies and caps fully submerged "
                            + "below the epoxy surface. No part of any bottle "
                            + "or card may protrude above the resin surface. "
                            + "Create a smooth, perfectly level and glossy "
                            + "epoxy surface covering all embedded objects. "
                            + "Arrange the cards and bottles naturally and "
                            + "elegantly, with realistic proportions and "
                            + "without overlapping or distorting them.";

            case "детские игрушки" ->
                    "Small decorative children's toys embedded "
                            + "inside the epoxy resin, completely "
                            + "beneath its surface.";

            default -> value;
        };
    }

    private String translateEpoxyEffect(String value) {
        return switch (value) {
            case "моря с волнами и пеной" ->
                    "A realistic ocean effect created exclusively "
                            + "within the epoxy resin, with flowing "
                            + "blue waves and delicate white sea foam.";

            case "перламутра" ->
                    "A subtle pearlescent shimmer within the epoxy resin, "
                            + "with elegant iridescent reflections.";

            case "серебрянного металлика" ->
                    "A refined metallic silver effect within the epoxy resin, "
                            + "with soft reflective highlights.";

            case "золотого глиттера" ->
                    "A luxurious golden glitter effect within the epoxy resin, "
                            + "with fine sparkling particles.";

            default -> value;
        };
    }

    private String translateAdditionalRequirements(
            String comment,
            String categoryName,
            DesignShape shape,
            boolean epoxyEnabled
    ) {
        if (comment == null || comment.isBlank()) {
            return "";
        }

        StringBuilder requirements = new StringBuilder();
        String remainingComment = comment;

        remainingComment = extractAndTranslate(
                remainingComment,
                "Эпоксидную смолу необходимо залить ",
                value -> epoxyEnabled
                        ? buildEpoxyPourInstructions(
                        translateEpoxyPourType(value),
                        categoryName,
                        shape
                )
                        : "",
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Прозрачность эпоксидной смолы после заливки - ",
                value -> epoxyEnabled
                        ? translateEpoxyTransparency(value)
                        : "",
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Включения в эпоксидную смолу - ",
                value -> epoxyEnabled
                        ? translateEpoxyInclusion(value)
                        : "",
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект ",
                value -> epoxyEnabled
                        ? translateEpoxyEffect(value)
                        : "",
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Кромка массива - ",
                this::translateEdgeType,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Финишное покрытие массива - ",
                this::translateFinishType,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Материал ножек стола из ",
                this::translateLegMaterial,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Материал ножек стула из ",
                this::translateLegMaterial,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Вид спинки стула - ",
                this::translateChairBackrest,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Вид циферблата - ",
                this::translateClockDial,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Материал стрелок - ",
                this::translateClockHandMaterial,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Количество полок - ",
                this::translateShelfCount,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Способ крепления полок - ",
                this::translateShelfMounting,
                requirements
        );

        remainingComment = extractAndTranslate(
                remainingComment,
                "Расположение полок - ",
                this::translateShelfArrangement,
                requirements
        );

        if (!remainingComment.isBlank()) {
            requirements.append("\nUser's additional wishes: ")
                    .append(translateFreeText(remainingComment.trim()));
        }

        return requirements.toString();
    }

    private String extractAndTranslate(
            String comment,
            String prefix,
            Function<String, String> translator,
            StringBuilder requirements
    ) {
        StringBuilder remainingComment = new StringBuilder();

        for (String line : comment.split("\\R")) {
            String trimmedLine = line.trim();

            if (trimmedLine.startsWith(prefix)) {
                String value = trimmedLine.substring(prefix.length())
                        .trim()
                        .replaceFirst("\\.$", "");

                if (!value.isBlank()) {
                    String translatedValue = translator.apply(value);

                    if (translatedValue != null && !translatedValue.isBlank()) {
                        requirements.append("\n")
                                .append(translatedValue);
                    }
                }
            } else if (!trimmedLine.isBlank()) {
                if (!remainingComment.isEmpty()) {
                    remainingComment.append("\n");
                }

                remainingComment.append(trimmedLine);
            }
        }

        return remainingComment.toString();
    }

    private String translateEdgeType(String value) {
        return switch (value) {
            case "живая кромка" ->
                    "Natural live edge, preserving the original "
                            + "organic contours of the wood.";

            case "радиусная 2 мм" ->
                    "Smooth rounded 2 mm edge.";

            case "радиусная 6 мм" ->
                    "Smooth rounded 6 mm edge.";

            case "скошенная фаска 3 мм" ->
                    "Beveled 3 mm edge.";

            default -> value;
        };
    }

    private String translateFinishType(String value) {
        return switch (value) {
            case "масло" ->
                    "Natural protective wood oil finish.";

            case "масло + воск" ->
                    "Natural protective oil and wax finish.";

            case "глянцевый лак" ->
                    "High-gloss protective lacquer finish.";

            case "матовый лак" ->
                    "Matte protective lacquer finish.";

            default -> value;
        };
    }

    private String translateLegMaterial(String value) {
        return switch (value) {
            case "кованой стали" ->
                    "Forged steel legs.";

            case "хромированной стали" ->
                    "Chrome-plated steel legs.";

            case "сатинированной стали" ->
                    "Satin-finished stainless steel legs.";

            case "алюминия" ->
                    "Aluminum legs.";

            case "массива дерева" ->
                    "Solid wood legs matching the main furniture design.";

            default -> value;
        };
    }

    private String translateChairBackrest(String value) {
        return switch (value) {
            case "без спинки" ->
                    "Chair without a backrest.";

            case "гнутая цельная из хромированного металла" ->
                    "One-piece curved backrest made of chrome-plated metal.";

            case "сплошная из массива с ажурным пропилом" ->
                    "Solid wood backrest with decorative openwork cutouts.";

            case "решетчатая из дерева" ->
                    "Wooden slatted backrest.";

            case "веерная с верхней перекладиной" ->
                    "Fan-shaped wooden backrest with a top rail.";

            default -> value;
        };
    }

    private String translateClockDial(String value) {
        return switch (value) {
            case "арабские цифры" ->
                    "Clock face with Arabic numerals.";

            case "римские цифры" ->
                    "Clock face with Roman numerals.";

            case "точки" ->
                    "Clock face with dot hour markers.";

            case "палочки" ->
                    "Clock face with simple line hour markers.";

            case "без меток и знаков" ->
                    "Minimalist clock face without hour markers or numerals.";

            default -> value;
        };
    }

    private String translateClockHandMaterial(String value) {
        return switch (value) {
            case "деревянные" ->
                    "Wooden clock hands.";

            case "металлические" ->
                    "Metal clock hands.";

            default -> value;
        };
    }

    private String translateShelfMounting(String value) {
        return switch (value) {
            case "открытое крепление" ->
                    "Visible open shelf mounting.";

            case "с помощью кронштейнов" ->
                    "Shelves mounted using brackets.";

            default -> value;
        };
    }

    private String translateShelfArrangement(String value) {
        return switch (value) {
            case "горизонтальными рядами" ->
                    "Shelves arranged in horizontal rows.";

            case "лесенкой" ->
                    "Shelves arranged in a stepped, ladder-like pattern.";

            case "асимметрично" ->
                    "Shelves arranged in an asymmetrical composition.";

            default -> value;
        };
    }

    private String translateShelfCount(String value) {
        return "Create exactly " + value.trim()
                + " horizontal shelves. Do not add or remove shelves.";
    }
    private static final List<String> ADDITIONAL_REQUIREMENT_PREFIXES = List.of(
            "Эпоксидную смолу необходимо залить ",
            "Прозрачность эпоксидной смолы после заливки - ",
            "Внутри эпоксидной смолы при заливке необходимо гармонично расположить не выступающие на поверхность ",
            "Дополнительно к существующему стилю добавить на поверхность эпоксидной смолы эффект ",
            "Кромка массива - ",
            "Финишное покрытие массива - ",
            "Материал ножек стола из ",
            "Материал ножек стула из ",
            "Вид спинки стула - ",
            "Вид циферблата - ",
            "Материал стрелок - ",
            "Количество полок - ",
            "Способ крепления полок - ",
            "Расположение полок - "
    );

    private String translateCategory(String categoryName) {
        String category = categoryName.toLowerCase(Locale.ROOT);

        if (category.contains("стол")) {
            return "Handcrafted furniture table";
        }

        if (category.contains("стул")) {
            return "Handcrafted furniture chair";
        }

        if (category.contains("час")) {
            return "Handcrafted decorative wall clock";
        }

        if (category.contains("полк")) {
            return "Handcrafted wooden wall shelves";
        }

        return "Handcrafted wooden furniture or decorative object";
    }

    private String translateFreeText(String value) {
        String translated = value
                .replace(
                        "Выполнить подсветку эпоксидной смолы с использованием эпоксидной ленты",
                        "Add integrated LED strip lighting to the epoxy resin. "
                                + "The lighting must be incorporated into the resin design."
                )
                .replace(
                        "Изделие должно соответствовать стилю лофт",
                        "Design the furniture piece in an industrial loft style, "
                                + "combining natural solid wood with metal elements."
                );

        return translated;
    }

    private String buildCatalogDescription(CustomDesign design) {
        StringBuilder description = new StringBuilder();

        description.append("Материал: ")
                .append(design.getWoodType())
                .append("\nФорма: ")
                .append(design.getShape());

        if (design.getLengthCm() != null) {
            description.append("\nДлина: ")
                    .append(design.getLengthCm())
                    .append(" см");
        }

        if (design.getWidthCm() != null) {
            description.append("\nШирина: ")
                    .append(design.getWidthCm())
                    .append(" см");
        }

        if (design.getHeightCm() != null) {
            description.append("\nТолщина: ")
                    .append(design.getHeightCm())
                    .append(" см");
        }

        if (design.getDiameterCm() != null) {
            description.append("\nДиаметр: ")
                    .append(design.getDiameterCm())
                    .append(" см");
        }

        description.append("\nЭпоксидная смола: ")
                .append(design.isEpoxyEnabled() ? "Да" : "Нет");

        if (design.isEpoxyEnabled() && design.getEpoxyColor() != null) {
            description.append("\nЦвет смолы: ")
                    .append(design.getEpoxyColor());
        }

        if (design.getComment() != null && !design.getComment().isBlank()) {
            description.append("\nКомментарий: ")
                    .append(design.getComment().trim());
        }

        return description.toString();
    }

    private String translateEpoxySurface(String categoryName) {
        String category = categoryName.toLowerCase();

        if (category.contains("стол")) {
            return "tabletop";
        }

        if (category.contains("стул")) {
            return "wooden chair seat";
        }

        if (category.contains("полк")) {
            return "wooden shelf board";
        }

        if (category.contains("час")) {
            return "wooden clock body";
        }

        return "wooden surface";
    }
}
