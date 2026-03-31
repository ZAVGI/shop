package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.model.ViewHistory;

import java.util.List;

public interface ViewHistoryService {

    void recordView(User user, Shoe shoe);

    List<ViewHistory> getHistory(User user);
}
