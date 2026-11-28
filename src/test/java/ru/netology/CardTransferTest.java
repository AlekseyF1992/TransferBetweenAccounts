package ru.netology;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;


class CardTransferTest {
    static {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);         // не предлагать сохранение паролей
        prefs.put("profile.password_manager_enabled", false);   // менеджер паролей выключен
        prefs.put("password_manager_enabled", false);           // для старых версий Chrome
        prefs.put("password_manager.leak_detection.enabled", false); // убрать предупреждение об утечке

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-save-password-bubble");

        Configuration.browserCapabilities = options;
    }

    private final LoginPage loginPage = new LoginPage();

    @Test
    @DisplayName("Should successfully transfer money between own cards")
    void shouldSuccessfulTransferBetweenOwnCards() {
        var fromCard = DataGenerator.getFirstCard();
        var toCard = DataGenerator.getSecondCard();
        String amount = DataGenerator.generateAmount();
        int amountValue = Integer.parseInt(amount);

        DashboardPage dashboard = loginPage.open()
                .login(DataGenerator.getLogin(), DataGenerator.getPassword())
                .verify(DataGenerator.getVerificationCode());

        // Проверяем баланс
        int fromBalanceBefore = dashboard.getCardBalance(fromCard.getTestId());
        int toBalanceBefore = dashboard.getCardBalance(toCard.getTestId());

        // Перевод произвольной суммы
        dashboard = dashboard.transferFromTo(fromCard, toCard, amount);

        // Проверяем дельты балансов
        dashboard.shouldHaveBalance(fromCard.getTestId(), fromBalanceBefore - amountValue)
                .shouldHaveBalance(toCard.getTestId(), toBalanceBefore + amountValue);
    }
}