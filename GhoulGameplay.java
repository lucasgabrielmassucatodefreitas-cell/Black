package com.yflackk.ghoulmod;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.yflackk.ghoulmod.config.GhoulConfig;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = GhoulMod.MOD_ID)
public final class GhoulGameplay {
    public static final String ROOT = "GhoulModData";
    private static final Random RANDOM = new Random();
    private static final String[] KAGUNE_TYPES = {"ukaku", "koukaku", "rinkaku", "bikaku"};
    private GhoulGameplay() {}

    public static CompoundNBT data(PlayerEntity player) {
        CompoundNBT root = player.getPersistentData();
        if (!root.contains(ROOT)) {
            CompoundNBT d = new CompoundNBT();
            d.putString("race", "unrolled");
            d.putString("kaguneType", "none");
            d.putBoolean("raceRolled", false);
            d.putBoolean("classChosen", false);
            d.putBoolean("kakuganActive", false);
            d.putBoolean("kaguneActive", false);
            d.putInt("strength", 0); d.putInt("durability", 0);
            d.putInt("kagune", 0); d.putInt("sanityStat", 0);
            d.putInt("sanity", 0); d.putInt("blood", 0); d.putInt("rc", 0);
            d.putInt("level", 1); d.putInt("points", 0); d.putInt("kills", 0);
            d.putInt("surgeCooldown", 0); d.putInt("stage", 0);
            root.put(ROOT, d);
        }
        return root.getCompound(ROOT);
    }

    public static boolean isGhoul(CompoundNBT d) { return "ghoul".equals(d.getString("race")); }
    private static int clamp(int n, int min, int max) { return Math.max(min, Math.min(max, n)); }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof PlayerEntity)) return;
        PlayerEntity p = (PlayerEntity) event.getPlayer();
        CompoundNBT d = data(p);
        if (!d.getBoolean("raceRolled")) {
            boolean ghoul = RANDOM.nextDouble() < GhoulConfig.CHANCE_NASCER_GHOUL.get();
            d.putString("race", ghoul ? "ghoul" : "human");
            d.putBoolean("raceRolled", true);
            d.putInt("blood", ghoul ? GhoulConfig.SANGUE_MAXIMO.get() : 0);
            d.putInt("rc", ghoul ? GhoulConfig.RC_INICIAL.get() : 0);
            p.sendMessage(new StringTextComponent(ghoul ? "§cSeu nascimento foi de um GHOUL." : "§7Seu nascimento foi HUMANO."), p.getUUID());
            p.sendMessage(new StringTextComponent("§eAbra a seleção de classe com C e escolha seu Kagune."), p.getUUID());
        } else {
            p.sendMessage(new StringTextComponent("§6Raça: " + (isGhoul(d) ? "§cGhoul" : "§7Humano") + "§6. Classe: §f" + d.getString("kaguneType")), p.getUUID());
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundNBT old = event.getOriginal().getPersistentData();
        if (old.contains(ROOT)) event.getPlayer().getPersistentData().put(ROOT, old.getCompound(ROOT).copy());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
        PlayerEntity p = event.player;
        CompoundNBT d = data(p);
        if (!d.getBoolean("raceRolled") || !isGhoul(d)) {
            d.putBoolean("kaguneActive", false); d.putBoolean("kakuganActive", false); return;
        }
        if (d.getInt("surgeCooldown") > 0) d.putInt("surgeCooldown", d.getInt("surgeCooldown") - 1);
        if (d.getBoolean("kaguneActive")) {
            if (d.getInt("blood") <= 0) {
                d.putBoolean("kaguneActive", false);
                p.sendMessage(new StringTextComponent("§cKagune desativado: sangue esgotado."), p.getUUID());
            } else if (p.tickCount % 20 == 0) {
                d.putInt("blood", Math.max(0, d.getInt("blood") - (int)Math.ceil(GhoulConfig.SANGUE_DRENO_POR_SEGUNDO.get())));
                if (d.getInt("blood") == 0) d.putInt("sanity", clamp(d.getInt("sanity") + 1, 0, 100));
            }
        } else if (p.tickCount % 20 == 0 && d.getInt("sanity") > 0) {
            d.putInt("sanity", Math.max(0, d.getInt("sanity") - (int)Math.ceil(GhoulConfig.SANIDADE_RECUPERACAO_POR_SEGUNDO.get())));
        }
        int sanity = d.getInt("sanity");
        if (sanity >= 100 && d.getInt("surgeCooldown") <= 0) {
            d.putInt("surgeCooldown", GhoulConfig.KAGUNE_BLOQUEIO_POS_SURTO_SEGUNDOS.get() * 20);
            d.putBoolean("kaguneActive", false); d.putBoolean("kakuganActive", false);
            p.addEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.CONFUSION, 160, 1));
            p.addEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.WEAKNESS, 160, 0));
            d.putInt("sanity", 70);
            p.sendMessage(new StringTextComponent("§4SURTO: seu Kagune foi bloqueado enquanto você se recupera."), p.getUUID());
        }
        if (d.getInt("stage") > 0 && d.getInt("sanity") < requiredSanity(d.getInt("stage"))) {
            if (p.tickCount % 20 == 0) p.hurt(DamageSource.GENERIC, GhoulConfig.DANO_REJEICAO_POR_SEGUNDO.get().floatValue());
        }
    }

    private static boolean isMeat(ItemStack stack) {
        return stack.getItem() == Items.BEEF || stack.getItem() == Items.COOKED_BEEF
                || stack.getItem() == Items.PORKCHOP || stack.getItem() == Items.COOKED_PORKCHOP
                || stack.getItem() == Items.MUTTON || stack.getItem() == Items.COOKED_MUTTON
                || stack.getItem() == Items.CHICKEN || stack.getItem() == Items.COOKED_CHICKEN
                || stack.getItem() == Items.RABBIT || stack.getItem() == Items.COOKED_RABBIT;
    }

    private static int requiredSanity(int stage) {
        return stage == 1 ? GhoulConfig.SANIDADE_MIN_ESTAGIO_1.get() : GhoulConfig.SANIDADE_MIN_ESTAGIO_2.get();
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity victim = (PlayerEntity) event.getEntityLiving();
            CompoundNBT d = data(victim);
            if (isGhoul(d)) {
                float reduction = (float)(d.getInt("durability") * GhoulConfig.DEFESA_POR_PONTO_DURABILIDADE.get() / 100.0);
                event.setAmount(Math.max(0.0F, event.getAmount() * (1.0F - Math.min(0.75F, reduction))));
                d.putInt("blood", Math.max(0, d.getInt("blood") - (int)(event.getAmount() * GhoulConfig.SANGUE_PERDIDO_POR_DANO.get())));
                if (d.getBoolean("kaguneActive")) {
                    double reductionByStat = 1.0 - Math.min(0.9, d.getInt("sanityStat") * GhoulConfig.REDUCAO_POR_PONTO_SANIDADE.get());
                    d.putInt("sanity", clamp(d.getInt("sanity") + (int)Math.ceil(GhoulConfig.SANIDADE_POR_DANO_KAGUNE_ATIVO.get() * reductionByStat), 0, 100));
                }
            }
        }
        if (event.getSource().getEntity() instanceof PlayerEntity) {
            PlayerEntity attacker = (PlayerEntity) event.getSource().getEntity();
            CompoundNBT d = data(attacker);
            if (isGhoul(d)) {
                float multiplier = 1.0F + (float)(d.getInt("strength") * GhoulConfig.DANO_POR_PONTO_FORCA.get() / 10.0);
                if (d.getBoolean("kaguneActive")) multiplier += (float)(d.getInt("kagune") * GhoulConfig.DANO_KAGUNE_POR_PONTO.get() / 10.0);
                event.setAmount(event.getAmount() * multiplier);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof PlayerEntity)) return;
        PlayerEntity killer = (PlayerEntity) event.getSource().getEntity();
        CompoundNBT d = data(killer);
        if (!isGhoul(d)) return;
        int kills = d.getInt("kills") + 1; d.putInt("kills", kills);
        if (kills % 5 == 0) {
            d.putInt("level", d.getInt("level") + 1);
            d.putInt("points", d.getInt("points") + GhoulConfig.PONTOS_POR_NIVEL.get());
            killer.sendMessage(new StringTextComponent("§6Nível " + d.getInt("level") + ": +" + GhoulConfig.PONTOS_POR_NIVEL.get() + " pontos de atributo."), killer.getUUID());
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ghoul")
            .then(Commands.literal("classe").executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                p.sendMessage(new StringTextComponent("§eClasse atual: §f" + d.getString("kaguneType") + "§e. Pressione C para abrir a seleção."), p.getUUID()); return 1;
            }))
            .then(Commands.literal("escolher").then(Commands.argument("tipo", StringArgumentType.word()).executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                if (!isGhoul(d)) { p.sendMessage(new StringTextComponent("§7Humanos não possuem Kagune."), p.getUUID()); return 0; }
                if (d.getBoolean("classChosen")) { p.sendMessage(new StringTextComponent("§cSua classe já foi definida e não pode ser alterada nesta versão."), p.getUUID()); return 0; }
                String type = StringArgumentType.getString(ctx, "tipo").toLowerCase();
                if ("aleatorio".equals(type) || "aleatório".equals(type)) type = KAGUNE_TYPES[RANDOM.nextInt(KAGUNE_TYPES.length)];
                boolean valid = false; for (String candidate : KAGUNE_TYPES) if (candidate.equals(type)) valid = true;
                if (!valid) { p.sendMessage(new StringTextComponent("§cOpções: aleatorio, ukaku, koukaku, rinkaku ou bikaku."), p.getUUID()); return 0; }
                d.putString("kaguneType", type); d.putBoolean("classChosen", true);
                p.sendMessage(new StringTextComponent("§aClasse de Kagune definida: §c" + type.toUpperCase() + "§a."), p.getUUID()); return 1;
            })))
            .then(Commands.literal("kagune").executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                if (!isGhoul(d)) { p.sendMessage(new StringTextComponent("§7Você nasceu humano e não pode manifestar Kagune."), p.getUUID()); return 0; }
                if (!d.getBoolean("classChosen")) { p.sendMessage(new StringTextComponent("§eEscolha primeiro sua classe com C."), p.getUUID()); return 0; }
                if (d.getBoolean("kaguneActive")) { d.putBoolean("kaguneActive", false); p.sendMessage(new StringTextComponent("§7Kagune desativado."), p.getUUID()); return 1; }
                if (d.getInt("surgeCooldown") > 0) { p.sendMessage(new StringTextComponent("§cVocê ainda está se recuperando do surto."), p.getUUID()); return 0; }
                if (d.getInt("blood") < GhoulConfig.SANGUE_CUSTO_ATIVAR.get()) { p.sendMessage(new StringTextComponent("§cSangue insuficiente para ativar o Kagune."), p.getUUID()); return 0; }
                d.putInt("blood", d.getInt("blood") - GhoulConfig.SANGUE_CUSTO_ATIVAR.get()); d.putBoolean("kaguneActive", true);
                p.sendMessage(new StringTextComponent("§cKagune " + d.getString("kaguneType").toUpperCase() + " ativado."), p.getUUID()); return 1;
            }))
            .then(Commands.literal("kakugan").executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                if (!isGhoul(d)) { p.sendMessage(new StringTextComponent("§7O Kakugan só pode ser ativado por ghouls."), p.getUUID()); return 0; }
                boolean active = !d.getBoolean("kakuganActive"); d.putBoolean("kakuganActive", active);
                p.sendMessage(new StringTextComponent(active ? "§cKakugan ativado." : "§7Kakugan desativado."), p.getUUID()); return 1;
            }))
            .then(Commands.literal("comer").executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                if (!isGhoul(d)) { p.sendMessage(new StringTextComponent("§7Humanos não precisam desse alimento."), p.getUUID()); return 0; }
                for (int i = 0; i < p.inventory.items.size(); i++) {
                    ItemStack stack = p.inventory.items.get(i);
                    if (isMeat(stack)) {
                        stack.shrink(1); d.putInt("blood", Math.min(GhoulConfig.SANGUE_MAXIMO.get(), d.getInt("blood") + GhoulConfig.SANGUE_POR_CARNE.get()));
                        d.putInt("sanity", Math.max(0, d.getInt("sanity") - 5));
                        p.sendMessage(new StringTextComponent("§cVocê consumiu carne e recuperou sangue."), p.getUUID()); return 1;
                    }
                }
                p.sendMessage(new StringTextComponent("§cVocê precisa ter carne no inventário."), p.getUUID()); return 0;
            }))
            .then(Commands.literal("distribuir").then(Commands.argument("atributo", StringArgumentType.word()).executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                if (!isGhoul(d)) return 0;
                if (d.getInt("points") <= 0) { p.sendMessage(new StringTextComponent("§cVocê não possui pontos."), p.getUUID()); return 0; }
                String stat = StringArgumentType.getString(ctx, "atributo").toLowerCase();
                String key = "forca".equals(stat) ? "strength" : "durabilidade".equals(stat) ? "durability" : "kagune".equals(stat) ? "kagune" : "sanidade".equals(stat) ? "sanityStat" : null;
                if (key == null) { p.sendMessage(new StringTextComponent("§cUse forca, durabilidade, kagune ou sanidade."), p.getUUID()); return 0; }
                if (d.getInt(key) >= GhoulConfig.STATUS_MAXIMO.get()) { p.sendMessage(new StringTextComponent("§cAtributo no limite."), p.getUUID()); return 0; }
                d.putInt(key, d.getInt(key) + 1); d.putInt("points", d.getInt("points") - 1);
                if ("kagune".equals(key)) d.putInt("rc", d.getInt("rc") + GhoulConfig.RC_POR_PONTO_KAGUNE.get());
                p.sendMessage(new StringTextComponent("§aPonto distribuído em " + stat + "."), p.getUUID()); return 1;
            })))
            .then(Commands.literal("status").executes(ctx -> {
                PlayerEntity p = ctx.getSource().getPlayerOrException(); CompoundNBT d = data(p);
                p.sendMessage(new StringTextComponent("§6Raça: §f" + d.getString("race") + " §6| Kagune: §f" + d.getString("kaguneType") + " §6| Nível: §f" + d.getInt("level") + " §6| Pontos: §f" + d.getInt("points")), p.getUUID());
                p.sendMessage(new StringTextComponent("§cForça " + d.getInt("strength") + " §bDurabilidade " + d.getInt("durability") + " §dKagune " + d.getInt("kagune") + " §7Sanidade " + d.getInt("sanity") + "%"), p.getUUID());
                p.sendMessage(new StringTextComponent("§4Sangue " + d.getInt("blood") + "/" + GhoulConfig.SANGUE_MAXIMO.get() + " §aRC " + d.getInt("rc") + " §eKagune ativo: " + d.getBoolean("kaguneActive") + " §cKakugan: " + d.getBoolean("kakuganActive")), p.getUUID()); return 1;
            }))
        );
    }
}
