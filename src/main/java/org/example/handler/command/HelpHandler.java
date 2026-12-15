package org.example.handler.command;

import org.example.handler.ButtonHandler;
import org.example.response.DialogResponse;
import org.example.session.BotSession;

/**
 * Команда /help: показывает список команд и возвращает к выбору города
 */
public class HelpHandler implements ButtonHandler {
    /**
     * Сообщение со списком команд
     */
    private static final String HELP_MESSAGE = """
            🧭 Как пользоваться ботом
            
            Выберите город, и я помогу найти интересное место, спланировать прогулку и узнать погоду.
            Понравившиеся места можно сохранить в избранное.
            
            /start - начало работы
            /favourites — открыть избранное
            /help — показать вспомогательное сообщение
            
            Куда хотите отправиться? Напишите название города.""";

    @Override
    public DialogResponse execute(BotSession session) {
        session.requestCity();
        return new DialogResponse(HELP_MESSAGE);
    }
}