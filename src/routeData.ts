import { defineRouteMiddleware } from '@astrojs/starlight/route-data';
import { getCollection } from 'astro:content';
import siteText from './generated/site-text.json';

const SITE = 'https://javai18n.dev';
const GITHUB = 'https://github.com/clydegerber';
const LICENSE = 'https://www.apache.org/licenses/LICENSE-2.0';

/** Each library's facts, from the Library entries in the Libraries bundle in i18n/. */
const FACTS = siteText.en.libraries;

/** Maps the hreflang values Starlight writes to locale prefixes ('' is English). */
const HREFLANG_PREFIX: Record<string, string> = { en: '', 'zh-CN': 'zh' };

/** Structured data for each library page, keyed by its slug without a locale prefix. */
const LIBRARIES: Record<string, Record<string, unknown>> = {
	'libraries/core': {
		name: 'i18n-core',
		codeRepository: `${GITHUB}/i18n-core`,
		programmingLanguage: 'Java',
		runtimePlatform: FACTS.core.requires,
	},
	'libraries/swing': {
		name: 'i18n-swing',
		codeRepository: `${GITHUB}/i18n-swing`,
		programmingLanguage: 'Java',
		runtimePlatform: FACTS.swing.requires,
	},
	'libraries/fx': {
		name: 'i18n-fx',
		codeRepository: `${GITHUB}/i18n-fx`,
		programmingLanguage: 'Java',
		runtimePlatform: FACTS.fx.requires,
	},
	'libraries/icui18n': {
		name: 'icui18n',
		codeRepository: `${GITHUB}/icui18n`,
		programmingLanguage: 'C++',
	},
};

/** The guides and the design principles page, which get TechArticle structured data. */
const ARTICLES = /^(guides\/.+|about\/design-principles)$/;

/** The maintainer, as the Contact page names him. */
const AUTHOR = { '@type': 'Person', name: 'Clyde Gerber', url: `${SITE}/about/contact/` };

let docIds: Promise<Set<string>> | undefined;

/** The ids of every page in the docs collection, translations included. */
function getDocIds(): Promise<Set<string>> {
	docIds ??= getCollection('docs').then((entries) => new Set(entries.map((e) => e.id)));
	return docIds;
}

/** The id a page with the given base slug has in the locale with the given prefix. */
function localizedId(prefix: string, base: string): string {
	if ('' === prefix) return base;
	return '' === base ? prefix : `${prefix}/${base}`;
}

export const onRequest = defineRouteMiddleware(async (context) => {
	const route = context.locals.starlightRoute;
	const prefix = route.locale ?? '';
	const base = '' === prefix ? route.id : route.id.slice(prefix.length).replace(/^\//, '');
	// The error page is also served at /404 with status 200. Keep it out of search results, and
	// don't name it as canonical or link its translations.
	if ('404' === route.id) {
		route.head = route.head.filter(
			(tag) => !('link' === tag.tag && ('canonical' === tag.attrs?.rel || 'alternate' === tag.attrs?.rel)),
		);
		route.head.push({ tag: 'meta', attrs: { name: 'robots', content: 'noindex' } });
		return;
	}

	const ids = await getDocIds();

	// Only advertise translations that exist. Starlight links every locale, including
	// pages that fall back to the English text.
	route.head = route.head.filter((tag) => {
		const hreflang = tag.attrs?.hreflang;
		if ('link' !== tag.tag || 'alternate' !== tag.attrs?.rel || 'string' !== typeof hreflang) return true;
		// Every locale has a home page, and the English one's collection id is not ''.
		if ('x-default' === hreflang || '' === base) return true;
		return ids.has(localizedId(HREFLANG_PREFIX[hreflang] ?? hreflang, base));
	});

	// A fallback page repeats the English text, so the English page is the canonical one.
	if (route.isFallback) {
		const englishUrl = new URL('' === base ? '/' : `/${base}/`, SITE).href;
		for (const tag of route.head) {
			if ('link' === tag.tag && 'canonical' === tag.attrs?.rel) tag.attrs.href = englishUrl;
			if ('meta' === tag.tag && 'og:url' === tag.attrs?.property) tag.attrs.content = englishUrl;
		}
		return;
	}

	const pageUrl = new URL(context.url.pathname, SITE).href;
	let data: Record<string, unknown> | undefined;
	if ('' === base) {
		data = {
			'@context': 'https://schema.org',
			'@type': 'WebSite',
			name: 'javai18n',
			url: pageUrl,
			inLanguage: route.lang,
			description: route.entry.data.description,
		};
	} else if (base in LIBRARIES) {
		data = {
			'@context': 'https://schema.org',
			'@type': 'SoftwareSourceCode',
			...LIBRARIES[base],
			url: pageUrl,
			description: route.entry.data.description,
			license: LICENSE,
		};
	} else if (ARTICLES.test(base)) {
		data = {
			'@context': 'https://schema.org',
			'@type': 'TechArticle',
			headline: route.entry.data.title,
			description: route.entry.data.description,
			url: pageUrl,
			inLanguage: route.lang,
			author: AUTHOR,
			isPartOf: { '@type': 'WebSite', name: 'javai18n', url: `${SITE}/` },
		};
	}
	if (undefined !== data) {
		route.head.push({
			tag: 'script',
			attrs: { type: 'application/ld+json' },
			content: JSON.stringify(data),
		});
	}
});
