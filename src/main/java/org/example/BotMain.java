package org.example;

import org.example.cityLoader.CityLoader;
import org.example.cityLoader.CsvCityLoader;
import org.example.command.city.CityProvider;
import org.example.command.city.WikimediaRestCity;
import org.example.command.places.GeoapifyPlaces;
import org.example.command.places.PlacesProvider;
import org.example.command.weather.OpenMeteoWeather;
import org.example.platform.DiscordBot;
import org.example.platform.TgBot;
import org.example.server.CityServer;
import org.example.server.FavouritesService;
import org.example.server.ReminderService;
import org.example.server.TripServer;
import org.example.storage.favourites.UserFavouriteRepository;
import org.example.storage.favourites.UserFavouriteStorage;
import org.example.storage.places.UserPlaceRepository;
import org.example.storage.places.UserPlaceStorage;
import org.example.storage.plans.TripPlanRepository;
import org.example.storage.plans.TripPlanStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Clock;
import java.time.ZoneId;

/**
 * Точка входа в программу для запуска ботов в Telegram и Discord
 */
public class BotMain {
    /**
     * Вывод ошибок, которые могли возникнуть при инициализации бота
     */
    private static final Logger LOG = LoggerFactory.getLogger("BotMain");

    /**
     * Точка запуска программы
     */
    public static void main(String[] args) {
        new BotMain().run();
    }

    /**
     * Загружает настройки и запускает ботов
     */
    private void run() {
        ConfigBot config = new ConfigBot();

        // получаем из настроек имя и токены
        String botName = config.getBotName();
        String tgBotToken = config.getBotToken();
        String discordBotToken = config.getDiscordToken();
        String geoApiKey = config.getGeoapifyKey();

        CityLoader cityLoader = new CsvCityLoader();

        try {
            CityProvider catalog = cityLoader.load();
            CityServer cityServer = new CityServer(new WikimediaRestCity(), catalog);

            // задаём общий адрес базы и создаём источник мест
            String databaseUrl = "jdbc:sqlite:places.db";
            PlacesProvider placesProvider = new GeoapifyPlaces(geoApiKey);

            if (botName == null || botName.isBlank() || tgBotToken == null || tgBotToken.isBlank()) {
                LOG.warn("Бот Telegram пропущен: не указано имя или токен");
            } else {
                // создаём логику с отдельными сессиями для Telegram
                BotLogic tgBotLogic = createBotLogic(
                        cityServer, placesProvider, databaseUrl, "telegram");
                // подключаем напоминания для этой платформы
                TripPlanRepository plans = new TripPlanStorage(databaseUrl, "telegram");
                ReminderService reminders = new ReminderService(plans, Clock.system(ZoneId.of("Asia/Yekaterinburg")));
                TgBot helperTripBot = new TgBot(botName, tgBotToken, reminders, tgBotLogic);

                // подключаем бота к Telegram
                helperTripBot.start();
            }

            if (discordBotToken == null || discordBotToken.isBlank()) {
                LOG.warn("Бот Discord пропущен: не указан токен");
            } else {
                // создаём логику с отдельными сессиями для Discord
                BotLogic discordBotLogic = createBotLogic(
                        cityServer, placesProvider, databaseUrl, "discord");
                // подключаем напоминания для этой платформы
                TripPlanRepository plans = new TripPlanStorage(databaseUrl, "discord");
                ReminderService reminders = new ReminderService(plans, Clock.system(ZoneId.of("Asia/Yekaterinburg")));
                DiscordBot discordBot = new DiscordBot(discordBotToken, discordBotLogic, reminders);

                // подключаем бота к Discord
                discordBot.start();
            }
        } catch (IOException e) {
            LOG.error("Не удалось прочитать файлы и в связи с этим запустить бота", e);
        }
    }

    /**
     * Создаёт логику бота с хранилищами выбранной платформы
     *
     * @param cityServer     сервис информации о городах
     * @param placesProvider источник мест
     * @param databaseUrl    JDBC-адрес базы данных
     * @param platform       идентификатор платформы
     * @return логика бота для выбранной платформы
     */
    private BotLogic createBotLogic(CityServer cityServer, PlacesProvider placesProvider,
                                    String databaseUrl, String platform) {
        UserPlaceRepository userPlaceStorage = new UserPlaceStorage(databaseUrl, platform);
        UserFavouriteRepository favouriteRepository = new UserFavouriteStorage(databaseUrl, platform);

        TripServer tripServer = new TripServer(placesProvider, userPlaceStorage);
        FavouritesService favouritesService = new FavouritesService(favouriteRepository);

        return new BotLogic(cityServer, tripServer, favouritesService, new OpenMeteoWeather());
    }
}