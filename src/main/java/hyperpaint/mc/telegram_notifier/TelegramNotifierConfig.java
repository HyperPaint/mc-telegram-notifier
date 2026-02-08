package hyperpaint.mc.telegram_notifier;

import lombok.Data;

@Data
public class TelegramNotifierConfig {
    private String telegramBotToken;
    private String telegramChatId;
}
