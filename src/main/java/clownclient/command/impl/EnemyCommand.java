package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.manager.EnemyManager;
import clownclient.util.ChatUtil;

public class EnemyCommand extends Command {
    public EnemyCommand() { super("enemy"); }
    @Override public String getSyntax() { return "enemy <add/remove/clear> <nick>"; }
    @Override public String getDescription() { return "Enemy manager."; }
    @Override public void runCommand(String[] args) {
        if (args.length == 0) { ChatUtil.error("Usage: " + getSyntax()); return; }
        if (args[0].equalsIgnoreCase("add") && args.length > 1) {
            if (EnemyManager.addEnemy(args[1])) ChatUtil.message("§cAdded to §7enemys §7list.");
            else ChatUtil.error(args[1] + " is already on the list.");
        } else if (args[0].equalsIgnoreCase("remove") && args.length > 1) {
            if (EnemyManager.removeEnemy(args[1])) ChatUtil.message("§cRemoved from §7enemys §7list.");
            else ChatUtil.error(args[1] + " is not on the list.");
        } else if (args[0].equalsIgnoreCase("clear")) {
            EnemyManager.clear();
            ChatUtil.message("§cEnemys §7list clear.");
        } else if (args[0].equalsIgnoreCase("all")) {
            ChatUtil.message(String.join(", ", EnemyManager.getEnemies()));
        } else {
            ChatUtil.error("Usage: " + getSyntax());
        }
    }
}
