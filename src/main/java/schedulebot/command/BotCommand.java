package schedulebot.command;

public interface BotCommand {

    String getName();

    String getDescription();

    String execute(long chatId, String argument);
}
