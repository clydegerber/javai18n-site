// @ts-check
import { mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { dirname, relative } from 'node:path';
import { fileURLToPath } from 'node:url';

/**
 * Writes the documentation pages' MDX files, in src/content/docs/, from the page bundles in
 * i18n/. The bundles reach the build through src/generated/site-text.json, which
 * i18n/build.sh writes. For each page, the JSON file has its path, title and description,
 * its outline, which lists the keys of its blocks in order, and the blocks themselves:
 * headings, paragraphs, code blocks and components, in Markdown. A language gets a page only
 * when it has its own bundle for it ("translated"); otherwise Starlight shows the English
 * page with a notice that it is not translated.
 *
 * The files are build output, like dist/, and are not committed: edit the bundles instead.
 */

const SITE_TEXT = new URL('./src/generated/site-text.json', import.meta.url);
const DOCS = fileURLToPath(new URL('./src/content/docs/', import.meta.url));
const COMPONENTS = fileURLToPath(new URL('./src/components/', import.meta.url));

/**
 * Where each component a page can use comes from: Starlight, or the site's own components.
 * @type {Record<string, string>}
 */
const IMPORTS = {
	Aside: '@astrojs/starlight/components',
	FileTree: '@astrojs/starlight/components',
	TabItem: '@astrojs/starlight/components',
	Tabs: '@astrojs/starlight/components',
	HomeBody: 'HomeBody.astro',
	LibraryFacts: 'LibraryFacts.astro',
	SeeAlso: 'SeeAlso.astro',
};

/**
 * The import lines for the components a page's blocks use, outside code blocks and inline code.
 * @param {string[]} blocks
 * @param {string} file
 */
function imports(blocks, file) {
	const prose = blocks
		.map((block) => block.replace(/^\s*(```|~~~)[^\n]*\n[\s\S]*?^\s*\1/gm, '').replace(/`[^`\n]*`/g, ''))
		.join('\n');
	const used = [...new Set([...prose.matchAll(/<([A-Z]\w*)/g)].map((match) => match[1]))].sort();
	const unknown = used.filter((name) => !(name in IMPORTS));
	if (unknown.length) throw new Error(`${file}: no import for ${unknown.join(', ')}; add it to IMPORTS in doc-pages.mjs`);
	const starlight = used.filter((name) => '@astrojs/starlight/components' === IMPORTS[name]);
	const lines = used
		.filter((name) => !starlight.includes(name))
		.map((name) => `import ${name} from '${relative(dirname(file), COMPONENTS + IMPORTS[name])}';`);
	if (starlight.length) lines.push(`import { ${starlight.join(', ')} } from '@astrojs/starlight/components';`);
	return lines;
}

/**
 * One page's MDX.
 * @param {Record<string, any>} page
 * @param {string} file
 */
function mdx(page, file) {
	const blocks = page.outline.map((/** @type {string} */ key) => page[key]);
	const frontmatter = [
		'# Written from the bundles in i18n/ by doc-pages.mjs. Edit the bundles, not this file.',
		`title: ${JSON.stringify(page.title)}`,
		...(page.description ? [`description: ${JSON.stringify(page.description)}`] : []),
		...(page.frontmatter ? [page.frontmatter] : []),
	];
	const head = imports(blocks, file);
	return `---\n${frontmatter.join('\n')}\n---\n\n${head.length ? head.join('\n') + '\n\n' : ''}${blocks.join('\n\n')}\n`;
}

/** Replaces src/content/docs/ with the pages written from the site's text. */
export function writeDocPages() {
	const siteText = JSON.parse(readFileSync(SITE_TEXT, 'utf8'));
	rmSync(DOCS, { recursive: true, force: true });
	let count = 0;
	for (const [lang, parts] of Object.entries(siteText)) {
		for (const page of Object.values(parts)) {
			if (!page.outline || ('en' !== lang && !page.translated)) continue;
			const file = `${DOCS}${'en' === lang ? '' : lang + '/'}${page.path}.mdx`;
			mkdirSync(dirname(file), { recursive: true });
			writeFileSync(file, mdx(page, file));
			count++;
		}
	}
	return count;
}

/**
 * An Astro integration that writes the pages before each build, and again in dev when the site's text changes.
 * @returns {import('astro').AstroIntegration}
 */
export function docPages() {
	return {
		name: 'doc-pages',
		hooks: {
			'astro:config:setup': ({ logger }) => {
				logger.info(`Wrote ${writeDocPages()} pages from the bundles`);
			},
			'astro:server:setup': ({ server, logger }) => {
				const json = fileURLToPath(SITE_TEXT);
				server.watcher.add(json);
				server.watcher.on('change', (path) => {
					if (path === json) logger.info(`Wrote ${writeDocPages()} pages from the bundles`);
				});
			},
		},
	};
}
