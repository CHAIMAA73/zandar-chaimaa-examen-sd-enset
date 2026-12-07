package ma.enset.transferservice.query.repositories;

import ma.enset.transferservice.common.enums.TransferStatus;
import ma.enset.transferservice.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);
    List<Transfer> findByStatus(TransferStatus status);
}