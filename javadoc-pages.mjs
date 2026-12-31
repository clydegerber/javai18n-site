// @ts-check
import { readdir, readFile, writeFile } from 'node:fs/promises';
import { join, relative, sep } from 'node:path';
import { fileURLToPath } from 'node:url';

const SITE = 'https://javai18n.dev';

/** Each library's repository, which its README copy links to for the license. */
const REPOSITORIES = {
	core: 'https://github.com/clydegerber/i18n-core',
	swing: 'https://github.com/clydegerber/i18n-swing',
	fx: 'https://github.com/clydegerber/i18n-fx',
};

/** Every .html file under a folder. */
async function htmlFiles(dir) {
	const entries = await readdir(dir, { withFileTypes: true, recursive: true });
	return entries.filter((e) => e.isFile() && e.name.endsWith('.html')).map((e) => join(e.parentPath, e.name));
}

/** The URL Cloudflare serves a page at: without the .html ending, and a folder for index.html. */
function servedUrl(path) {
	return new URL(path.replace(/(^|\/)index\.html$/, '$1').replace(/\.html$/, ''), SITE).href;
}

/**
 * Fixes the hosted Javadoc for search engines after the build, so that each copy from a library's release build
 * needs no hand edits:
 *
 * - Each page gets a canonical link to the URL it is served at. javadoc writes none, except on each library's
 *   entry page, which redirects to the module summary and names it with a relative .html link, a URL that itself
 *   redirects. That link becomes the module summary's served URL.
 * - The README copy's relative link to LICENSE, a file that isn't hosted, goes to the repository's license.
 * - Each library's search page is marked noindex, with no canonical link. It is a search tool that shows nothing
 *   until a query runs, and its script shows a URL template, search?q=%s, for adding the search to a browser.
 *   Search engines followed that template and reported the empty page as a soft 404.
 */
export function javadocPages() {
	return {
		name: 'javadoc-pages',
		hooks: {
			'astro:build:done': async ({ dir, logger }) => {
				const root = fileURLToPath(dir);
				const files = await htmlFiles(join(root, 'docs'));
				let noindexed = 0;
				for (const file of files) {
					const path = '/' + relative(root, file).split(sep).join('/');
					let html = await readFile(file, 'utf8');
					const canonical = /<link rel="canonical" href="([^"]*)">/;
					const match = html.match(canonical);
					if (/^\/docs\/[^/]+\/search\.html$/.test(path)) {
						html = html.replace(canonical, '').replace('</head>', '<meta name="robots" content="noindex">\n</head>');
						noindexed++;
					} else if (null !== match) {
						html = html.replace(canonical, `<link rel="canonical" href="${servedUrl(new URL(match[1], SITE + path).pathname)}">`);
					} else if (html.includes('</head>')) {
						html = html.replace('</head>', `<link rel="canonical" href="${servedUrl(path)}">\n</head>`);
					} else {
						// The README copy is a fragment with no head. A link before any content is
						// parsed into the head.
						html = `<link rel="canonical" href="${servedUrl(path)}">\n` + html;
					}
					const lib = path.match(/^\/docs\/([^/]+)\/README\.html$/)?.[1];
					if (undefined !== lib && lib in REPOSITORIES) {
						html = html.replaceAll('href="LICENSE"', `href="${REPOSITORIES[lib]}/blob/main/LICENSE"`);
					}
					await writeFile(file, html);
				}
				logger.info(`Added canonical links to ${files.length - noindexed} Javadoc pages and noindex to ${noindexed}.`);
			},
		},
	};
}
