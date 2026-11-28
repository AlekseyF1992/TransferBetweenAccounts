package ru.netology;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import java.time.Duration;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {

    private final ElementsCollection cards = $$(".list__item div");
    private final String balanceStart = "баланс: ";
    private final String balanceFinish = " р.";

    // перебираем все карты и находим по тестовой метке
    public int getCardBalance(String id) {
        // дожидаемся, что список карт отобразился
        cards.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(10));

        for (SelenideElement card : cards) {
            if (id.equals(card.getAttribute("data-test-id"))) {
                return extractBalance(card.getText());
            }
        }
        throw new IllegalStateException("Не найдена карта с data-test-id: " + id
                + ". Фактические метки на странице: " + cards.attributes("data-test-id"));
    }

    public DashboardPage shouldHaveBalance(String id, int expectedBalance) {
        cardById(id).shouldHave(
                Condition.text(balanceStart + expectedBalance + balanceFinish),
                Duration.ofSeconds(10));
        return this;
    }

    // выбор карты для пополнения по тестовой метке
    public TransferPage selectCardForDeposit(String id) {
        cardById(id)
                .$("[data-test-id='action-deposit']")
                .click();
        return new TransferPage();
    }

    // перевод с карты на карту на произвольную сумму
    public DashboardPage transferFromTo(DataGenerator.Card fromCard, DataGenerator.Card toCard, String amount) {
        return selectCardForDeposit(toCard.getTestId())
                .transfer(fromCard.getNumber(), amount);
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