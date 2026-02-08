package hyperpaint.mc.telegram_notifier;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.*;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class TelegramNotifierMod implements ModInitializer {
    private static ExecutorService executor;

    private static @Getter TelegramNotifierConfig telegramNotifierConfig;
    private static @Getter TelegramNotifier telegramNotifier;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(TelegramNotifierMod::start);
        ServerLifecycleEvents.SERVER_STOPPED.register(TelegramNotifierMod::stop);

        File file = new File(FabricLoader.getInstance().getConfigDir() + "/telegram-notifier/config.yaml");

        try {
            log.debug("Started: load config; path=\"{}\"", file.getAbsolutePath());

            if (!file.getParentFile().exists()) {
                if (!file.getParentFile().mkdirs()) {
                    throw new IOException("Can't make directories for file \"%s\", check your permissions".formatted(file.getParentFile()));
                }
            }

            if (!file.exists()) {
                log.info("Config file not exists, saving default");

                try (InputStream inputStream = TelegramNotifierConfig.class.getClassLoader().getResourceAsStream(file.getName());) {
                    if (inputStream == null) {
                        throw new IOException("Can't read resource \"%s\", check your resources".formatted(file.getName()));
                    }

                    try (OutputStream outputStream = new FileOutputStream(file)) {
                        outputStream.write(inputStream.readAllBytes());
                    }
                } catch (IOException e) {
                    throw new IOException("Can't write config to file \"%s\", check your permissions".formatted(file), e);
                }
            }

            try (FileInputStream inputStream = new FileInputStream(file)) {
                final Yaml yaml = new Yaml(new Constructor(TelegramNotifierConfig.class, new LoaderOptions()));
                telegramNotifierConfig = yaml.loadAs(inputStream, TelegramNotifierConfig.class);
            } catch (IOException e) {
                throw new IOException("Can't read config from file \"%s\", check your permissions".formatted(file), e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            log.debug("Finished: load config; path=\"{}\"", file.getAbsolutePath());
        }
    }

    private static void start(MinecraftServer minecraftServer) {
        executor = Executors.newSingleThreadExecutor();
        telegramNotifier = new TelegramNotifier(telegramNotifierConfig.getTelegramBotToken());
    }

    private static void stop(MinecraftServer minecraftServer) {
        executor.shutdown();
    }

    public static void playerJoined(String username) {
        executor.execute(() -> telegramNotifier.produce(UUID.randomUUID().toString(), SendMessage.builder().chatId(telegramNotifierConfig.getTelegramChatId()).text(username + " зашёл в игру!").build()));
    }

    public static void playerLeft(String username) {
        executor.execute(() -> telegramNotifier.produce(UUID.randomUUID().toString(), SendMessage.builder().chatId(telegramNotifierConfig.getTelegramChatId()).text(username + " вышел из игры...").build()));
    }
}
