package in.sunnythedeveloper.quilbox.entity.dto;

import java.util.UUID;

public record QuilFileMetadata (
        UUID id,
        String filename,
        String contentType,
        Long contentSize
        ) {}
