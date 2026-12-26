import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import static org.mockito.Mockito.*;

/** Real 26.3 slotClicked, packet handlers and extractSlot in a disconnected Fabric client. */
public class Replay {
    static Minecraft mc;
    static LocalPlayer player;
    static ClientPacketListener connection;
    static Inventory bag;
    static AbstractContainerMenu menu;
    static AbstractContainerScreen<?> screen;
    static GuiGraphicsExtractor graphics;
    static final Class<?> BASE = AbstractContainerScreen.class;
    static final List<ServerboundContainerClickPacket> sent = new ArrayList<>();
    static ServerData OR;
    static boolean fixed;
    static int checks;

    static void require(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
        checks++;
    }
    static void field(Object o, Class<?> owner, String name, Object value) throws Exception {
        var f = owner.getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, value);
    }
    static void bootstrap() throws Exception {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        try {
            Class.forName("me.shedaniel.rei.RoughlyEnoughItemsCore");
            var cls = Class.forName("me.shedaniel.rei.impl.client.ClientHelperImpl");
            cls.getMethod("onInitializeClient").invoke(cls.getConstructor().newInstance());
            var freeze = BuiltInRegistries.class.getDeclaredMethod("freeze");
            freeze.setAccessible(true);
            freeze.invoke(null);
        } catch (ClassNotFoundException absent) {}
        var vanilla = net.minecraft.server.packs.repository.ServerPacksSource.createVanillaPackSource();
        try (var resources = new MultiPackResourceManager(net.minecraft.server.packs.PackType.SERVER_DATA,
                List.of(vanilla.fullResources()))) {
            var reg = RegistryLayer.createRegistryAccess();
            var access = reg.getAccessForLoading(RegistryLayer.WORLD);
            var tags = net.minecraft.tags.TagLoader.loadTagsForExistingRegistries(resources, access);
            var lookups = net.minecraft.tags.TagLoader.buildUpdatedLookups(access, tags);
            var full = RegistryDataLoader.load(resources, lookups, RegistryDataLoader.WORLD_REGISTRIES, Runnable::run).join();
            var all = reg.replaceFrom(RegistryLayer.WORLD, full).compositeAccess();
            tags.forEach(t -> t.apply());
            for (var pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(all)) pending.apply();
        }
        mc = mock(Minecraft.class);
        player = mock(LocalPlayer.class);
        connection = mock(ClientPacketListener.class);
        field(null, Minecraft.class, "instance", mc);
        try {
            var c = Class.forName("com.orqol.config.OrqolConfig");
            field(null, c, "instance", c.getConstructor().newInstance());
        } catch (ClassNotFoundException absent) {}
        var level = mock(ClientLevel.class);
        when(level.isClientSide()).thenReturn(true);
        when(level.enabledFeatures()).thenReturn(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
        when(player.level()).thenReturn(level);
        when(player.getAbilities()).thenReturn(new Abilities());
        mc.player = player;
        mc.level = level;
        when(mc.getConnection()).thenReturn(connection);
        when(mc.isSameThread()).thenReturn(true);
        OR = new ServerData("test", "play.originrealms.com", ServerData.Type.OTHER);
        when(mc.getCurrentServer()).thenReturn(OR);
        when(mc.getTutorial()).thenReturn(mock(net.minecraft.client.tutorial.Tutorial.class));
        field(mc, Minecraft.class, "gui", mock(Gui.class));
        field(connection, ClientCommonPacketListenerImpl.class, "minecraft", mc);
        when(mc.packetProcessor()).thenReturn(new net.minecraft.network.PacketProcessor(Thread.currentThread()));
        when(connection.decoratedHashOpsGenenerator()).thenReturn(k -> k.hashCode());
        doCallRealMethod().when(connection).handleSetCursorItem(any());
        doCallRealMethod().when(connection).handleContainerSetSlot(any());
        doCallRealMethod().when(connection).handleContainerContent(any());
        doCallRealMethod().when(connection).handleSetPlayerInventory(any());
        doAnswer(i -> { sent.add(i.getArgument(0)); return null; }).when(connection).send(any());
        mc.gameMode = new MultiPlayerGameMode(mc, connection);
        bag = new Inventory(player, new net.minecraft.world.entity.EntityEquipment());
        when(player.getInventory()).thenReturn(bag);
        field(player, Player.class, "inventoryMenu", new InventoryMenu(bag, false, player));
        graphics = mock(GuiGraphicsExtractor.class);
    }
    static void open(int rows, String title) throws Exception {
        menu = switch (rows) {
            case 0 -> player.inventoryMenu;
            case -1 -> new ShulkerBoxMenu(8, bag);
            case 3 -> ChestMenu.threeRows(8, bag);
            case 4 -> ChestMenu.fourRows(8, bag);
            case 6 -> ChestMenu.sixRows(8, bag);
            default -> throw new IllegalArgumentException();
        };
        player.containerMenu = menu;
        if (rows == 0) {
            screen = mock(InventoryScreen.class, CALLS_REAL_METHODS);
            field(screen, AbstractRecipeBookScreen.class, "recipeBookComponent",
                    mock(net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.class));
        } else if (rows == -1) screen = mock(ShulkerBoxScreen.class, CALLS_REAL_METHODS);
        else screen = mock(ContainerScreen.class, CALLS_REAL_METHODS);
        field(screen, Screen.class, "minecraft", mc);
        field(screen, BASE, "menu", menu);
        field(screen, BASE, "itemSlotMouseActions", List.of());
        field(screen, Screen.class, "title", Component.literal(title));
        when(mc.gui.screen()).thenReturn(screen);
        sent.clear();
    }
    static void click(int i, int button, ContainerInput input) throws Exception {
        Method m = BASE.getDeclaredMethod("slotClicked", Slot.class, int.class, int.class, ContainerInput.class);
        m.setAccessible(true);
        m.invoke(screen, menu.getSlot(i), i, button, input);
    }
    static void pick(int i) throws Exception { click(i, 0, ContainerInput.PICKUP); }
    static ItemStack at(int i) { return menu.getSlot(i).getItem(); }
    static void slot(int state, int i, ItemStack item) {
        connection.handleContainerSetSlot(new ClientboundContainerSetSlotPacket(menu.containerId, state, i, item.copy()));
    }
    static void hand(ItemStack item) {
        connection.handleSetCursorItem(new ClientboundSetCursorItemPacket(item.copy()));
    }
    static void sync(int state, int i, ItemStack source, ItemStack carried) {
        var stacks = new ArrayList<>(menu.slots.stream().map(s -> s.getItem().copy()).toList());
        stacks.set(i, source.copy());
        connection.handleContainerContent(new ClientboundContainerSetContentPacket(menu.containerId, state, stacks, carried.copy()));
    }
    static boolean visible(int i) throws Exception {
        var draw = BASE.getDeclaredMethod("extractSlot", GuiGraphicsExtractor.class, Slot.class, int.class, int.class);
        draw.setAccessible(true);
        clearInvocations(graphics);
        draw.invoke(screen, graphics, menu.getSlot(i), 0, 0);
        return mockingDetails(graphics).getInvocations().stream().anyMatch(call ->
                call.getMethod().getName().equals("item") && !((ItemStack)call.getArgument(0)).isEmpty());
    }
    // The default suite checks event order without sleeping. The timed pass also exercises
    // the expiration window against the measured intervals on a warmed-up client.
    static boolean timed;
    static void until(long start, int ms) throws InterruptedException {
        if (!timed) return;
        long remaining = start + ms * 1_000_000L - System.nanoTime();
        if (remaining > 0) java.util.concurrent.TimeUnit.NANOSECONDS.sleep(remaining);
    }
    static void replay(Path path) throws Exception {
        int late = 0, boundary = 0, early = 0, duplicates = 0, ties = 0;
        var spear = new ItemStack(Items.DIAMOND_SPEAR);
        for (String line : Files.readAllLines(path)) {
            if (line.startsWith("#") || line.isBlank()) continue;
            var f = line.split(" ");
            int i = Integer.parseInt(f[0]), state = Integer.parseInt(f[1]), gap = Integer.parseInt(f[3]);
            open(6, "Double Chest");
            sync(state, i, ItemStack.EMPTY, spear);
            pick(i);
            long placed = System.nanoTime();
            int delay = Integer.parseInt(f[2]);
            require(visible(i) && menu.getCarried().isEmpty(), "placement " + line);
            boolean before = f[4].equals("0");
            // Two reads were 1 ms before the outgoing click but its stateId was still old.
            // Use the processing order on the game thread, determined by the sent stateId.
            if (before) {
                until(placed,delay+gap);
                slot(state+1,i,spear);
            }
            until(placed,delay);
            pick(i);
            long picked = System.nanoTime();
            require(sent.size()==2 && sent.getLast().stateId()==state+(before?1:0), "wire state");
            require(at(i).isEmpty() && ItemStack.matches(menu.getCarried(), spear), "pickup");
            if (before) {
                early++;
                hand(spear);
            } else {
                if (f[5].equals("B")) {
                    until(picked,Integer.parseInt(f[6]));
                    click(i, 0, ContainerInput.PICKUP_ALL);
                }
                until(picked,gap);
                slot(state+1, i, spear);
                if (f[5].equals("A")) {
                    until(picked,Integer.parseInt(f[6]));
                    click(i, 0, ContainerInput.PICKUP_ALL);
                }
                require(ItemStack.matches(at(i),spear) && menu.getStateId()==state+1, "slot ack accepted");
                boolean ghost = visible(i);
                if (gap>0) { late++; if (ghost) duplicates++; }
                else { boundary++; if (ghost) ties++; }
                require(ghost != fixed, "draw " + line);
                until(picked,gap+Integer.parseInt(f[4]));
                if (timed) require(visible(i)==ghost, "icon just before full sync " + line);
                sync(state+2, i, ItemStack.EMPTY, spear);
            }
            require(at(i).isEmpty() && ItemStack.matches(menu.getCarried(), spear), "final");
            require(sent.size()==(f[5].equals("-")?2:3), "no extra packet");
        }
        require(late==13 && early==11 && boundary==2, "recorded pairs");
        System.out.printf("26 pairs: duplicate draws %d/13, ties %d/2, normal %d/11%n",duplicates,ties,early);
    }
    static void pair(int rows, int i, int state, ItemStack item, String title) throws Exception {
        open(rows, title);
        sync(state, i, ItemStack.EMPTY, item);
        pick(i);
        pick(i);
        require(sent.size()==2 && sent.stream().allMatch(p -> p.buttonNum()==0
                && p.containerInput()==ContainerInput.PICKUP && p.stateId()==state
                && p.slotNum()==i && p.changedSlots().size()==1), "two vanilla clicks");
        require(at(i).isEmpty() && ItemStack.matches(menu.getCarried(),item), "local prediction");
    }
    static void transientEcho(int rows, int i, int state, ItemStack item) throws Exception {
        pair(rows,i,state,item,"Storage");
        slot((state+1)&32767,i,item);
        require(!visible(i) && ItemStack.matches(at(i),item) && ItemStack.matches(menu.getCarried(),item),
                "ack applied, icon skipped only: rows="+rows+" slot="+i);
    }
    static void corrections() throws Exception {
        var spear = new ItemStack(Items.DIAMOND_SPEAR);
        spear.set(DataComponents.CUSTOM_NAME,Component.literal("named"));
        var other = new ItemStack(Items.DIAMOND_SPEAR);
        other.set(DataComponents.CUSTOM_NAME,Component.literal("replacement"));
        var stone = new ItemStack(Items.STONE,17);
        var empty = ItemStack.EMPTY;
        int i = 20;
        for (int[] loc : new int[][]{{0,9},{0,44},{3,1},{3,48},{6,50},{6,63},{-1,0},{-1,48}}) {
            for (var item : List.of(spear,stone)) {
                transientEcho(loc[0],loc[1],32767,item);
                sync(1,loc[1],empty,item);
                require(at(loc[1]).isEmpty() && ItemStack.matches(menu.getCarried(),item)
                        && menu.getStateId()==1 && sent.size()==2, "wrap + full sync");
            }
        }
        // A rejected pickup or a valid identical second item must become visible immediately.
        transientEcho(6,i,10,spear);
        hand(empty);
        require(visible(i) && menu.getCarried().isEmpty(), "cursor rejection");
        transientEcho(6,i,10,spear);
        hand(spear);
        require(visible(i) && ItemStack.matches(at(i),spear), "explicit identical cursor");
        transientEcho(6,i,10,spear);
        sync(12,i,spear,spear);
        require(visible(i) && ItemStack.matches(menu.getCarried(),spear), "full confirmed pair");
        transientEcho(6,i,10,spear);
        sync(12,i,spear,empty);
        require(visible(i) && menu.getCarried().isEmpty(), "full rejection");
        transientEcho(6,i,10,spear);
        slot(12,i,spear);
        require(visible(i) && menu.getStateId()==12, "second identical slot update");
        transientEcho(6,i,10,spear);
        connection.handleSetPlayerInventory(new ClientboundSetPlayerInventoryPacket(12,stone.copy()));
        require(visible(i) && ItemStack.matches(bag.getItem(12),stone), "direct inventory update");
        transientEcho(6,i,10,spear);
        menu.getSlot(i).set(spear.copy());
        require(visible(i), "replacement by another mod");
        transientEcho(6,i,10,spear);
        slot(12,i+1,spear);
        require(visible(i) && visible(i+1), "unrelated update");
        transientEcho(6,i,10,spear);
        pick(i+1);
        require(sent.size()==3 && visible(i) && visible(i+1) && menu.getCarried().isEmpty(), "next action");
        pair(6,i,20,spear,"Chest");
        sync(21,i,spear,spear);
        require(visible(i), "full instead of slot");
        pair(6,i,20,spear,"Chest");
        slot(22,i,spear);
        require(visible(i), "skipped state");
        pair(6,i,20,spear,"Chest");
        slot(21,i,other);
        require(visible(i) && ItemStack.matches(at(i),other), "different components");
        pair(6,i,20,spear,"Chest");
        slot(21,i,stone);
        require(visible(i) && ItemStack.matches(at(i),stone), "different item");
        pair(6,i,20,stone,"Chest");
        slot(21,i,stone.copyWithCount(16));
        require(visible(i) && at(i).getCount()==16, "different count");
        pair(6,i,20,spear,"Chest");
        hand(empty);
        slot(21,i,spear);
        require(visible(i) && menu.getCarried().isEmpty(), "cursor correction before slot");
        pair(6,i,20,spear,"Chest");
        connection.handleContainerSetSlot(new ClientboundContainerSetSlotPacket(999,21,i,spear.copy()));
        require(at(i).isEmpty() && menu.getStateId()==20,"wrong window ignored by vanilla");
        slot(21,i,spear);
        require(visible(i),"cross-window stops tracking");
        for (var type : List.of(ContainerInput.QUICK_MOVE,ContainerInput.PICKUP)) {
            open(6,"Chest");
            sync(10,i,empty,stone);
            pick(i);
            click(i,type==ContainerInput.PICKUP?1:0,type);
            slot(11,i,stone);
            require(visible(i),"right-click/shift");
        }
        open(6,"Chest");
        sync(10,i,stone.copyWithCount(4),stone);
        pick(i);
        pick(i);
        slot(11,i,stone.copyWithCount(21));
        require(visible(i),"merged stack did not start empty");
        pair(4,i,10,spear,"Quest");
        slot(11,i,spear);
        require(visible(i),"four rows excluded");
        pair(6,i,10,spear,"\ueff3Auction");
        slot(11,i,spear);
        require(visible(i),"custom title excluded");
        open(6,"Menu");
        var button = new ItemStack(Items.PAPER);
        button.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(
                List.of(8006f),List.of(),List.of(),List.of()));
        menu.getSlot(70).set(button);
        sync(10,i,empty,spear);
        pick(i); pick(i); slot(11,i,spear);
        require(visible(i),"menu button on player side");
        menu.getSlot(70).set(empty);
        when(mc.getCurrentServer()).thenReturn(new ServerData("test","test.invalid",ServerData.Type.OTHER));
        pair(6,i,10,spear,"Storage");
        slot(11,i,spear);
        require(visible(i),"outside OR");
        when(mc.getCurrentServer()).thenReturn(OR);
        try {
            var config = Class.forName("com.orqol.config.OrqolConfig");
            var inst = config.getMethod("get").invoke(null);
            config.getField("safeMode").setBoolean(inst,true);
            pair(6,i,10,spear,"Storage");
            slot(11,i,spear);
            require(visible(i),"OR+ safe mode");
            config.getField("safeMode").setBoolean(inst,false);
        } catch(ClassNotFoundException absent) {}
        transientEcho(6,i,10,spear);
        Thread.sleep(405);
        require(visible(i) && ItemStack.matches(at(i),spear), "timeout with no correction");
        open(6,"Chest");
        sync(10,i,empty,spear);
        pick(i);
        Thread.sleep(405);
        pick(i);
        slot(11,i,spear);
        require(visible(i), "slow retake");
        System.out.println("PASS corrections, rejections, exclusion, timeout and state wrap");
    }
    public static void main(String[] args) throws Exception {
        fixed = args[0].equals("fixed");
        bootstrap();
        replay(Path.of(args[1]));
        if (fixed) corrections();
        if (args.length > 2 && args[2].equals("timed")) {
            timed = true;
            System.out.println("Timed replay in milliseconds");
            replay(Path.of(args[1]));
        }
        System.out.println("PASS checks=" + checks);
    }
}
