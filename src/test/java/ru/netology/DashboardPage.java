package ru.netology;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {
    private final ElementsCollection cards = $$(".list__item div");
    private final String balanceStart = "баланс: ";
    private final String balanceFinish = " р.";

    public int getCardBalance(String id) {
        // дожидаемся, что появился список карт
        cards.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(10));

        for (SelenideElement card : cards) {
            if (id.equals(card.getAttribute("data-test-id"))) {
                return extractBalance(card.getText());
            }
        }
        throw new IllegalStateException("Не найдена карта с data-test-id: " + id
                + ". Фактические метки на странице: " + cards.attributes("data-test-id"));
    }

    // ждём, пока баланс карты станет ожидаемым

    public DashboardPage shouldHaveBalance(String id, int expectedBalance) {
        cardById(id).shouldHave(
                Condition.text(balanceStart + expectedBalance + balanceFinish),
                Duration.ofSeconds(10));
        return this;
    }

    //выбор карты для пополнения по тестовой метке

    public TransferPage selectCardForDeposit(String id) {
        SelenideElement depositButton = cardById(id).$("[data-test-id='action-deposit']");

        // обычный клик
        depositButton.click();

        // пробуем JS-клик
        if (!transferPageOpenedQuickly()) {
            System.out.println("DIAG: клик «Пополнить» не открыл страницу перевода, делаю JS-клик");
            depositButton.click(ClickOptions.usingJavaScript());
        }

        // ждём маркер страницы перевода
        // Если не открылась получаем ошибку с понятным текстом и скриншотом
        $("h1").shouldHave(Condition.text("Пополнение карты"), Duration.ofSeconds(15));
        return new TransferPage();
    }

    // перевод с карты на карту

    public DashboardPage transferFromTo(DataGenerator.Card fromCard, DataGenerator.Card toCard, String amount) {
        return selectCardForDeposit(toCard.getTestId())
                .transfer(fromCard.getNumber(), amount);
    }

    private boolean transferPageOpenedQuickly() {
        try {
            $("h1").shouldHave(Condition.text("Пополнение карты"), Duration.ofSeconds(3));
            return true;
        } catch (UIAssertionError e) {
            return false;
        }
    }

    private SelenideElement cardById(String id) {
        return cards.findBy(Condition.attribute("data-test-id", id));
    }

    private int extractBalance(String text) {
        var start = text.indexOf(balanceStart);
        var finish = text.indexOf(balanceFinish);
        var value = text.substring(start + balanceStart.length(), finish);
        return Integer.parseInt(value);
    }
}