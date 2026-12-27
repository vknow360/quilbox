package in.sunnythedeveloper.quilbox.entity.dto;

import java.io.InputStream;

public record QuilFileDownload (QuilFileMetadata metadata, InputStream in){
}
