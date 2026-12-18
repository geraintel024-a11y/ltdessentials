package ru.lt.ltdessentials.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import ru.lt.ltdessentials.LTEssentials;
import ru.lt.ltdessentials.data.PlayerDataStore;
import ru.lt.ltdessentials.permissions.PermissionManager;

import java.util.Locale;

public final class EssentialsCommands {
    private static ServerPlayer tpaRequester;
    private static ServerPlayer tpaTarget;
    private EssentialsCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("ltdessentials").executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal("LT Essentials: /sethome, /home, /delhome, /homes, /spawn, /setspawn, /back, /heal, /feed, /fly, /god, /tpa, /tpaccept, /tpdeny, /setgroup"), false);
            return 1;
        }));
        d.register(Commands.literal("sethome").executes(c -> setHome(c.getSource(), "home"))
                .then(Commands.argument("name", StringArgumentType.word()).executes(c -> setHome(c.getSource(), StringArgumentType.getString(c, "name")))));
        d.register(Commands.literal("home").executes(c -> goHome(c.getSource(), "home"))
                .then(Commands.argument("name", StringArgumentType.word()).executes(c -> goHome(c.getSource(), StringArgumentType.getString(c, "name")))));
        d.register(Commands.literal("delhome").then(Commands.argument("name", StringArgumentType.word())
                .executes(c -> delHome(c.getSource(), StringArgumentType.getString(c, "name")))));
        d.register(Commands.literal("homes").executes(c -> homes(c.getSource())));
        d.register(Commands.literal("back").executes(c -> back(c.getSource())));
        d.register(Commands.literal("spawn").executes(c -> spawn(c.getSource())));
        d.register(Commands.literal("setspawn").requires(s -> s.hasPermission(2)).executes(c -> setSpawn(c.getSource())));
        d.register(Commands.literal("heal").requires(s -> s.hasPermission(2)).executes(c -> heal(c.getSource().getPlayerOrException())));
        d.register(Commands.literal("feed").requires(s -> s.hasPermission(2)).executes(c -> feed(c.getSource().getPlayerOrException())));
        d.register(Commands.literal("fly").requires(s -> s.hasPermission(2)).executes(c -> fly(c.getSource().getPlayerOrException())));
        d.register(Commands.literal("god").requires(s -> s.hasPermission(2)).executes(c -> god(c.getSource().getPlayerOrException())));
        d.register(Commands.literal("tpa").then(Commands.argument("player", StringArgumentType.word())
                .executes(c -> tpa(c.getSource(), StringArgumentType.getString(c, "player")))));
        d.register(Commands.literal("tpaccept").executes(c -> tpaccept(c.getSource())));
        d.register(Commands.literal("tpdeny").executes(c -> tpdeny(c.getSource())));
        d.register(Commands.literal("setgroup").requires(s -> s.hasPermission(2))
                .then(Commands.argument("player", StringArgumentType.word())
                .then(Commands.argument("group", StringArgumentType.word())
                .executes(c -> setGroup(c.getSource(), StringArgumentType.getString(c, "player"), StringArgumentType.getString(c, "group"))))));
    }

    private static ServerPlayer requirePlayer(CommandSourceStack s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return s.getPlayerOrException();
    }
    private static PlayerDataStore.Position position(ServerPlayer p) {
        var v = new PlayerDataStore.Position();
        v.dimension = p.level().dimension().location().toString();
        v.x=p.getX(); v.y=p.getY(); v.z=p.getZ(); v.yaw=p.getYRot(); v.pitch=p.getXRot();
        return v;
    }
    private static void remember(ServerPlayer p) {
        LTEssentials.DATA.get(p.getUUID()).lastPosition = position(p);
        LTEssentials.DATA.save();
    }
    private static int teleport(ServerPlayer p, String dimension, double x, double y, double z, float yaw, float pitch) {
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimension));
        var targetLevel = p.getServer().getLevel(key);
        if (targetLevel == null) return 0;
        remember(p);
        p.teleportTo(targetLevel, x, y, z, yaw, pitch);
        return 1;
    }
    private static int setHome(CommandSourceStack s, String name) throws Exception {
        ServerPlayer p=requirePlayer(s);
        if (!PermissionManager.has(p,"ltdessentials.home.set")) { s.sendFailure(Component.literal("Недостаточно прав.")); return 0; }
        if (name.length()>24) { s.sendFailure(Component.literal("Имя дома максимум 24 символа.")); return 0; }
        var r=LTEssentials.DATA.get(p.getUUID());
        if (!r.homes.containsKey(name) && r.homes.size()>=LTEssentials.CONFIG.maxHomes) { s.sendFailure(Component.literal("Лимит домов: "+LTEssentials.CONFIG.maxHomes)); return 0; }
        var h=new PlayerDataStore.Home(); var pos=position(p);
        h.dimension=pos.dimension; h.x=pos.x; h.y=pos.y; h.z=pos.z; h.yaw=pos.yaw; h.pitch=pos.pitch;
        r.homes.put(name,h); LTEssentials.DATA.save();
        s.sendSuccess(() -> Component.literal("Дом «"+name+"» сохранён."),false); return 1;
    }
    private static int goHome(CommandSourceStack s,String name) throws Exception {
        ServerPlayer p=requirePlayer(s);
        if (!PermissionManager.has(p,"ltdessentials.home.teleport")) { s.sendFailure(Component.literal("Недостаточно прав.")); return 0; }
        var h=LTEssentials.DATA.get(p.getUUID()).homes.get(name);
        if(h==null){s.sendFailure(Component.literal("Дом не найден."));return 0;}
        int result=teleport(p,h.dimension,h.x,h.y,h.z,h.yaw,h.pitch);
        if(result==0){s.sendFailure(Component.literal("Измерение дома недоступно."));return 0;}
        s.sendSuccess(() -> Component.literal("Телепортация домой."),false);return 1;
    }
    private static int delHome(CommandSourceStack s,String name)throws Exception{
        ServerPlayer p=requirePlayer(s); if(!PermissionManager.has(p,"ltdessentials.home.delete")){s.sendFailure(Component.literal("Недостаточно прав."));return 0;} var r=LTEssentials.DATA.get(p.getUUID());
        if(r.homes.remove(name)==null){s.sendFailure(Component.literal("Дом не найден."));return 0;}
        LTEssentials.DATA.save();s.sendSuccess(() -> Component.literal("Дом удалён."),false);return 1;
    }
    private static int homes(CommandSourceStack s)throws Exception{
        ServerPlayer p=requirePlayer(s); if(!PermissionManager.has(p,"ltdessentials.home.list")){s.sendFailure(Component.literal("Недостаточно прав."));return 0;} var names=LTEssentials.DATA.get(p.getUUID()).homes.keySet();
        s.sendSuccess(() -> Component.literal("Дома: "+(names.isEmpty()?"нет":String.join(", ",names))),false);return 1;
    }
    private static int back(CommandSourceStack s)throws Exception{
        ServerPlayer p=requirePlayer(s); if(!PermissionManager.has(p,"ltdessentials.back")){s.sendFailure(Component.literal("Недостаточно прав."));return 0;} var pos=LTEssentials.DATA.get(p.getUUID()).lastPosition;
        if(pos==null){s.sendFailure(Component.literal("Нет предыдущей позиции."));return 0;}
        ResourceKey<Level> key=ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse(pos.dimension));
        var level=p.getServer().getLevel(key); if(level==null){s.sendFailure(Component.literal("Измерение недоступно."));return 0;}
        var old=position(p); LTEssentials.DATA.get(p.getUUID()).lastPosition=old; LTEssentials.DATA.save();
        p.teleportTo(level,pos.x,pos.y,pos.z,pos.yaw,pos.pitch);s.sendSuccess(() -> Component.literal("Возвращение выполнено."),false);return 1;
    }
    private static int setSpawn(CommandSourceStack s)throws Exception{
        ServerPlayer p=requirePlayer(s); var pos=position(p);
        SpawnStore.set(s.getServer(),pos);
        s.sendSuccess(() -> Component.literal("Точка появления сервера установлена."),false);return 1;
    }
    private static int spawn(CommandSourceStack s)throws Exception{
        ServerPlayer p=requirePlayer(s); if(!PermissionManager.has(p,"ltdessentials.spawn")){s.sendFailure(Component.literal("Недостаточно прав."));return 0;} var pos=SpawnStore.get(s.getServer());
        if(pos==null){s.sendFailure(Component.literal("Точка сервера ещё не установлена."));return 0;}
        int result=teleport(p,pos.dimension,pos.x,pos.y,pos.z,pos.yaw,pos.pitch);
        if(result==0){s.sendFailure(Component.literal("Измерение точки появления недоступно."));return 0;}
        s.sendSuccess(() -> Component.literal("Телепортация на spawn."),false);return 1;
    }
    private static int heal(ServerPlayer p){
        p.setHealth(p.getMaxHealth()); p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(20);
        p.sendSystemMessage(Component.literal("Здоровье восстановлено."));return 1;
    }
    private static int feed(ServerPlayer p){
        p.getFoodData().setFoodLevel(20);p.getFoodData().setSaturation(20);
        p.sendSystemMessage(Component.literal("Голод утолён."));return 1;
    }
    private static int fly(ServerPlayer p){
        var abilities=p.getAbilities(); abilities.mayfly=!abilities.mayfly;
        if(!abilities.mayfly)abilities.flying=false;
        p.onUpdateAbilities();
        p.sendSystemMessage(Component.literal("Полёт: "+(abilities.mayfly?"включён":"выключен")));return 1;
    }
    private static int god(ServerPlayer p)throws Exception{
        var r=LTEssentials.DATA.get(p.getUUID());r.godMode=!r.godMode;LTEssentials.DATA.save();
        p.sendSystemMessage(Component.literal("God mode: "+(r.godMode?"включён":"выключен")));return 1;
    }
    private static int tpa(CommandSourceStack s,String name)throws Exception{
        ServerPlayer from=requirePlayer(s); if(!PermissionManager.has(from,"ltdessentials.tpa")){s.sendFailure(Component.literal("Недостаточно прав."));return 0;} ServerPlayer to=s.getServer().getPlayerList().getPlayerByName(name);
        if(to==null){s.sendFailure(Component.literal("Игрок не найден или не в сети."));return 0;}
        if(from==to){s.sendFailure(Component.literal("Нельзя отправить запрос самому себе."));return 0;}
        PendingRequests.set(to,from);
        from.sendSystemMessage(Component.literal("Запрос на телепортацию отправлен игроку "+to.getGameProfile().name()+"."));
        to.sendSystemMessage(Component.literal(from.getGameProfile().name()+" хочет телепортироваться к вам. Используйте /tpaccept или /tpdeny."));
        return 1;
    }
    private static int tpaccept(CommandSourceStack s)throws Exception{
        ServerPlayer target=requirePlayer(s); java.util.UUID requesterId=PendingRequests.take(target);
        if(requesterId==null){s.sendFailure(Component.literal("Нет ожидающих запросов или срок запроса истёк."));return 0;}
        ServerPlayer from=s.getServer().getPlayerList().getPlayer(requesterId);
        if(from==null){s.sendFailure(Component.literal("Игрок, отправивший запрос, уже вышел."));return 0;}
        var pos=position(target); int result=teleport(from,pos.dimension,pos.x,pos.y,pos.z,pos.yaw,pos.pitch);
        if(result==0){s.sendFailure(Component.literal("Не удалось выполнить телепортацию."));return 0;}
        target.sendSystemMessage(Component.literal("Запрос принят."));from.sendSystemMessage(Component.literal("Запрос принят."));return 1;
    }
    private static int tpdeny(CommandSourceStack s)throws Exception{
        ServerPlayer target=requirePlayer(s);java.util.UUID requesterId=PendingRequests.take(target);
        if(requesterId==null){s.sendFailure(Component.literal("Нет ожидающих запросов или срок запроса истёк."));return 0;}
        ServerPlayer from=s.getServer().getPlayerList().getPlayer(requesterId);
        if(from!=null) from.sendSystemMessage(Component.literal("Запрос на телепортацию отклонён."));
        s.sendSuccess(() -> Component.literal("Запрос отклонён."),false);return 1;
    }
    private static int setGroup(CommandSourceStack s,String playerName,String group)throws Exception{
        ServerPlayer target=s.getServer().getPlayerList().getPlayerByName(playerName);
        if(target==null){s.sendFailure(Component.literal("Игрок должен быть в сети."));return 0;}
        String normalized=group.toLowerCase(Locale.ROOT);
        if(!java.util.Set.of("default","vip","moderator","admin","owner").contains(normalized)){
            s.sendFailure(Component.literal("Группы: default, vip, moderator, admin, owner."));return 0;
        }
        LTEssentials.DATA.get(target.getUUID()).group=normalized;LTEssentials.DATA.save();
        s.sendSuccess(() -> Component.literal("Группа игрока обновлена."),true);return 1;
    }
}
