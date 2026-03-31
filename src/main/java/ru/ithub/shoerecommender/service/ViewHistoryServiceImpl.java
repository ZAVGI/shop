package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.model.ViewHistory;
import ru.ithub.shoerecommender.repository.ViewHistoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ViewHistoryServiceImpl implements ViewHistoryService {

    private final ViewHistoryRepository viewHistoryRepository;

    @Override
    @Transactional
    public void recordView(User user, Shoe shoe) {
        ViewHistory view = new ViewHistory();
        view.setUser(user);
        view.setShoe(shoe);
        viewHistoryRepository.save(view);
    }

    @Override
    public List<ViewHistory> getHistory(User user) {
        return viewHistoryRepository.findByUserOrderByViewedAtDesc(user);
    }
}
