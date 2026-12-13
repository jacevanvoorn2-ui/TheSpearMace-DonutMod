// DonutHUD <-> TikTok LIVE bridge
// Usage:  node bridge.mjs <your_tiktok_username> [port]
// Reads the chat of your live stream and sends every comment to the mod on this computer.

import { TikTokLiveConnection, WebcastEvent, ControlEvent } from 'tiktok-live-connector';

const username = (process.argv[2] || '').replace(/^@/, '');
const port = process.argv[3] || '8765';

if (!username) {
	console.error('Usage: node bridge.mjs <tiktok_username> [port]');
	process.exit(1);
}

const url = `http://127.0.0.1:${port}/chat`;

async function send(user, comment) {
	try {
		await fetch(url, {
			method: 'POST',
			// The mod only accepts requests that have this header (browsers cannot fake it).
			headers: { 'Content-Type': 'application/json', 'X-DonutHUD': '1' },
			body: JSON.stringify({ user, comment }),
		});
	} catch (e) {
		console.error(`Cannot reach the mod on ${url}. Is Minecraft running with DonutHUD and the bridge enabled?`);
	}
}

let connection = null;
let retryTimer = null;

function scheduleRetry(seconds, reason) {
	if (retryTimer) return;
	console.log(`${reason} - trying again in ${seconds}s...`);
	retryTimer = setTimeout(() => {
		retryTimer = null;
		connect();
	}, seconds * 1000);
}

async function connect() {
	connection = new TikTokLiveConnection(username);

	connection.on(WebcastEvent.CHAT, (data) => {
		const user = data.user?.uniqueId ?? data.user?.nickname ?? 'unknown';
		console.log(`${user}: ${data.comment}`);
		send(user, data.comment);
	});

	connection.on(ControlEvent.DISCONNECTED, () => scheduleRetry(10, 'Disconnected'));
	connection.on(ControlEvent.ERROR, (err) => console.error('TikTok error:', err?.message ?? err));

	try {
		const state = await connection.connect();
		console.log(`Connected to @${username} (room ${state.roomId}). Chat is now forwarded to DonutHUD.`);
	} catch (err) {
		scheduleRetry(15, `Could not connect (${err?.message ?? err}). Are you live?`);
	}
}

connect();
