package in.sunnythedeveloper.quilbox.repo;

import in.sunnythedeveloper.quilbox.entity.QuilFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface QuilFileRepository extends JpaRepository<QuilFile, UUID> {
}
