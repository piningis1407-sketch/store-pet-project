package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.DTO.customDesign.*;
import com.iharshashkou.internetstore.entity.Category;
import com.iharshashkou.internetstore.entity.Product;
import com.iharshashkou.internetstore.entity.User;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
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
                .append(design.getCategory().getName());

        prompt.append("\nWood type: ")
                .append(design.getWoodType());

        prompt.append("\nShape: ")
                .append(design.getShape());

        if (design.isEpoxyEnabled()) {
            prompt.append("\nEpoxy resin: enabled");
            prompt.append("\nEpoxy color: ")
                    .append(design.getEpoxyColor());
        } else {
            prompt.append("\nEpoxy resin: disabled");
        }

        prompt.append("\nDimensions in centimeters:");

        prompt.append("\nLength: ")
                .append(design.getLengthCm());

        prompt.append("\nWidth: ")
                .append(design.getWidthCm());

        prompt.append("\nHeight: ")
                .append(design.getHeightCm());

        prompt.append("\nDiameter: ")
                .append(design.getDiameterCm());

        prompt.append("\nBackground: ")
                .append(design.getBackground());

        if (design.getComment() != null
                && !design.getComment().isBlank()) {
            prompt.append("\nAdditional design requirements: ")
                    .append(design.getComment());
        }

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
}
