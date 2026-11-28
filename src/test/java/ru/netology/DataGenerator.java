package ru.netology;

import com.github.javafaker.Faker;
import lombok.Value;
import java.util.Locale;

public class DataGenerator {
    private static final Faker faker = new Faker(new Locale("ru"));

    private DataGenerator() {
    }


    public static String getLogin() {
        return "vasya";
    }
    public static String getPassword() {
        return "qwerty123";
    }
    public static String getVerificationCode() {
        return "12345";
    }
    public static Card getFirstCard() {
        return new Card("92df3f1c-a033-48e6-8390-206f6b1f56c0", "5559 0000 0000 0001");
    }
    public static Card getSecondCard() {
        return new Card("0f3f5c2a-249e-4c3d-8287-09f7a039391d", "5559 0000 0000 0002");
    }

    // сумма перевода
    public static String generateAmount() {
        return String.valueOf(faker.number().numberBetween(100, 900));
    }

    @Value
    public static class Card {
        String testId;  // тестовая метка блока карты
        String number;  // номер карты для ввода в поле "Откуда"
    }
}