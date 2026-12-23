/*
 * The site's text, as the i18n-core bundles in i18n/ provide it through
 * src/generated/site-text.json.
 */
import siteText from '../generated/site-text.json';

type Language = keyof typeof siteText;
type Part = keyof (typeof siteText)['en'];
type Route = { locale: string | undefined; isFallback?: boolean };

/**
 * The language a page's text is in. A page that falls back to English keeps all of its
 * text in English, so the parts the bundles provide match the rest of the page.
 */
export function pageLanguage(route: Route): Language {
	return (route.isFallback ? 'en' : (route.locale ?? 'en')) as Language;
}

/** The prefix of links to other pages in a page's language: '' for English, '/fr' for French. */
export function linkPrefix(route: Route): string {
	const language = pageLanguage(route);
	return 'en' === language ? '' : `/${language}`;
}

/**
 * A value from the bundles: a string, an array of strings, or a typed entry's attributes.
 * The generated file's shape varies by key, so the components say which they expect.
 */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
export type Value = any;

/**
 * One part of the site's text, in a page's language. Most values are strings; a typed
 * entry, such as a home page feature card, is an object of its attributes, and an array
 * is a list.
 */
export function partText<P extends Part>(route: Route, part: P): Record<string, Value> {
	return siteText[pageLanguage(route)][part] as unknown as Record<string, Value>;
}

/** Replaces {0}, {1} and so on in a pattern with the given values. */
export function format(pattern: string, ...values: string[]): string {
	return pattern.replace(/\{(\d+)\}/g, (match, index) => values[Number(index)] ?? match);
}
