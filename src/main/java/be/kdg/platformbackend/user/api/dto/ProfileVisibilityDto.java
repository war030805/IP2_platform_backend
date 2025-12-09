package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.user.domain.ProfileVisibility;

public record ProfileVisibilityDto(
        ProfileVisibility statistics,
        ProfileVisibility achievements,
        ProfileVisibility progress
) {

}
