/*
 * Writes /llms-full.txt: the summary from public/llms.txt followed by the full English text of
 * every documentation page, for AI tools that read one file instead of crawling. The pages are
 * written from the bundles in i18n/, so this file follows them on every build.
 */
import type { APIRoute } from 'astro';
import { getCollection } from 'astro:content';
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import siteText from '../generated/site-text.json';

const SITE = 'https://javai18n.dev';

/** The English pages, in sidebar order. */
const PAGES = [
	'libraries/core',
	'libraries/swing',
	'libraries/fx',
	'libraries/icui18n',
	'guides/how-this-site-uses-i18n-core',
	'guides/modular-resource-bundle-routing',
	'guides/surefire-locale-trap',
	'about/design-principles',
	'about/contact',
];

const FACTS = siteText.en.libraries as Record<string, { version?: string; requires?: string }>;

/** Turns a page's MDX into plain Markdown: drops imports and the site's components, keeps their text. */
function toMarkdown(body: string): string {
	const out: string[] = [];
	// The fence that opened the current code block. Markdown closes a block only with a fence of
	// the same character that is at least as long, so a ```` block can contain ``` lines.
	let fence: string | undefined;
	for (const line of body.split('\n')) {
		const marker = line.match(/^\s*(`{3,}|~{3,})/)?.[1];
		if (undefined !== fence) {
			if (undefined !== marker && marker[0] === fence[0] && marker.length >= fence.length && '' === line.trim().slice(marker.length)) {
				fence = undefined;
			}
			out.push(line);
			continue;
		}
		if (undefined !== marker) {
			fence = marker;
			out.push(line);
			continue;
		}
		if (/^import\s.+from\s/.test(line)) continue;
		const facts = line.match(/^<LibraryFacts library="([^"]+)" \/>$/);
		if (null !== facts) {
			const { version, requires } = FACTS[facts[1]] ?? {};
			const parts = [version && `Latest version: ${version}`, requires && `Requires: ${requires}`].filter(Boolean);
			if (0 < parts.length) out.push(`${parts.join('. ')}.`);
			continue;
		}
		const tab = line.match(/^<TabItem label="([^"]+)">$/);
		if (null !== tab) {
			out.push(`**${tab[1]}**`);
			continue;
		}
		const aside = line.match(/^<Aside[^>]*?(?: title="([^"]+)")?[^>]*>$/);
		if (null !== aside) {
			if (aside[1]) out.push(`**${aside[1]}**`);
			continue;
		}
		if (/^<\/?(Tabs|TabItem|Aside|FileTree)>$|^<(SeeAlso|HomeBody)\b[^>]*\/>$/.test(line)) continue;
		// Site-relative links become absolute, so they still work outside the site.
		out.push(line.replace(/\]\(\//g, `](${SITE}/`));
	}
	return out.join('\n').replace(/\n{3,}/g, '\n\n').trim();
}

export const GET: APIRoute = async () => {
	const entries = new Map((await getCollection('docs')).map((entry) => [entry.id, entry]));
	const sections = [readFileSync(join(process.cwd(), 'public', 'llms.txt'), 'utf8').trim()];
	for (const id of PAGES) {
		const entry = entries.get(id);
		if (undefined === entry) throw new Error(`llms-full.txt: no page ${id}`);
		sections.push(
			[
				`# ${entry.data.title}`,
				`Source: ${SITE}/${id}/`,
				`> ${entry.data.description}`,
				toMarkdown(entry.body ?? ''),
			].join('\n\n'),
		);
	}
	return new Response(sections.join('\n\n---\n\n') + '\n', {
		headers: { 'Content-Type': 'text/plain; charset=utf-8' },
	});
};
