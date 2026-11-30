package org.example.task5.fakeProviders;

import org.example.command.city.City;
import org.example.command.city.CityProvider;

import java.io.IOException;

public class FakeCityProvider implements CityProvider {
    public City getInfo(String city) throws IOException {
        switch (city) {
            case "еда", "культура", "развлечения" -> {
                throw new IOException("Это не город");
            }

            case "Суздаль" -> {
                return new City("", "Суздаль", "", "", "", "", "");
            }

            case "Орск" -> {
                return new City("", "Орск", "город в Оренбургской области РФ",
                        "", "185 362", "", "");
            }

            case "Москва" -> {
                return new City("", "Москва", "", "", "", "", "");
            }

            case "Екатеринбург" -> {
                return new City("", "Екатеринбург", "", "", "", "", "");
            }

            case "Ижевск" -> {
                return new City("", "Ижевск", "", "", "", "", "");
            }

            case "Казань" -> {
                return new City("", "Казань", "", "", "", "", "");
            }

            default -> {
                return new City("", "", "", "", "", "", "");
            }
        }
    }
}
