import { defineCollection } from 'astro:content';
import { docsLoader } from '@astrojs/starlight/loaders';
import { docsSchema, i18nSchema } from '@astrojs/starlight/schema';
import siteText from './generated/site-text.json';

/** Starlight's language tag for each of the site's languages whose tag differs from its prefix. */
const LANGS: Record<string, string> = { zh: 'zh-CN' };

export const collections = {
	// The pages, written from the bundles in i18n/ by doc-pages.mjs.
	docs: defineCollection({ loader: docsLoader(), schema: docsSchema() }),
	// Starlight's interface strings, from the StarlightText bundles in i18n/. Each entry's id
	// is a language tag, which Starlight matches to a locale's lang.
	i18n: defineCollection({
		loader: () =>
			Object.entries(siteText).map(([lang, parts]) => ({ id: LANGS[lang] ?? lang, ...parts.starlight })),
		schema: i18nSchema(),
	}),
};
