package org.hexcasting.addons.acceptance;

import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.server.ScrungledPatternsSave;
import io.github.soccyuwu.pregxxy.config.PregxxyConfig;
import io.github.soccyuwu.pregxxy.networking.msg.MsgSyncConfigS2C;
import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("heartxxy_acceptance")
public final class HeartxxyAcceptance {
 public HeartxxyAcceptance() {
  NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));});
 }
 private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
 @SuppressWarnings("unchecked") private static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 private CastingVM cast(ServerPlayer p,Entity entity,String name,boolean success) {
  var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("pregxxy",name));
  var entry=actions().getValue(key);check(entry!=null,"registered action "+name);
  var canonical=ScrungledPatternsSave.open(p.level()).lookupReverse(key);
  if(name.equals("greater_pregxxy"))check(canonical!=null,"actual per-world greater pattern tag loaded");
  var pattern=canonical==null?entry.prototype():new HexPattern(canonical.getSecond().canonicalStartDir(),canonical.getFirst());
  var vm=new CastingVM(new CastingImage(TreeList.from(List.of(new EntityIota(entity))),0,TreeList.empty(),false,false,0,Map.of()),new StaffCastEnv(p,InteractionHand.MAIN_HAND));
  var result=vm.queueExecuteAndWrapIota(new PatternIota(pattern),p.level());
  check(result.getResolutionType().getSuccess()==success,"real VM "+name+" resolution "+result.getResolutionType());return vm;
 }
 private static <T extends Entity> T spawn(ServerLevel level,EntityType<T> type){T e=type.create(level,EntitySpawnReason.COMMAND);e.setPos(0,80,0);check(level.addFreshEntity(e),"fixture spawn");check(level.getEntity(e.getUUID())==e,"spawn visible to production entity lookup");return e;}
 private static void fundDust(ServerPlayer p,int count) {
  p.getInventory().clearContent();
  for(int slot=9;count>0;slot++){int n=Math.min(64,count);p.getInventory().setItem(slot,new ItemStack(HexItems.AMETHYST_DUST.get(),n));count-=n;}
 }
 private static List<Entity> entities(ServerLevel level,EntityType<?> type) {
  return java.util.stream.StreamSupport.stream(level.getAllEntities().spliterator(),false).filter(e->e.getType()==type).toList();
 }
 private void remainingBranches(ServerPlayer player,ServerLevel level) {
  // Original eligibility is strictly below max(maxHealth/20,1), not <=.
  var hostile=spawn(level,EntityTypes.ZOMBIE);hostile.setHealth(1f);fundDust(player,32);
  cast(player,hostile,"greater_pregxxy",false);check(hostile.isAlive()&&hostile.getHealth()==1f,"hostile equality threshold rejected without kill");
  hostile.setHealth(.5f);fundDust(player,10);
  var dropsBefore=new HashSet<>(entities(level,EntityTypes.ITEM).stream().map(Entity::getUUID).toList());
  cast(player,hostile,"greater_pregxxy",true);
  check(hostile.isDeadOrDying(),"weakened hostile crystallized");
  check(player.getInventory().countItem(HexItems.AMETHYST_DUST.get())==5,"hostile minimum one-shard payment");
  check(entities(level,EntityTypes.ITEM).stream().filter(e->!dropsBefore.contains(e.getUUID())).anyMatch(e->e instanceof net.minecraft.world.entity.item.ItemEntity i&&i.getItem().is(HexItems.AMETHYST_DUST.get())&&i.getItem().getCount()==1),"original post-kill health calculation emits minimum dust");
  var invalid=spawn(level,EntityTypes.ARMOR_STAND);fundDust(player,32);
  cast(player,invalid,"greater_pregxxy",false);check(invalid.isAlive(),"non-mob greater target rejected");

  var allay=spawn(level,EntityTypes.ALLAY);fundDust(player,149);
  var allaysBefore=entities(level,EntityTypes.ALLAY).size();
  cast(player,allay,"greater_pregxxy",false);
  check(allay.isAlive()&&entities(level,EntityTypes.ALLAY).size()==allaysBefore,"unfunded allay cannot duplicate");
  fundDust(player,192);cast(player,allay,"greater_pregxxy",true);
  check(allay.isDeadOrDying(),"allay parent killed");
  check(entities(level,EntityTypes.ALLAY).stream().filter(Entity::isAlive).count()==2,"exactly two living allay offspring");
  check(player.getInventory().countItem(HexItems.AMETHYST_DUST.get())==42,"allay fixed150dust payment");
  var child=entities(level,EntityTypes.ALLAY).stream().filter(Entity::isAlive).findFirst().orElseThrow();
  check(Math.abs(child.getDeltaMovement().x)==.2&&child.getDeltaMovement().y==.2,"allay offspring original launch velocity");

  var dragon=spawn(level,EntityTypes.ENDER_DRAGON);
  dragon.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.HOVERING);
  dragon.setHealth(10f);fundDust(player,32);
  cast(player,dragon,"greater_pregxxy",false);check(dragon.getHealth()==10f,"dragon5percent equality rejected");
  dragon.setHealth(2f);dragon.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.DYING);
  fundDust(player,32);cast(player,dragon,"greater_pregxxy",false);
  check(dragon.getHealth()==2f,"already dying phase rejected");
  dragon.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.HOVERING);
  long eggsBefore=entities(level,EntityTypes.FALLING_BLOCK).size();fundDust(player,32);
  cast(player,dragon,"greater_pregxxy",true);
  check(player.getInventory().countItem(HexItems.AMETHYST_DUST.get())==22,"dragon twohp costs two shards");
  check(dragon.getHealth()<2f||dragon.getPhaseManager().getCurrentPhase().getPhase()==net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.DYING,"dragon production damage applied");
  check(entities(level,EntityTypes.FALLING_BLOCK).size()==eggsBefore+1&&entities(level,EntityTypes.FALLING_BLOCK).stream().anyMatch(e->e instanceof net.minecraft.world.entity.item.FallingBlockEntity f&&f.getBlockState().is(net.minecraft.world.level.block.Blocks.DRAGON_EGG)),"actual dragon-egg falling entity spawned");
 }
 private void started(ServerStartedEvent event) {
  var server=event.getServer();var dir=FMLPaths.GAMEDIR.get();
  try {
   check(dir.getFileName().toString().startsWith("acceptance-server"),"owned fixture");
   var level=server.overworld();level.getChunk(0,0);var player=new ServerPlayer(server,level,new com.mojang.authlib.GameProfile(UUID.fromString("74317c35-4c3f-46e7-a039-cac15e611653"),"HeartBranchFixture"),ClientInformation.createDefault());
   // A real unconnected player data fixture uses normal advancements; FakePlayer deliberately disables them.
   player.connection=FakePlayerFactory.getMinecraft(level).connection;player.setPos(0,80,0);
   player.getInventory().add(new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));
   var cow=spawn(level,EntityTypes.COW);cow.setAge(-24000);
   var age=cast(player,cow,"get_age",true);check(age.getImage().getStack().getLast().equals(new DoubleIota(-24000)),"negative growth timer preserved");
   cast(player,cow,"nurture",true);check(cow.getAge()>-24000&&cow.getAge()<0,"real nurture accelerates baby");
   cow.setAge(6000);cast(player,cow,"pregxxy",true);check(cow.getAge()==0&&cow.isInLove(),"breed clears cooldown and starts love");
   var zombie=spawn(level,EntityTypes.ZOMBIE);
   check(cast(player,zombie,"get_age",true).getImage().getStack().getLast() instanceof NullIota,"non-ageable reads null");
   cast(player,zombie,"nurture",false);
   var gated=spawn(level,EntityTypes.COW);cast(player,gated,"greater_pregxxy",false);check(gated.isAlive(),"real enlightenment tag prevents early greater casting");
   // Fixture supplies enlightenment via the actual advancement API, then casts the world-specific pattern.
   var adv=server.getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));
   for(String criterion:adv.value().criteria().keySet())player.getAdvancements().award(adv,criterion);
   check(new StaffCastEnv(player,InteractionHand.MAIN_HAND).isEnlightened(),"real advancement unlocks great spells");
   player.getInventory().add(new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));
   var parent=spawn(level,EntityTypes.COW);parent.setAge(0);
   long before=java.util.stream.StreamSupport.stream(level.getAllEntities().spliterator(),false).filter(e->e.getType()==EntityTypes.COW).count();
   cast(player,parent,"greater_pregxxy",true);check(parent.isDeadOrDying(),"greater breed kills parent");
   long babies=java.util.stream.StreamSupport.stream(level.getAllEntities().spliterator(),false).filter(e->e instanceof net.minecraft.world.entity.animal.cow.Cow c&&c.getAge()==-24000).count();
   check(babies>=2,"greater breed produces two baby cows");
   remainingBranches(player,level);
   var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),level.registryAccess());
   try {var msg=new MsgSyncConfigS2C(new PregxxyConfig.ServerConfig());MsgSyncConfigS2C.CODEC.encode(buf,msg);var decoded=MsgSyncConfigS2C.CODEC.decode(buf);check(decoded.getServerConfig().getServerConfigOption()==64&&buf.readableBytes()==0,"real config payload codec");}finally{buf.release();}
   Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));
   org.slf4j.LoggerFactory.getLogger("HeartxxyAcceptance").info("HEARTXXY ACCEPTANCE PASS");
  }catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HeartxxyAcceptance").error("HEARTXXY ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}
  finally{server.halt(false);}
 }
}
