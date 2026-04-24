package com.supportbrain.repository;

import com.supportbrain.entity.AccountTone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface AccountToneRepository extends JpaRepository<AccountTone, UUID> {
}
