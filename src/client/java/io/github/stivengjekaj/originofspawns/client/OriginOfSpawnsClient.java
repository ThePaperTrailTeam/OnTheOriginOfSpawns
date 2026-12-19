package io.github.stivengjekaj.originofspawns.client;

import io.github.stivengjekaj.originofspawns.client.render.GeneModelLayer;
import io.github.stivengjekaj.originofspawns.client.render.GeneModels;
import io.github.stivengjekaj.originofspawns.client.render.GeneTextures;
import io.github.stivengjekaj.originofspawns.client.render.GeneVisuals;
import io.github.stivengjekaj.originofspawns.client.render.MobInfoHud;
import io.github.stivengjekaj.originofspawns.client.screen.NotebookScreen;
import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.notebook.NotebookPayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.monster.creaking.CreakingModel;
import net.minecraft.client.model.monster.ravager.RavagerModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.model.animal.polarbear.PolarBearModel;
import net.minecraft.client.model.animal.bee.BeeModel;
import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.model.animal.dolphin.DolphinModel;
import net.minecraft.client.model.animal.panda.PandaModel;
import net.minecraft.client.model.animal.llama.LlamaModel;
import net.minecraft.client.model.animal.golem.IronGolemModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.monster.blaze.BlazeModel;
import net.minecraft.client.model.monster.breeze.BreezeModel;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.monster.hoglin.HoglinModel;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.monster.ghast.GhastModel;
import net.minecraft.client.model.monster.guardian.GuardianModel;
import net.minecraft.client.model.animal.camel.CamelModel;
import net.minecraft.client.model.animal.nautilus.NautilusModel;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.monster.phantom.PhantomModel;
import net.minecraft.client.model.monster.piglin.PiglinModel;
import net.minecraft.client.model.monster.piglin.ZombifiedPiglinModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.entity.BlazeRenderer;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.AbstractHoglinRenderer;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EndermiteRenderer;
import net.minecraft.client.renderer.entity.CreakingRenderer;
import net.minecraft.client.renderer.entity.RavagerRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.PolarBearRenderer;
import net.minecraft.client.renderer.entity.BeeRenderer;
import net.minecraft.client.renderer.entity.GoatRenderer;
import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.client.renderer.entity.PandaRenderer;
import net.minecraft.client.renderer.entity.LlamaRenderer;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.MagmaCubeRenderer;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.client.renderer.entity.CamelHuskRenderer;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.client.renderer.entity.ZombieNautilusRenderer;
import net.minecraft.client.renderer.entity.PhantomRenderer;
import net.minecraft.client.renderer.entity.PiglinRenderer;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.ZombifiedPiglinRenderer;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.CreakingRenderState;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.client.renderer.entity.state.GoatRenderState;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.client.renderer.entity.state.CamelRenderState;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.client.renderer.entity.state.NautilusRenderState;
import net.minecraft.client.renderer.entity.state.PhantomRenderState;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;
import net.minecraft.server.packs.PackType;

public class OriginOfSpawnsClient implements ClientModInitializer {
	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		ResourceLoader.get(PackType.CLIENT_RESOURCES)
				.registerReloadListener(OriginOfSpawns.id("gene_visuals"), new GeneVisuals());
		ResourceLoader.get(PackType.CLIENT_RESOURCES)
				.registerReloadListener(OriginOfSpawns.id("gene_models"), new GeneModels());
		io.github.stivengjekaj.originofspawns.client.player.PerkSenses.register();
		net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
				io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderer.LAYER,
				() -> io.github.stivengjekaj.originofspawns.client.render.finch.FinchModel.createLayer("finch"));
		net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
				io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderer.BABY_LAYER,
				() -> io.github.stivengjekaj.originofspawns.client.render.finch.FinchModel.createLayer("finch_baby"));
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
				io.github.stivengjekaj.originofspawns.registry.ModEntities.FINCH,
				io.github.stivengjekaj.originofspawns.client.render.finch.FinchRenderer::new);
		net.minecraft.client.gui.screens.MenuScreens.register(io.github.stivengjekaj.originofspawns.registry.ModBlocks.LAB_MENU,
				io.github.stivengjekaj.originofspawns.client.screen.LabScreen::new);
		net.minecraft.client.gui.screens.MenuScreens.register(io.github.stivengjekaj.originofspawns.registry.ModBlocks.SEQUENCER_MENU,
				io.github.stivengjekaj.originofspawns.client.screen.SequencerScreen::new);
		net.minecraft.client.gui.screens.MenuScreens.register(io.github.stivengjekaj.originofspawns.registry.ModBlocks.DESK_MENU,
				io.github.stivengjekaj.originofspawns.client.screen.RoyalSocietyDeskScreen::new);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(GeneTextures::clear));
		// The notebook of another player has no first start, so a new player reads it too.
		ClientPlayNetworking.registerGlobalReceiver(NotebookPayload.TYPE,
				(payload, context) -> context.client().gui.setScreen(payload.readOnly().isPresent()
						|| io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen.data().firstStartDone()
								? new NotebookScreen(payload)
								: new io.github.stivengjekaj.originofspawns.client.screen.FirstStartScreen(payload)));
		ClientPlayNetworking.registerGlobalReceiver(io.github.stivengjekaj.originofspawns.notebook.BeagleNotebookItem.VoyagePayload.TYPE,
				(payload, context) -> context.client().gui.setScreen(
						new io.github.stivengjekaj.originofspawns.client.screen.VoyagePagesScreen(payload.author(), payload.notebook())));
		ClientPlayNetworking.registerGlobalReceiver(io.github.stivengjekaj.originofspawns.export.ExportReadyPayload.TYPE,
				(payload, context) -> context.client().gui.hud.getChat().addClientSystemMessage(exportReady(payload)));
		io.github.stivengjekaj.originofspawns.client.MobInfoOptions.register();
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (stack.has(io.github.stivengjekaj.originofspawns.registry.ModComponents.DROP_GENES)) {
				lines.add(net.minecraft.network.chat.Component.translatable("item.originofspawns.carries_genes")
						.withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
			}
		});
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
				io.github.stivengjekaj.originofspawns.registry.ModBlocks.DISPLAY_CASE_ENTITY,
				io.github.stivengjekaj.originofspawns.client.render.museum.DisplayCaseRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
				io.github.stivengjekaj.originofspawns.registry.ModBlocks.SPECIMEN_JAR_ENTITY,
				io.github.stivengjekaj.originofspawns.client.render.museum.SpecimenJarRenderer::new);
		HudElementRegistry.attachElementAfter(VanillaHudElements.BOSS_BAR, OriginOfSpawns.id("mob_info"), new MobInfoHud());
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AbstractZombieRenderer<?, ?, ?>) {
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<ZombieRenderState, HumanoidModel<ZombieRenderState>>) renderer));
				if (renderer instanceof net.minecraft.client.renderer.entity.HuskRenderer) {
					helper.register(new io.github.stivengjekaj.originofspawns.client.render.MirageWaterLayer<>(
							(RenderLayerParent<ZombieRenderState, HumanoidModel<ZombieRenderState>>) renderer));
				}
			} else if (renderer instanceof AbstractSkeletonRenderer<?, ?>) {
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<SkeletonRenderState, SkeletonModel<SkeletonRenderState>>) renderer));
			} else if (renderer instanceof CreeperRenderer creeper) {
				helper.register(new GeneModelLayer<CreeperRenderState, CreeperModel>(creeper));
			} else if (renderer instanceof PillagerRenderer pillager) {
				helper.register(new GeneModelLayer<IllagerRenderState, IllagerModel<IllagerRenderState>>(pillager));
			} else if (renderer instanceof VindicatorRenderer vindicator) {
				helper.register(new GeneModelLayer<IllagerRenderState, IllagerModel<IllagerRenderState>>(vindicator));
			} else if (renderer instanceof EvokerRenderer<?>) {
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<EvokerRenderState, IllagerModel<EvokerRenderState>>) renderer));
			} else if (renderer instanceof EndermanRenderer enderman) {
				helper.register(new GeneModelLayer<EndermanRenderState, EndermanModel<EndermanRenderState>>(enderman));
			} else if (renderer instanceof EndermiteRenderer) {
				// The endermite model takes any entity render state, so the layer sees it as a model of the living one.
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<LivingEntityRenderState, EntityModel<LivingEntityRenderState>>) (Object) renderer));
			} else if (renderer instanceof CreakingRenderer<?>) {
				helper.register(new GeneModelLayer<>((RenderLayerParent<CreakingRenderState, CreakingModel>) renderer));
			} else if (renderer instanceof RavagerRenderer ravager) {
				helper.register(new GeneModelLayer<RavagerRenderState, RavagerModel>(ravager));
			} else if (renderer instanceof WolfRenderer wolf) {
				helper.register(new GeneModelLayer<WolfRenderState, WolfModel>(wolf));
			} else if (renderer instanceof PolarBearRenderer bear) {
				helper.register(new GeneModelLayer<PolarBearRenderState, PolarBearModel>(bear));
			} else if (renderer instanceof BeeRenderer bee) {
				helper.register(new GeneModelLayer<BeeRenderState, BeeModel>(bee));
			} else if (renderer instanceof GoatRenderer goat) {
				helper.register(new GeneModelLayer<GoatRenderState, GoatModel>(goat));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.ChickenRenderer chicken) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.ChickenRenderState,
						net.minecraft.client.model.animal.chicken.ChickenModel>(chicken));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.CowRenderer
					|| renderer instanceof net.minecraft.client.renderer.entity.MushroomCowRenderer) {
				// The cow model takes any living render state, so the layer sees it as a model of the living one.
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<LivingEntityRenderState, EntityModel<LivingEntityRenderState>>) (Object) renderer));
			} else if (renderer instanceof DolphinRenderer dolphin) {
				helper.register(new GeneModelLayer<DolphinRenderState, DolphinModel>(dolphin));
			} else if (renderer instanceof PandaRenderer panda) {
				helper.register(new GeneModelLayer<PandaRenderState, PandaModel>(panda));
			} else if (renderer instanceof LlamaRenderer llama) {
				helper.register(new GeneModelLayer<LlamaRenderState, LlamaModel>(llama));
			} else if (renderer instanceof IronGolemRenderer golem) {
				helper.register(new GeneModelLayer<IronGolemRenderState, IronGolemModel>(golem));
			} else if (renderer instanceof SilverfishRenderer) {
				// The silverfish model takes any entity render state, so the layer sees it as a model of the living one.
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<LivingEntityRenderState, EntityModel<LivingEntityRenderState>>) (Object) renderer));
			} else if (renderer instanceof WitchRenderer witch) {
				helper.register(new GeneModelLayer<WitchRenderState, WitchModel>(witch));
			} else if (renderer instanceof BreezeRenderer breeze) {
				helper.register(new GeneModelLayer<BreezeRenderState, BreezeModel>(breeze));
			} else if (renderer instanceof BlazeRenderer blaze) {
				helper.register(new GeneModelLayer<LivingEntityRenderState, BlazeModel>(blaze));
			} else if (renderer instanceof CamelHuskRenderer camel) {
				helper.register(new GeneModelLayer<CamelRenderState, CamelModel>(camel));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.CamelRenderer camel) {
				helper.register(new GeneModelLayer<CamelRenderState, CamelModel>(camel));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.StriderRenderer strider) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.StriderRenderState,
						net.minecraft.client.model.monster.strider.StriderModel>(strider));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.ArmadilloRenderer armadillo) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.ArmadilloRenderState,
						net.minecraft.client.model.animal.armadillo.ArmadilloModel>(armadillo));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.FrogRenderer frog) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.FrogRenderState,
						net.minecraft.client.model.animal.frog.FrogModel>(frog));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.TurtleRenderer turtle) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.TurtleRenderState,
						net.minecraft.client.model.animal.turtle.TurtleModel>(turtle));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.FoxRenderer fox) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.FoxRenderState,
						net.minecraft.client.model.animal.fox.FoxModel>(fox));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.RabbitRenderer rabbit) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.RabbitRenderState,
						net.minecraft.client.model.animal.rabbit.RabbitModel>(rabbit));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.CatRenderer cat) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.CatRenderState,
						net.minecraft.client.model.animal.feline.AbstractFelineModel<net.minecraft.client.renderer.entity.state.CatRenderState>>(cat));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.OcelotRenderer ocelot) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.FelineRenderState,
						net.minecraft.client.model.animal.feline.AbstractFelineModel<net.minecraft.client.renderer.entity.state.FelineRenderState>>(ocelot));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.ShulkerRenderer shulker) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.ShulkerRenderState,
						net.minecraft.client.model.monster.shulker.ShulkerModel>(shulker));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.SheepRenderer sheep) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.SheepRenderState,
						net.minecraft.client.model.animal.sheep.SheepModel>(sheep));
			} else if (renderer instanceof ZombieNautilusRenderer nautilus) {
				helper.register(new GeneModelLayer<NautilusRenderState, NautilusModel>(nautilus));
			} else if (renderer instanceof UndeadHorseRenderer horse) {
				helper.register(new GeneModelLayer<EquineRenderState, AbstractEquineModel<EquineRenderState>>(horse));
			} else if (renderer instanceof GuardianRenderer guardian) {
				helper.register(new GeneModelLayer<GuardianRenderState, GuardianModel>(guardian));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.WardenRenderer warden) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.WardenRenderState,
						net.minecraft.client.model.monster.warden.WardenModel>(warden));
			} else if (renderer instanceof net.minecraft.client.renderer.entity.WitherBossRenderer wither) {
				helper.register(new GeneModelLayer<net.minecraft.client.renderer.entity.state.WitherRenderState,
						net.minecraft.client.model.monster.wither.WitherBossModel>(wither));
			} else if (renderer instanceof GhastRenderer ghast) {
				helper.register(new GeneModelLayer<GhastRenderState, GhastModel>(ghast));
			} else if (renderer instanceof PhantomRenderer phantom) {
				helper.register(new GeneModelLayer<PhantomRenderState, PhantomModel>(phantom));
			} else if (renderer instanceof PiglinRenderer piglin) {
				helper.register(new GeneModelLayer<PiglinRenderState, PiglinModel>(piglin));
			} else if (renderer instanceof ZombifiedPiglinRenderer zombified) {
				helper.register(new GeneModelLayer<ZombifiedPiglinRenderState, ZombifiedPiglinModel>(zombified));
			} else if (renderer instanceof AbstractHoglinRenderer<?>) {
				helper.register(new GeneModelLayer<>((RenderLayerParent<HoglinRenderState, HoglinModel>) renderer));
			} else if (renderer instanceof SlimeRenderer || renderer instanceof MagmaCubeRenderer) {
				// The slime model takes any entity render state, so the layer sees it as a model of the living one.
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<LivingEntityRenderState, EntityModel<LivingEntityRenderState>>) (Object) renderer));
			} else if (renderer instanceof SpiderRenderer<?>) {
				helper.register(new GeneModelLayer<>(
						(RenderLayerParent<LivingEntityRenderState, SpiderModel>) renderer));
			}
		});
	}

	/**
	 * Returns the message of a ready export, with a link that opens the folder. A test reads it.
	 */
	public static net.minecraft.network.chat.Component exportReady(
			io.github.stivengjekaj.originofspawns.export.ExportReadyPayload payload) {
		net.minecraft.network.chat.Component link = net.minecraft.network.chat.Component.literal(payload.label())
				.withStyle(style -> style.withUnderlined(true).withColor(net.minecraft.ChatFormatting.GOLD)
						.withClickEvent(new net.minecraft.network.chat.ClickEvent.OpenFile(payload.folder())));
		return net.minecraft.network.chat.Component.translatable("message.originofspawns.export.ready", link);
	}
}
