package org.learningfromexperience.backoffice.orders;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BackOfficeOrderRepository extends JpaRepository<BackOfficeOrder, String> {
}
