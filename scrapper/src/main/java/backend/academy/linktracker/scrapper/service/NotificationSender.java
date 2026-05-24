package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.LinkUpdate;

public interface NotificationSender {
    void sendUpdate(LinkUpdate update);
}
