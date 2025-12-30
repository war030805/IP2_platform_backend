package be.kdg.platformbackend.cosmetic.application;

import be.kdg.platformbackend.cosmetic.api.dto.EquippedCosmeticItemDto;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItemId;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmetic;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmeticRepository;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CosmeticServiceTest {
    private CosmeticService sut;

    @Mock
    private CosmeticRepository cosmeticRepository;

    @Mock
    private FacadeUserService facadeUserService;

    @Mock
    private FacadeFindByIdOptionalUserService findByIdOptionalUserService;

    @Mock
    private UserCosmeticRepository userCosmeticRepository;

    private UserId userId;
    private UUID cosmeticId;
    private CosmeticItem cosmeticItem;

    @BeforeEach
    void setUp() {
        sut = new CosmeticService(cosmeticRepository, findByIdOptionalUserService, facadeUserService, userCosmeticRepository);
        userId = new UserId(UUID.randomUUID());
        cosmeticId = UUID.randomUUID();
        cosmeticItem = mock(CosmeticItem.class);
    }

    @Test
    void purchaseCosmeticItem_ShouldSaveItemAndSubtractPoints() {
        // Arrange
        when(cosmeticItem.getPrice()).thenReturn(100);
        when(cosmeticItem.getItemId()).thenReturn(new CosmeticItemId(cosmeticId));
        when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.of(mock(User.class)));
        when(cosmeticRepository.findById(cosmeticId)).thenReturn(Optional.of(cosmeticItem));
        when(userCosmeticRepository.existsByIdUserIdAndIdCosmeticItemId(cosmeticId, userId)).thenReturn(false);

        // Act
        sut.purchaseCosmeticItem(userId, cosmeticId);

        // Assert
        verify(facadeUserService).subtractPoints(userId, 100);
        verify(userCosmeticRepository).save(argThat(userCosmetic ->
                userCosmetic.getUserId().equals(userId) &&
                        userCosmetic.getCosmeticItemId().equals(new CosmeticItemId(cosmeticId))
        ));
    }

    @Test
    void purchaseCosmeticItem_AlreadyOwned_ShouldThrowException() {
        // Arrange
        when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.of(mock(User.class)));
        when(cosmeticRepository.findById(cosmeticId)).thenReturn(Optional.of(cosmeticItem));
        when(userCosmeticRepository.existsByIdUserIdAndIdCosmeticItemId(cosmeticId, userId)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                sut.purchaseCosmeticItem(userId, cosmeticId)
        );
        verify(facadeUserService, never()).subtractPoints(any(), anyInt());
    }

    @Test
    void equipCosmeticItem_ShouldUnequipOthersOfSameType() {
        // Arrange
        when(cosmeticItem.getCosmeticType()).thenReturn(CosmeticType.FRAME);

        UserCosmetic targetItem = mock(UserCosmetic.class);
        UserCosmetic alreadyEquippedItem = mock(UserCosmetic.class);

        when(findByIdOptionalUserService.findByIdOptional(userId))
                .thenReturn(Optional.of(mock(User.class)));
        when(cosmeticRepository.findById(cosmeticId))
                .thenReturn(Optional.of(cosmeticItem));
        when(userCosmeticRepository
                .findByIdUserIdAndIdCosmeticItemId(userId, cosmeticId))
                .thenReturn(targetItem);
        when(userCosmeticRepository
                .findByUserIdAndType(userId, CosmeticType.FRAME))
                .thenReturn(List.of(alreadyEquippedItem));

        // Act
        sut.equipCosmeticItem(userId, cosmeticId);

        // Assert
        verify(alreadyEquippedItem).unequip();
        verify(targetItem).equip();
        verify(userCosmeticRepository, times(2)).save(any());
    }

    @Test
    void equipCosmeticItem_UserNotFound_ShouldThrowException() {
        // Arrange
        when(findByIdOptionalUserService.findByIdOptional(userId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                sut.equipCosmeticItem(userId, cosmeticId)
        );
    }

    @Test
    void getEquippedItemsByUserId_ShouldReturnMappedDtos_WhenItemsExist() {
        // Arrange
        UUID rawUserId = UUID.randomUUID();
        UserId userIdObj = new UserId(rawUserId);

        UserCosmetic mockUserCosmetic = mock(UserCosmetic.class);
        when(mockUserCosmetic.getCosmeticItemId())
                .thenReturn(new CosmeticItemId(cosmeticId));

        CosmeticItem fullItem = mock(CosmeticItem.class);
        var mockStyle = mock(
                be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticStyle.class);

        when(fullItem.getItemId()).thenReturn(new CosmeticItemId(cosmeticId));
        when(fullItem.getName()).thenReturn("Super Frame");
        when(fullItem.getCosmeticType()).thenReturn(CosmeticType.FRAME);
        when(fullItem.getStyle()).thenReturn(mockStyle);
        when(mockStyle.getImageUrl()).thenReturn("http://image.png");
        when(mockStyle.getPrimaryColor()).thenReturn("#FF0000");

        when(findByIdOptionalUserService.findByIdOptional(any()))
                .thenReturn(Optional.of(mock(User.class)));
        when(userCosmeticRepository.findEquippedByUserId(userIdObj))
                .thenReturn(List.of(mockUserCosmetic));
        when(cosmeticRepository.findById(cosmeticId))
                .thenReturn(Optional.of(fullItem));

        // Act
        List<EquippedCosmeticItemDto> result =
                sut.getEquippedItemsByUserId(rawUserId);

        // Assert
        assertEquals(1, result.size());
        EquippedCosmeticItemDto dto = result.getFirst();
        assertEquals("Super Frame", dto.name());
        assertEquals("#FF0000", dto.primaryColor());
        assertEquals("http://image.png", dto.imageUrl());
        assertTrue(dto.equipped());
    }

    @Test
    void getEquippedItemsByUserId_ShouldReturnEmptyList_WhenNoItemsEquipped() {
        // Arrange
        UUID randomId = UUID.randomUUID();

        when(findByIdOptionalUserService.findByIdOptional(any()))
                .thenReturn(Optional.of(mock(User.class)));
        when(userCosmeticRepository.findEquippedByUserId(any()))
                .thenReturn(List.of());

        // Act
        List<EquippedCosmeticItemDto> result =
                sut.getEquippedItemsByUserId(randomId);

        // Assert
        assertTrue(result.isEmpty());
        verify(cosmeticRepository, never()).findById(any());
    }

    @Test
    void getEquippedItemsByUserId_ShouldThrowException_WhenItemDetailsMissing() {
        // Arrange
        UUID rawUserId = UUID.randomUUID();

        UserCosmetic mockUserCosmetic = mock(UserCosmetic.class);
        when(mockUserCosmetic.getCosmeticItemId())
                .thenReturn(new CosmeticItemId(cosmeticId));

        when(findByIdOptionalUserService.findByIdOptional(any()))
                .thenReturn(Optional.of(mock(User.class)));
        when(userCosmeticRepository.findEquippedByUserId(any()))
                .thenReturn(List.of(mockUserCosmetic));
        when(cosmeticRepository.findById(cosmeticId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                sut.getEquippedItemsByUserId(rawUserId)
        );
    }
}