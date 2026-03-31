package ru.ithub.shoerecommender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.model.ViewHistory;

import java.util.List;

@Repository
public interface ViewHistoryRepository extends JpaRepository<ViewHistory, Long> {

    List<ViewHistory> findByUserOrderByViewedAtDesc(User user);

    List<ViewHistory> findByUser(User user);

    long countByUserId(Long userId);
}
