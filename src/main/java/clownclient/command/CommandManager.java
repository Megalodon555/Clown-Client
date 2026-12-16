package clownclient.command;

import clownclient.command.impl.*;
import clownclient.util.ChatUtil;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/** Port of ADjaskdJZjdf. Internal commands are typed in chat with a leading '.' (original syntax).
 *  Intentionally NO .login command: the original's session/alt login was tied to its HWID
 *  authorisation flow, which is removed entirely in this rebuild. */
public class CommandManager {
    private static CommandManager instance;
    private final List<Command> commands = new ArrayList<>();

    public static CommandManager getInstance() {
        if (instance == null) instance = new CommandManager();
        return instance;
    }

    public CommandManager() {
        addCommands();
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.register(getInstance());
    }

    private void addCommands() {
        commands.add(new HelpCommand());
        commands.add(new HacksCommand());
        commands.add(new SayCommand());
        commands.add(new VClipCommand());
        commands.add(new EnemyCommand());
        commands.add(new XrayCommand());
        commands.add(new KeyCommand());
        commands.add(new EffectCommand());
        commands.add(new PlayerFindCommand());
    }

    public List<Command> getCommands() { return commands; }

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        String msg = event.getMessage();
        if (msg != null && msg.startsWith(".")) {
            event.setCanceled(true);
            runCommands(msg.substring(1).trim());
        }
    }

    public void runCommands(String input) {
        if (input == null || input.isEmpty()) return;
        String[] parts = input.split("\\s+");
        String name = parts[0];
        String[] args = new String[Math.max(0, parts.length - 1)];
        System.arraycopy(parts, 1, args, 0, args.length);
        for (Command cmd : commands) {
            if (cmd.getCommand().equalsIgnoreCase(name)) {
                cmd.runCommand(args);
                return;
            }
        }
        ChatUtil.error("Cannot resolve internal command: " + name);
    }
}
