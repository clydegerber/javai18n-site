// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';
import sitemap from '@astrojs/sitemap';

const locales = {
	root: { label: 'English', lang: 'en' },
	fr:   { label: 'Français', lang: 'fr' },
	de:   { label: 'Deutsch', lang: 'de' },
	es:   { label: 'Español', lang: 'es' },
	it:   { label: 'Italiano', lang: 'it' },
	ja:   { label: '日本語', lang: 'ja' },
	ko:   { label: '한국어', lang: 'ko' },
	zh:   { label: '中文', lang: 'zh-CN' },
};

// https://astro.build/config
export default defineConfig({
	site: 'https://javai18n.dev',
	integrations: [
		// Starlight adds this sitemap itself unless the site configures one. It is configured
		// here, with the same languages, so that it also lists the demo, which is a plain page
		// in public/ that Starlight does not know about.
		sitemap({
			i18n: {
				defaultLocale: 'root',
				locales: Object.fromEntries(Object.entries(locales).map(([key, { lang }]) => [key, lang])),
			},
			customPages: ['https://javai18n.dev/demo/'],
		}),
		starlight({
			title: 'javai18n',
			description: 'Locale-aware Java components that update instantly when your application locale changes.',
			social: [
				{ icon: 'github', label: 'GitHub', href: 'https://github.com/clydegerber?tab=repositories&q=i18n' },
			],
			head: [
				// The social card. Its source is design/og-card.html, rendered at 1200x630.
				{ tag: 'meta', attrs: { property: 'og:image', content: 'https://javai18n.dev/og-image.png' } },
				{ tag: 'meta', attrs: { property: 'og:image:width', content: '1200' } },
				{ tag: 'meta', attrs: { property: 'og:image:height', content: '630' } },
				{ tag: 'meta', attrs: { property: 'og:image:alt', content: 'Java internationalization by design: i18n-core, i18n-swing, i18n-fx and icui18n' } },
				{ tag: 'meta', attrs: { name: 'twitter:image', content: 'https://javai18n.dev/og-image.png' } },
			],
			defaultLocale: 'root',
			locales,
			sidebar: [
				{
					label: 'Libraries',
					translations: {
						fr: 'Bibliothèques',
						de: 'Bibliotheken',
						es: 'Bibliotecas',
						it: 'Librerie',
						ja: 'ライブラリ',
						ko: '라이브러리',
						zh: '库',
					},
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
					label: 'Guides',
					translations: {
						fr: 'Guides',
						de: 'Anleitungen',
						es: 'Guías',
						it: 'Guide',
						ja: 'ガイド',
						ko: '가이드',
						zh: '指南',
					},
					items: [{ autogenerate: { directory: 'guides' } }],
				},
				{
					label: 'About',
					translations: {
						fr: 'À propos',
						de: 'Über',
						es: 'Acerca de',
						it: 'Informazioni',
						ja: 'について',
						ko: '소개',
						zh: '关于',
					},
					items: [
						{
							label: 'Design Principles',
							translations: {
								fr: 'Principes de conception',
								de: 'Designprinzipien',
								es: 'Principios de diseño',
								it: 'Principi di progettazione',
								ja: '設計原則',
								ko: '설계 원칙',
								zh: '设计原则',
							},
							slug: 'about/design-principles',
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
