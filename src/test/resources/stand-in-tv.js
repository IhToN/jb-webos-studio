// A stand-in webOS TV for the tests: an SSH server that answers the luna-send calls @webos-tools/cli makes and
// serves the page list of the Web Inspector on any port the CLI forwards.
// Usage: node stand-in-tv.js <folder of @webos-tools/cli> <port>
const { generateKeyPairSync } = require('crypto');
const { Server } = require(require.resolve('ssh2', { paths: [process.argv[2]] }));

const apps = [
  { id: 'com.domain.app', title: 'First App', version: '1.2.0', visible: true },
  { id: 'com.example.weather', title: 'Weather', version: '0.4.1', visible: true },
  { id: 'com.webos.app.hidden', title: 'Hidden', version: '1.0.0', visible: false },
];
const running = new Set(['com.example.weather']);

function answer(command) {
  const call = command.match(/luna:\/\/(\S+) '(.*)'$/s);
  if (!call) return null;
  const id = JSON.parse(call[2]).id;
  switch (call[1].replace('//', '/')) {
    case 'com.webos.applicationManager/dev/listApps':
      return { returnValue: true, apps };
    case 'com.webos.applicationManager/dev/running':
      return { returnValue: true, running: [...running].map(appId => ({ id: appId })) };
    case 'com.webos.applicationManager/launch':
      if (!apps.some(app => app.id === id)) return { returnValue: false, errorText: 'The app was not found' };
      running.add(id);
      return { returnValue: true };
    case 'com.webos.applicationManager/dev/closeByAppId':
      if (!running.delete(id)) return { returnValue: false, errorText: id + ' is not running' };
      return { returnValue: true };
    case 'com.webos.appInstallService/dev/remove': {
      const index = apps.findIndex(app => app.id === id);
      if (index === -1) return { returnValue: true, details: { state: 'FAILED', reason: 'the app is not installed' } };
      apps.splice(index, 1);
      running.delete(id);
      return { returnValue: true, details: { state: 'removed' } };
    }
    default:
      return { returnValue: false, errorText: 'Unknown method' };
  }
}

/** What the Web Inspector of a TV lists at /json/list: one page for every running app. */
function inspectablePages() {
  return [...running].map(id => ({
    url: `file:///media/developer/apps/usr/palm/applications/${id}/index.html`,
    devtoolsFrontendUrl: `/devtools/inspector.html?ws=localhost/devtools/page/${id}`,
  }));
}

const hostKey = generateKeyPairSync('rsa', {
  modulusLength: 2048,
  publicKeyEncoding: { type: 'pkcs1', format: 'pem' },
  privateKeyEncoding: { type: 'pkcs1', format: 'pem' },
}).privateKey;

new Server({ hostKeys: [hostKey] }, client => {
  client.on('authentication', context => context.accept());
  client.on('error', () => {});
  client.on('tcpip', accept => {
    const stream = accept();
    stream.once('data', request => {
      const found = request.toString().split(' ')[1] === '/json/list';
      const body = found ? JSON.stringify(inspectablePages()) : '';
      stream.end(`HTTP/1.1 ${found ? '200 OK' : '404 Not Found'}\r\nContent-Length: ${Buffer.byteLength(body)}\r\nConnection: close\r\n\r\n${body}`);
    });
  });
  client.on('ready', () => client.on('session', accept => {
    accept().on('exec', (acceptExec, reject, info) => {
      const stream = acceptExec();
      const reply = answer(info.command);
      if (reply) stream.write(JSON.stringify(reply) + '\n');
      stream.exit(reply ? 0 : 127);
      stream.end();
    });
  }));
}).listen(Number(process.argv[3]), '127.0.0.1', () => console.log('ready'));
