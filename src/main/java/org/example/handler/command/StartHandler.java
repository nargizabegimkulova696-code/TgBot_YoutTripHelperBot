package org.example.handler.command;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.response.GuideText;
import org.example.session.BotSession;

/**
 * Команда /start: начинает диалог заново - сбрасывает город и просит выбрать новый
 */
public class StartHandler implements ButtonHandler {
    /**
     * Тексты для взаимодействия бота с пользователем
     */
    private final GuideText guideText = new GuideText();


    @Override
    public DialogResponse execute(BotSession session) {
        session.requestCity();
        return new DialogResponse(guideText.welcome());
    }
}
