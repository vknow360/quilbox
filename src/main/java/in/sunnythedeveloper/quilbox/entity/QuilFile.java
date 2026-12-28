package in.sunnythedeveloper.quilbox.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "quil_files")
public class QuilFile {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    @Getter
    private UUID id;

    @Getter
    @Setter
    @Column(nullable = false)
    private String filename;

    @Getter
    @Setter
    @Column(nullable = false, unique = true)
    private String storageKey;

    @Getter
    @Setter
    @Column(nullable = false)
    private Long contentSize;

    @Getter
    @Setter
    @Column(nullable = false)
    private String contentType;

    @Getter
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
