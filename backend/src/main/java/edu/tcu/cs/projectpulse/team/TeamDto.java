package edu.tcu.cs.projectpulse.team;

import edu.tcu.cs.projectpulse.user.UserDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TeamDto(
        Long id,
        @NotBlank String name,
        String description,
        String websiteUrl,
        @NotNull Long sectionId,
        String sectionName,
        List<UserDto> members,
        List<UserDto> instructors
) {
    public static TeamDto from(Team t) {
        return new TeamDto(
                t.getId(),
                t.getName(),
                t.getDescription(),
                t.getWebsiteUrl(),
                t.getSection().getId(),
                t.getSection().getName(),
                t.getMembers().stream().map(UserDto::from).toList(),
                t.getInstructors().stream().map(UserDto::from).toList()
        );
    }
}
