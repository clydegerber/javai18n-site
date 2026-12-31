// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';
import sitemap from '@astrojs/sitemap';
import { readFileSync } from 'node:fs';
import { docPages } from './doc-pages.mjs';
import { javadocPages } from './javadoc-pages.mjs';

// The site's text, generated from i18n-core resource bundles by i18n/build.sh.
const siteText = JSON.parse(readFileSync(new URL('./src/generated/site-text.json', import.meta.url), 'utf8'));

/** Each language's tag where it differs from its key in the site text. Starlight keys label translations by tag. */
const languageTags = { zh: 'zh-CN' };

/** A sidebar label in English, with its translations for Starlight. */
function sidebarLabel(key) {
	const translations = Object.fromEntries(
		Object.keys(siteText)
			.filter((lang) => 'en' !== lang)
			.map((lang) => [languageTags[lang] ?? lang, siteText[lang].sidebar[key]]),
	);
	return { label: siteText.en.sidebar[key], translations };
}

/** Starlight's locales. Each one's label, its name in its own language, comes from its SiteText bundle. */
const locales = Object.fromEntries(
	Object.entries({ root: 'en', fr: 'fr', de: 'de', es: 'es', it: 'it', ja: 'ja', ko: 'ko', zh: languageTags.zh }).map(
		([key, lang]) => [key, { label: siteText['root' === key ? 'en' : key].site.languageName, lang }],
	),
);

// https://astro.build/config
export default defineConfig({
	site: 'https://javai18n.dev',
	integrations: [
		// Writes the documentation pages from the bundles, before Starlight reads them.
		docPages(),
		// Adds canonical links to the hosted Javadoc after the build.
		javadocPages(),
		// Starlight adds this sitemap itself unless the site configures one. It is configured
		// here, with Starlight's languages, so that the sitemap is set up in one place.
		sitemap({
			// The hosted Javadoc is static files in public/, which the sitemap doesn't see. List
			// each library's entry points; crawlers reach the class pages from them. Cloudflare
			// serves these without the .html ending. The module summary stands for the library's
			// /docs/ folder, whose page redirects to it and names it as canonical.
			customPages: ['core', 'swing', 'fx'].flatMap((lib) => [
				`https://javai18n.dev/docs/${lib}/dev.javai18n.${lib}/module-summary`,
				`https://javai18n.dev/docs/${lib}/allclasses-index`,
				`https://javai18n.dev/docs/${lib}/dev.javai18n.${lib}/dev/javai18n/${lib}/package-summary`,
			]),
			i18n: {
				defaultLocale: 'root',
				locales: Object.fromEntries(Object.entries(locales).map(([key, { lang }]) => [key, lang])),
			},
		}),
		starlight({
			title: siteText.en.site.siteName,
			description: siteText.en.metadata.description,
			social: [
				{ icon: 'github', label: 'GitHub', href: 'https://github.com/clydegerber?tab=repositories&q=i18n' },
			],
			head: [
				// The social card. Its source is design/og-card.html, rendered at 1200x630.
				{ tag: 'meta', attrs: { property: 'og:image', content: 'https://javai18n.dev/og-image.png' } },
				{ tag: 'meta', attrs: { property: 'og:image:width', content: '1200' } },
				{ tag: 'meta', attrs: { property: 'og:image:height', content: '630' } },
				{ tag: 'meta', attrs: { property: 'og:image:alt', content: siteText.en.metadata.socialImageAlt } },
				{ tag: 'meta', attrs: { name: 'twitter:image', content: 'https://javai18n.dev/og-image.png' } },
			],
			defaultLocale: 'root',
			locales,
			sidebar: [
				{
					...sidebarLabel('libraries'),
					items: [
						{
							label: 'i18n-core',
							slug: 'libraries/core',
						},
						{
							label: 'i18n-swing',
							slug: 'libraries/swing',
						},
						{
							label: 'i18n-fx',
							slug: 'libraries/fx',
						},
						{
							label: 'icui18n',
							badge: { text: 'C++', variant: 'default' },
							slug: 'libraries/icui18n',
						},
					],
				},
				{
					...sidebarLabel('designPrinciples'),
					slug: 'about/design-principles',
				},
				{
					...sidebarLabel('guides'),
					items: [
						'guides/spring-integration',
						'guides/vaadin-integration',
						'guides/validation-integration',
						'guides/micronaut-integration',
						'guides/quarkus-integration',
						'guides/how-this-site-uses-i18n-core',
					],
				},
				{
					// These pages keep their /guides/ addresses, so links to them still work.
					...sidebarLabel('tips'),
					items: ['guides/modular-resource-bundle-routing', 'guides/surefire-locale-trap'],
				},
				{
					...sidebarLabel('about'),
					items: [
						{
							...sidebarLabel('contact'),
							slug: 'about/contact',
						},
					],
				},
			],
			customCss: ['./src/styles/custom.css'],
			routeMiddleware: './src/routeData.ts',
			components: {
				Hero: './src/components/Hero.astro',
			},
		}),
	],
});
