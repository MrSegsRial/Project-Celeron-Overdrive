package dev.mrsegsrial.overdrive;

import dev.mrsegsrial.overdrive.core.Bootstrap;
import dev.mrsegsrial.overdrive.watchdog.Watchdog;
import net.minecraft.command.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

final class BenchmarkCommand extends CommandBase {
    private final Watchdog watchdog;
    BenchmarkCommand(Watchdog watchdog) { this.watchdog = watchdog; }

    @Override public String func_71517_b() { return "overdrive"; }
    @Override public int func_82362_a() { return 2; }
    @Override public String func_71518_a(ICommandSender sender) {
        return "/overdrive start [1-3600] | stop | status";
    }

    @Override public void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args)
            throws CommandException {
        String reply;
        if (args.length == 1 && "stop".equals(args[0])) reply = watchdog.finish("manual stop");
        else if (args.length == 1 && "status".equals(args[0])) reply = watchdog.status();
        else if ((args.length == 1 || args.length == 2) && "start".equals(args[0])) {
            int seconds = Bootstrap.settings.benchmarkSeconds;
            if (args.length == 2) {
                try { seconds = Integer.parseInt(args[1]); }
                catch (NumberFormatException e) { throw new WrongUsageException(func_71518_a(sender)); }
            }
            reply = watchdog.start(seconds);
        } else throw new WrongUsageException(func_71518_a(sender));
        sender.func_145747_a(new TextComponentString("[WATCHDOG] " + reply));
    }
}
