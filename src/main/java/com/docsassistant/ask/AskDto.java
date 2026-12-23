package com.docsassistant.ask;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AskDto {

    private AskDto() {}

    public record AskRequest(@NotBlank String project, @NotBlank @Size(max = 500) String question) { }

    public record AskResponse(String answer) { }
}
