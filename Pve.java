package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import java.util.*;

public class Pve {
    private static final Set<Integer> down = new HashSet<>();
    private static ItemStack held = ItemStack.EMPTY;
    private static int heldSlot = -1, ticks;

    private static long rest = System.currentTimeMillis();

    // монстры и фермерские животные; игроки, жители, питомцы, лошади и мобы с именем не считаются
    private static boolean farmMob(net.minecraft.entity.Entity e) {
        if (e == null || e.hasCustomName()) return false;
        if (e instanceof net.minecraft.entity.mob.Monster) return true;
        return e instanceof net.minecraft.entity.passive.AnimalEntity
                && !(e instanceof net.minecraft.entity.passive.TameableEntity)
                && !(e instanceof net.minecraft.entity.passive.AbstractHorseEntity);
    }

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        ticks++;
        if (mc.currentScreen != null) {
            heldSlot = -1;
            return;
        }
        // мобы под прицелом, только полным ударом; игроков не бьёт
        if (Config.on("afk") && farmMob(mc.targetedEntity)
                && mc.targetedEntity.isAlive() && p.getAttackCooldownProgress(0f) >= 1f) {
            mc.interactionManager.attackEntity(p, mc.targetedEntity);
            p.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        }
        if (Config.on("binds"))
            for (Config.Bind b : Config.data.binds) {
                if (b.key <= 0 || b.command.isBlank()) continue;
                if (!InputUtil.isKeyPressed(mc.getWindow().getHandle(), b.key)) down.remove(b.key);
                else if (down.add(b.key)) {
                    if (b.command.startsWith("/")) p.networkHandler.sendChatCommand(b.command.substring(1));
                    else p.networkHandler.sendChatMessage(b.command);
                }
            }

        // предмет в руке кончился — берём такой же из инвентаря
        int slot = p.getInventory().selectedSlot;
        ItemStack now = p.getMainHandStack();
        if (Config.on("refill") && slot == heldSlot && !held.isEmpty()
                && (now.isEmpty() || now.isOf(Items.GLASS_BOTTLE) && !held.isOf(Items.GLASS_BOTTLE))) {
            int found = -1;
            for (int i = 9; i < 36; i++) {
                ItemStack s = p.getInventory().main.get(i);
                if (!s.isOf(held.getItem())) continue;
                if (found < 0 || ItemStack.areItemsAndComponentsEqual(s, held)) found = i;
            }
            if (found >= 0) mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, found, slot, SlotActionType.SWAP, p);
        }
        heldSlot = slot;
        held = p.getMainHandStack().copy();

        if (Config.on("elytra") && p.isGliding() && ticks % 5 == 0) {
            ItemStack wings = p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
            p.sendMessage(Text.literal(String.format("§bЭлитры: %d  Высота: %d  Скорость: %.0f бл/с",
                    wings.getMaxDamage() - wings.getDamage(), p.getBlockY(), p.getVelocity().length() * 20)), true);
        }
        if (Config.on("fall") && !p.isGliding() && p.fallDistance > 8 && ticks % 10 == 0)
            p.sendMessage(Text.literal("§cОпасное падение!"), true);
        if (Config.on("breaktime") && System.currentTimeMillis() - rest > 3_600_000) {
            rest = System.currentTimeMillis();
            p.sendMessage(Text.literal("§d[Zetrix] §fПрошёл час игры, пора размяться"), false);
        }
        if (ticks % 40 != 0) return;
        if (Config.on("lowhp") && p.getHealth() <= 6) {
            p.sendMessage(Text.literal("§cМало здоровья!"), true);
            p.playSound(net.minecraft.sound.SoundEvents.BLOCK_BELL_USE, 0.6f, 0.6f);
        } else if (Config.on("hungerwarn") && p.getHungerManager().getFoodLevel() <= 6)
            p.sendMessage(Text.literal("§6Пора поесть"), true);
        else if (Config.on("invfull") && p.getInventory().getEmptySlot() == -1)
            p.sendMessage(Text.literal("§eИнвентарь заполнен"), true);
    }
}
