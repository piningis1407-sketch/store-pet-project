package com.iharshashkou.internetstore.service.customDesign;

import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
import com.iharshashkou.internetstore.exception.CustomDesignValidationException;
import com.iharshashkou.internetstore.repository.CustomDesignRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomDesignServiceGetImageTest {

    @Mock
    private CustomDesignRepository customDesignRepository;

    @Mock
    private CustomDesignImageStorageService imageStorageService;

    @InjectMocks
    private CustomDesignService customDesignService;

    @Test
    void getImage_withAdmin_returnsImageFromStorage() {
        Long designId = 5L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .imageUrl("/api/custom-designs/5/image")
                .build();

        byte[] expectedImage = {1, 2, 3};

        when(customDesignRepository.findById(designId))
                .thenReturn(Optional.of(design));

        when(imageStorageService.getImage(designId))
                .thenReturn(expectedImage);

        byte[] result = customDesignService.getImage(
                designId,
                null,
                null,
                true
        );

        assertArrayEquals(expectedImage, result);

        verify(customDesignRepository).findById(designId);
        verify(imageStorageService).getImage(designId);
    }

    @Test
    void getImage_withOwner_returnsImageFromStorage() {
        Long designId = 5L;
        Long userId = 10L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .imageUrl("/api/custom-designs/5/image")
                .build();

        byte[] expectedImage = {1, 2, 3};

        when(customDesignRepository.findByIdAndUser_Id(designId, userId))
                .thenReturn(Optional.of(design));

        when(imageStorageService.getImage(designId))
                .thenReturn(expectedImage);

        byte[] result = customDesignService.getImage(
                designId,
                userId,
                null,
                false
        );

        assertArrayEquals(expectedImage, result);

        verify(customDesignRepository).findByIdAndUser_Id(designId, userId);
        verify(imageStorageService).getImage(designId);
    }

    @Test
    void getImage_withAnotherUser_throwsEntityNotFoundException() {
        Long designId = 5L;
        Long userId = 20L;

        when(customDesignRepository.findByIdAndUser_Id(designId, userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> customDesignService.getImage(
                        designId,
                        userId,
                        null,
                        false
                )
        );

        verify(customDesignRepository).findByIdAndUser_Id(designId, userId);
        verifyNoInteractions(imageStorageService);
    }

    @Test
    void getImage_withValidGuestToken_returnsImageFromStorage() {
        Long designId = 5L;
        String guestToken = "valid-guest-token";

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .imageUrl("/api/custom-designs/5/image")
                .build();

        byte[] expectedImage = {1, 2, 3};

        when(customDesignRepository.findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        )).thenReturn(Optional.of(design));

        when(imageStorageService.getImage(designId))
                .thenReturn(expectedImage);

        byte[] result = customDesignService.getImage(
                designId,
                null,
                guestToken,
                false
        );

        assertArrayEquals(expectedImage, result);

        verify(customDesignRepository).findByIdAndGuestTokenHash(
                eq(designId),
                anyString()
        );
        verify(imageStorageService).getImage(designId);
    }

    @Test
    void getImage_withoutGuestToken_throwsValidationException() {
        assertThrows(
                CustomDesignValidationException.class,
                () -> customDesignService.getImage(
                        5L,
                        null,
                        null,
                        false
                )
        );

        verify(customDesignRepository).findByIdAndStatus(
                5L,
                CustomDesignStatus.ADDED_TO_CATALOG
        );
        verifyNoInteractions(imageStorageService);
    }

    @Test
    void getImage_withoutGeneratedImage_throwsEntityNotFoundException() {
        Long designId = 5L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .imageUrl(null)
                .build();

        when(customDesignRepository.findById(designId))
                .thenReturn(Optional.of(design));

        assertThrows(
                EntityNotFoundException.class,
                () -> customDesignService.getImage(
                        designId,
                        null,
                        null,
                        true
                )
        );

        verify(customDesignRepository).findById(designId);
        verifyNoInteractions(imageStorageService);
    }

}
