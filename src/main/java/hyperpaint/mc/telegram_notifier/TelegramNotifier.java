package hyperpaint.mc.telegram_notifier;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.Serializable;

@Slf4j
public class TelegramNotifier {
    private final TelegramClient client;

    public TelegramNotifier(String token) {
        this.client = new OkHttpTelegramClient(token);
    }

    public void produce(String uuid, BotApiMethod<? extends Serializable> method) {
        try {
            client.execute(method);
            log.info("Message sent; uuid={}, method={}", uuid, method);
        } catch (TelegramApiException e) {
            log.error(e.toString(), e);
            log.error("Can't send message, telegram exception; uuid={}", uuid);
        }
    }
}
