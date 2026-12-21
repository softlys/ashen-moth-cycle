package dev.softlys.ashen_moth;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.*;

@Mod(AshenMoth.ID)
@GameTestHolder(AshenMoth.ID)
@PrefixGameTestTemplate(false)
public final class AshenMoth {
    public static final String ID = "ashen_moth";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final RegistryObject<Item> LARVAL_HUSK = ITEMS.register("larval_husk", () -> new Item(new Item.Properties()));
    static final RegistryObject<Item> MOTH_WING = ITEMS.register("moth_wing", () -> new Item(new Item.Properties()));

    public AshenMoth(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    static final String STAGE=ID+"_stage", BIRTH=ID+"_born", OWNER=ID+"_owner";

    static void feed(Silverfish larva,long now){
        var d=larva.getPersistentData();
        if(d.getInt(STAGE)!=1)return;
        int amount=d.getInt(ID+"_food")+1;
        d.putInt(ID+"_food",amount);
        if(amount==3){
            d.putInt(STAGE,2);
            d.putLong(BIRTH,now);
            larva.setCustomName(Component.literal("Ashen Cocoon"));
        }else larva.setCustomName(Component.literal("Ashen Larva "+amount+"/3"));
    }
    static boolean mature(Silverfish s,long now){
        var d=s.getPersistentData();
        return d.getInt(STAGE)==2 && now-d.getLong(BIRTH)>=48000;
    }

    @SubscribeEvent
    public void place(PlayerInteractEvent.RightClickBlock e){
        if(!e.getItemStack().is(LARVAL_HUSK.get()) || e.getFace()==null)return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        ServerLevel w=p.serverLevel();
        var larva=EntityType.SILVERFISH.create(w);
        if(larva==null)return;
        larva.moveTo(e.getPos().relative(e.getFace()),0,0);
        if(!w.noCollision(larva))return;
        larva.setNoAi(true);
        larva.setPersistenceRequired();
        larva.setCustomNameVisible(true);
        larva.setCustomName(Component.literal("Ashen Larva 0/3"));
        larva.getPersistentData().putInt(STAGE,1);
        larva.getPersistentData().putUUID(OWNER,p.getUUID());
        if(w.addFreshEntity(larva) && !p.isCreative())e.getItemStack().shrink(1);
    }

    @SubscribeEvent
    public void leaves(PlayerInteractEvent.EntityInteract e){
        if(!(e.getTarget() instanceof Silverfish s) || s.getPersistentData().getInt(STAGE)!=1 ||
            !e.getItemStack().is(net.minecraft.tags.ItemTags.LEAVES))return;
        if(e.getEntity() instanceof ServerPlayer p){
            feed(s,p.level().getGameTime());
            if(!p.isCreative()) e.getItemStack().shrink(1);
        }
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingTickEvent e){
        var mob=e.getEntity();
        if(mob.tickCount%20!=0 || !(mob.level() instanceof ServerLevel w) || !mob.isAlive())return;
        if(mob instanceof net.minecraft.world.entity.ambient.Bat bat && mob.getPersistentData().getInt(STAGE)==3)
            bat.setGlowingTag(w.isNight());
        if(!(mob instanceof Silverfish s) || !mature(s,w.getGameTime()))return;
        var adult=EntityType.BAT.create(w);
        if(adult==null)return;
        adult.setPos(s.position());
        adult.setResting(false);
        if(!w.noCollision(adult))return;
        var p=w.getPlayerByUUID(s.getPersistentData().getUUID(OWNER));
        int count=p!=null && p.distanceToSqr(s)<=1024?p.getPersistentData().getInt(ID+"_raised")+1:0;
        boolean rare=count>0 && count%5==0;
        adult.setCustomName(Component.literal(rare?"Iridescent Moth":"Ashen Moth"));
        adult.setPersistenceRequired();
        adult.getPersistentData().putInt(STAGE,3);
        adult.getPersistentData().putBoolean(ID+"_rare",rare);
        if(w.addFreshEntity(adult)){
            if(count>0)p.getPersistentData().putInt(ID+"_raised",count);
            w.sendParticles(ParticleTypes.END_ROD,s.getX(),s.getY()+.5,s.getZ(),16,.4,.4,.4,.03);
            s.discard();
        }
    }

    @SubscribeEvent
    public void loot(LivingDeathEvent e){
        var mob=e.getEntity();
        if(mob.level().isClientSide)return;
        int stage=mob.getPersistentData().getInt(STAGE);
        if(stage==1)mob.spawnAtLocation(Items.FLINT);
        if(stage==2)mob.spawnAtLocation(Items.STRING);
        if(stage==3)mob.spawnAtLocation(MOTH_WING.get());
        if(mob.getPersistentData().getBoolean(ID+"_rare"))mob.spawnAtLocation(Items.GLOWSTONE_DUST);
    }
    @SubscribeEvent
    public void glide(PlayerInteractEvent.RightClickItem e){
        if(e.getEntity() instanceof ServerPlayer p && e.getItemStack().is(MOTH_WING.get())){
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,600));
            if(!p.isCreative())e.getItemStack().shrink(1);
        }
    }

    @GameTest(template = "empty")
    public static void metamorphosis(GameTestHelper test) {
        Silverfish s=test.spawn(EntityType.SILVERFISH,1,1,1);
        s.getPersistentData().putInt(STAGE,1);
        feed(s,5); feed(s,6);
        test.assertTrue(!mature(s,50000),"Underfed larva matured");
        feed(s,7);
        test.assertTrue(!mature(s,48006) && mature(s,48007),"Two day boundary");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void unchangedHost(GameTestHelper test) {
        Silverfish s=test.spawn(EntityType.SILVERFISH,1,1,1);
        feed(s,0);
        test.assertTrue(!s.getPersistentData().contains(STAGE),"Normal silverfish changed");
        test.succeed();
    }
}
