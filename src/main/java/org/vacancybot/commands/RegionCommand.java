package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.service.UserService;

import java.util.ArrayList;
import java.util.List;

public class RegionCommand implements BotCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;
    private int currentPage = 0;

    private static final String[][] REGIONS = {
            {"01", "Республика Адыгея"},
            {"02", "Республика Башкортостан"},
            {"03", "Республика Бурятия"},
            {"04", "Республика Алтай"},
            {"05", "Республика Дагестан"},
            {"06", "Республика Ингушетия"},
            {"07", "Кабардино-Балкарская Республика"},
            {"08", "Республика Калмыкия"},
            {"09", "Карачаево-Черкесская Республика"},
            {"10", "Республика Карелия"},
            {"11", "Республика Коми"},
            {"12", "Республика Марий Эл"},
            {"13", "Республика Мордовия"},
            {"14", "Республика Саха (Якутия)"},
            {"15", "Республика Северная Осетия — Алания"},
            {"16", "Республика Татарстан"},
            {"17", "Республика Тыва"},
            {"18", "Удмуртская Республика"},
            {"19", "Республика Хакасия"},
            {"20", "Чеченская Республика"},
            {"21", "Чувашская Республика"},
            {"22", "Алтайский край"},
            {"23", "Краснодарский край"},
            {"24", "Красноярский край"},
            {"25", "Приморский край"},
            {"26", "Ставропольский край"},
            {"27", "Хабаровский край"},
            {"28", "Амурская область"},
            {"29", "Архангельская область"},
            {"30", "Астраханская область"},
            {"31", "Белгородская область"},
            {"32", "Брянская область"},
            {"33", "Владимирская область"},
            {"34", "Волгоградская область"},
            {"35", "Вологодская область"},
            {"36", "Воронежская область"},
            {"37", "Ивановская область"},
            {"38", "Иркутская область"},
            {"39", "Калининградская область"},
            {"40", "Калужская область"},
            {"41", "Камчатский край"},
            {"42", "Кемеровская область"},
            {"43", "Кировская область"},
            {"44", "Костромская область"},
            {"45", "Курганская область"},
            {"46", "Курская область"},
            {"47", "Ленинградская область"},
            {"48", "Липецкая область"},
            {"49", "Магаданская область"},
            {"50", "Московская область"},
            {"51", "Мурманская область"},
            {"52", "Нижегородская область"},
            {"53", "Новгородская область"},
            {"54", "Новосибирская область"},
            {"55", "Омская область"},
            {"56", "Оренбургская область"},
            {"57", "Орловская область"},
            {"58", "Пензенская область"},
            {"59", "Пермский край"},
            {"60", "Псковская область"},
            {"61", "Ростовская область"},
            {"62", "Рязанская область"},
            {"63", "Самарская область"},
            {"64", "Саратовская область"},
            {"65", "Сахалинская область"},
            {"66", "Свердловская область"},
            {"67", "Смоленская область"},
            {"68", "Тамбовская область"},
            {"69", "Тверская область"},
            {"70", "Томская область"},
            {"71", "Тульская область"},
            {"72", "Тюменская область"},
            {"73", "Ульяновская область"},
            {"74", "Челябинская область"},
            {"75", "Забайкальский край"},
            {"76", "Ярославская область"},
            {"77", "Москва"},
            {"78", "Санкт-Петербург"},
            {"79", "Еврейская автономная область"},
            {"80", "Донецкая Народная Республика"},
            {"81", "Луганская Народная Республика"},
            {"82", "Республика Крым"},
            {"83", "Ненецкий автономный округ"},
            {"84", "Херсонская область"},
            {"85", "Запорожская область"},
            {"86", "Ханты-Мансийский автономный округ"},
            {"87", "Чукотский автономный округ"},
            {"89", "Ямало-Ненецкий автономный округ"},
            {"92", "Севастополь"}
    };

    public RegionCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        showRegionsPage(request, 0);
    }

    public void showRegionsPage(UserRequest request, int page) {
        int start = page * 10;
        int end = Math.min(start + 10, REGIONS.length);

        List<InlineKeyboardRow> rows = new ArrayList<>();

        for (int i = start; i < end; i++) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(REGIONS[i][1])
                    .callbackData("REGION_" + REGIONS[i][0])
                    .build();
            rows.add(new InlineKeyboardRow(button));
        }

        InlineKeyboardRow navRow = new InlineKeyboardRow();
        if (page > 0) {
            navRow.add(InlineKeyboardButton.builder()
                    .text("◀ Предыдущие")
                    .callbackData("REGION_PAGE_" + (page - 1))
                    .build());
        }
        if (end < REGIONS.length) {
            navRow.add(InlineKeyboardButton.builder()
                    .text("Следующие ▶")
                    .callbackData("REGION_PAGE_" + (page + 1))
                    .build());
        }

        if (!navRow.isEmpty()) {
            rows.add(navRow);
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Выберите регион:")
                .replyMarkup(keyboard)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
