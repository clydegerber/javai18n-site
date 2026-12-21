// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';

// https://astro.build/config
export default defineConfig({
	site: 'https://javai18n.dev',
	integrations: [
		starlight({
			title: 'javai18n',
			description: 'Locale-aware Java components that update instantly when your application locale changes.',
			social: [
				{ icon: 'github', label: 'GitHub', href: 'https://github.com/clydegerber' },
			],
			defaultLocale: 'root',
			locales: {
				root: { label: 'English', lang: 'en' },
				fr:   { label: 'Français', lang: 'fr' },
				de:   { label: 'Deutsch', lang: 'de' },
				es:   { label: 'Español', lang: 'es' },
				it:   { label: 'Italiano', lang: 'it' },
				ja:   { label: '日本語', lang: 'ja' },
				ko:   { label: '한국어', lang: 'ko' },
				zh:   { label: '中文', lang: 'zh-CN' },
			},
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
			components: {
				Hero: './src/components/Hero.astro',
			},
		}),
	],
});
