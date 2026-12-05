package justfatlard.pandorical_geyser;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import justfatlard.pandorical.gametest.ServerSmoke;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.impl.registry.sync.RegistrySyncManager;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.geysermc.api.Geyser;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

/**
 * The mod on a server with Geyser's API and no Geyser: what a server whose Geyser did not start
 * looks like, and the only one a test can make without a Bedrock listener on a port.
 *
 * <p>In the mod's own package, so the tests reach the conversion's parts without widening them.
 * What needs a running Geyser (its block, item and pack events, a Bedrock player joining) is not
 * here: nothing short of Geyser and a Bedrock client reaches it.
 */
public class GeyserTests {

	/**
	 * Loaded and started: its entrypoint ran, Geyser's absence was met with a log line rather than a
	 * crash, and both mixins bound, the server's main and Fabric API's registry sync. That last is the
	 * hack the readme warns a Fabric API update can break, which is meant to stop the server starting
	 * rather than turn Bedrock players away quietly: this is where it would stop.
	 */
	@GameTest
	public void loadsAndBindsWithoutGeyser(GameTestHelper helper) {
		ServerSmoke.loaded(helper, "pandorical-geyser");
		helper.assertFalse(Geyser.isRegistered(),
			Component.literal("a Geyser is registered in this run, which these tests are written to run without"));
		boolean bound = Arrays.stream(RegistrySyncManager.class.getDeclaredMethods())
			.anyMatch(method -> method.getName().endsWith("pandoricalGeyser$skipBedrock"));
		helper.assertTrue(bound, Component.literal("the registry sync check is not skipped for Bedrock players: the mixin is not in RegistrySyncManager"));
		helper.succeed();
	}

	/**
	 * Asked at every login, a Bedrock check that throws must answer "Java" rather than turn every
	 * login away. With no Geyser, Geyser's API throws on every question, so this is that path.
	 */
	@GameTest
	public void aBedrockCheckThatFailsTakesThePlayerAsJava(GameTestHelper helper) {
		helper.assertFalse(Main.isBedrock(UUID.randomUUID()),
			Component.literal("a player Geyser could not be asked about was taken for Bedrock"));
		helper.succeed();
	}

	/**
	 * Minecraft's own block models, which a dedicated server lacks, are in the jar as the parents a
	 * modded model reads: taken from the game jar at build time, so a build that lost them would
	 * draw every modded slab and stair as a plain box.
	 */
	@GameTest
	public void theVanillaBlockModelsAreBundled(GameTestHelper helper) {
		Optional<JsonObject> slab = JavaModels.model(Identifier.withDefaultNamespace("block/slab"));
		helper.assertTrue(slab.isPresent(), Component.literal("minecraft:block/slab is not among the bundled models"));
		JsonArray elements = slab.get().getAsJsonArray("elements");
		helper.assertTrue(elements != null && elements.size() == 1, Component.literal("the bundled slab has no single element: " + elements));
		JsonObject half = elements.get(0).getAsJsonObject();
		helper.assertTrue(is(half.getAsJsonArray("from"), 0, 0, 0) && is(half.getAsJsonArray("to"), 16, 8, 16),
			Component.literal("the bundled slab is not the bottom half of a block: " + half.get("from") + " to " + half.get("to")));
		helper.assertTrue(JavaModels.model(Identifier.fromNamespaceAndPath("nosuchmod", "block/nothing")).isEmpty(),
			Component.literal("a model nobody has was found"));
		helper.succeed();
	}

	/**
	 * A vanilla texture is named as Bedrock names it, through the bundled table from GeyserMC's
	 * PackConverter: Java's oak_planks is Bedrock's planks_oak.
	 */
	@GameTest
	public void vanillaTexturesTakeTheirBedrockNames(GameTestHelper helper) {
		Optional<BlockTextures.Texture> planks = BlockTextures.of(Identifier.withDefaultNamespace("block/oak_planks"));
		helper.assertTrue(planks.isPresent(), Component.literal("minecraft:block/oak_planks has no Bedrock texture"));
		helper.assertTrue(planks.get().path().equals("textures/blocks/planks_oak"),
			Component.literal("oak planks are drawn from " + planks.get().path() + ", not Bedrock's textures/blocks/planks_oak"));
		helper.assertTrue(BlockTextures.of(Identifier.fromNamespaceAndPath("nosuchmod", "block/nothing")).isEmpty(),
			Component.literal("a texture nobody has was found"));
		helper.succeed();
	}

	private static boolean is(JsonArray point, float x, float y, float z) {
		return point != null && point.size() == 3
			&& point.get(0).getAsFloat() == x && point.get(1).getAsFloat() == y && point.get(2).getAsFloat() == z;
	}
}
