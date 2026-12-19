package io.github.stivengjekaj.originofspawns.notebook;

import java.util.List;

import io.github.stivengjekaj.originofspawns.OriginOfSpawns;
import io.github.stivengjekaj.originofspawns.evolution.BiomeCategory;
import io.github.stivengjekaj.originofspawns.evolution.Convergences;
import io.github.stivengjekaj.originofspawns.evolution.FamilyResult;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;

/**
 * The pages of the notebook: one page for each species, the matches of convergent evolution of the species that the
 * player discovered, and the knowledge of the player in tenths of a percent. The server sends them when a player opens the
 * notebook.
 */
public record NotebookPayload(List<Page> pages, List<Convergences.Match> convergences, int knowledge, long today,
		java.util.Optional<ReadOnly> readOnly, WorldPages world, PedigreePages pedigree, VoyagePages voyage,
		FossilPages fossils, RedQueenPage redQueen, LineagePages lineage,
		FamilyTreePages familyTree,
		java.util.Optional<io.github.stivengjekaj.originofspawns.evolution.Seasons.Season> season)
		implements CustomPacketPayload {
	public static final Type<NotebookPayload> TYPE = new Type<>(OriginOfSpawns.id("notebook"));

	/**
	 * The frequency of one gene in one biome category.
	 */
	public record Entry(BiomeCategory category, Identifier gene, float frequency, long vestigialEnd) {
		static final StreamCodec<RegistryFriendlyByteBuf, BiomeCategory> CATEGORY_CODEC =
				ByteBufCodecs.VAR_INT.map(index -> BiomeCategory.values()[index], BiomeCategory::ordinal).cast();

		public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
				CATEGORY_CODEC, Entry::category,
				Identifier.STREAM_CODEC.cast(), Entry::gene,
				ByteBufCodecs.FLOAT.cast(), Entry::frequency,
				ByteBufCodecs.VAR_LONG.cast(), Entry::vestigialEnd,
				Entry::new);

		public Entry(BiomeCategory category, Identifier gene, float frequency) {
			this(category, gene, frequency, -1L);
		}

		/**
		 * Returns true if the gene is vestigial in the pool of the category.
		 */
		public boolean vestigial() {
			return vestigialEnd >= 0L;
		}
	}

	/**
	 * One family name of a species, and how much the player knows about it.
	 */
	public record FamilyEntry(String key, FamilyResult.Kind kind, Knowledge knowledge) {
		private static final StreamCodec<RegistryFriendlyByteBuf, Knowledge> KNOWLEDGE_CODEC =
				ByteBufCodecs.VAR_INT.map(index -> Knowledge.values()[index], Knowledge::ordinal).cast();

		private static final StreamCodec<RegistryFriendlyByteBuf, FamilyResult.Kind> KIND_CODEC =
				ByteBufCodecs.VAR_INT.map(index -> FamilyResult.Kind.values()[index], FamilyResult.Kind::ordinal).cast();

		public static final StreamCodec<RegistryFriendlyByteBuf, FamilyEntry> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8.cast(), FamilyEntry::key,
				KIND_CODEC, FamilyEntry::kind,
				KNOWLEDGE_CODEC, FamilyEntry::knowledge,
				FamilyEntry::new);

		/**
		 * Tells if the player knows the family.
		 */
		public boolean found() {
			return knowledge == Knowledge.KNOWN;
		}
	}

	/**
	 * The history of one category for the chart: the 5 genes with the highest frequency now, and their frequency on
	 * each day from the first day. The values are by gene, then by day. A day can be extinct.
	 */
	public record History(BiomeCategory category, long firstDay, List<Identifier> genes, List<Float> values,
			List<Boolean> extinct) {
		public static final StreamCodec<RegistryFriendlyByteBuf, History> STREAM_CODEC = StreamCodec.composite(
				Entry.CATEGORY_CODEC, History::category,
				ByteBufCodecs.VAR_LONG.cast(), History::firstDay,
				Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).cast(), History::genes,
				ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()).cast(), History::values,
				ByteBufCodecs.BOOL.apply(ByteBufCodecs.list()).cast(), History::extinct,
				History::new);

		public int days() {
			return extinct.size();
		}

		public float value(int gene, int day) {
			return values.get(gene * days() + day);
		}
	}

	/**
	 * The split day of one family in one category.
	 */
	public record Split(BiomeCategory category, String family, long day) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Split> STREAM_CODEC = StreamCodec.composite(
				Entry.CATEGORY_CODEC, Split::category,
				ByteBufCodecs.STRING_UTF8.cast(), Split::family,
				ByteBufCodecs.VAR_LONG.cast(), Split::day,
				Split::new);
	}

	/**
	 * The page of one species: its genes, with their frequencies, its family names, the categories where it is
	 * extinct now, the prediction of each category, the history of each category, and the split days.
	 */
	public record Page(Identifier species, List<Entry> entries, List<FamilyEntry> families, List<BiomeCategory> extinct,
			List<Component> predictions, List<History> history, List<Split> splits, List<Component> parasites) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Page> STREAM_CODEC = StreamCodec.composite(
				Identifier.STREAM_CODEC.cast(), Page::species,
				Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::entries,
				FamilyEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::families,
				Entry.CATEGORY_CODEC.apply(ByteBufCodecs.list()), Page::extinct,
				ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::predictions,
				History.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::history,
				Split.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::splits,
				ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Page::parasites,
				Page::new);

		/**
		 * Returns the parasite line of the category, or an empty text when no mob of the pool had a parasite.
		 */
		public Component parasite(BiomeCategory category) {
			return parasites.size() > category.ordinal() ? parasites.get(category.ordinal()) : Component.empty();
		}

		/**
		 * Returns the prediction of the category.
		 */
		public Component prediction(BiomeCategory category) {
			return predictions.size() > category.ordinal() ? predictions.get(category.ordinal()) : Component.empty();
		}
	}

	public static final StreamCodec<RegistryFriendlyByteBuf, NotebookPayload> STREAM_CODEC = StreamCodec.composite(
			Page.STREAM_CODEC.apply(ByteBufCodecs.list()), NotebookPayload::pages,
			Convergences.Match.STREAM_CODEC.apply(ByteBufCodecs.list()), NotebookPayload::convergences,
			ByteBufCodecs.VAR_INT.cast(), NotebookPayload::knowledge,
			ByteBufCodecs.VAR_LONG.cast(), NotebookPayload::today,
			ByteBufCodecs.optional(ReadOnly.STREAM_CODEC), NotebookPayload::readOnly,
			WorldPages.STREAM_CODEC, NotebookPayload::world,
			PedigreePages.STREAM_CODEC, NotebookPayload::pedigree,
			VoyagePages.STREAM_CODEC, NotebookPayload::voyage,
			FossilPages.STREAM_CODEC, NotebookPayload::fossils,
			RedQueenPage.STREAM_CODEC, NotebookPayload::redQueen,
			LineagePages.STREAM_CODEC, NotebookPayload::lineage,
			FamilyTreePages.STREAM_CODEC, NotebookPayload::familyTree,
			ByteBufCodecs.optional(io.github.stivengjekaj.originofspawns.evolution.Seasons.Season.STREAM_CODEC).cast(),
			NotebookPayload::season,
			NotebookPayload::new);

	/**
	 * The notebook of another player: the name of its owner, and its pages. The reader learns nothing from them.
	 */
	public record ReadOnly(String owner, NotebookCopy pages) {
		public static final StreamCodec<RegistryFriendlyByteBuf, ReadOnly> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8.cast(), ReadOnly::owner,
				NotebookCopy.STREAM_CODEC, ReadOnly::pages,
				ReadOnly::new);
	}

	@Override
	public Type<NotebookPayload> type() {
		return TYPE;
	}
}
