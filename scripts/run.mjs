import { spawn } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const rootDir = path.resolve(__dirname, '..');
const isWin = process.platform === 'win32';
const mvnw = path.join(rootDir, isWin ? 'mvnw.cmd' : 'mvnw');
const jarPath = path.join(rootDir, 'target-cli', 'javalin-template.jar');
const CLI_BUILD_PROP = '-Doutput.build.dir=target-cli';

function getJavaMajorVersion(javaHome) {
  if (!javaHome) return 0;
  const releaseFile = path.join(javaHome, 'release');
  if (fs.existsSync(releaseFile)) {
    const content = fs.readFileSync(releaseFile, 'utf8');
    const match = content.match(/JAVA_VERSION="(\d+)(?:\.(\d+))?/);
    if (match) {
      const major = parseInt(match[1], 10);
      return major === 1 && match[2] ? parseInt(match[2], 10) : major;
    }
  }
  return 0;
}

function findJdk21() {
  if (getJavaMajorVersion(process.env.JAVA_HOME) >= 21) {
    return process.env.JAVA_HOME;
  }

  const home = os.homedir();
  const searchRoots = isWin
    ? [
        path.join(home, '.jdks'),
        'C:\\Program Files\\Java',
        'C:\\Program Files\\Eclipse Adoptium',
        'C:\\Program Files\\Microsoft',
        'C:\\Program Files\\Zulu',
      ]
    : [
        path.join(home, '.jdks'),
        '/usr/lib/jvm',
        '/Library/Java/JavaVirtualMachines',
      ];

  for (const root of searchRoots) {
    if (!fs.existsSync(root)) continue;
    let entries;
    try {
      entries = fs.readdirSync(root, { withFileTypes: true });
    } catch {
      continue;
    }
    for (const entry of entries) {
      if (!entry.isDirectory()) continue;
      let candidate = path.join(root, entry.name);
      if (process.platform === 'darwin' && fs.existsSync(path.join(candidate, 'Contents', 'Home'))) {
        candidate = path.join(candidate, 'Contents', 'Home');
      }
      if (getJavaMajorVersion(candidate) >= 21) {
        return candidate;
      }
    }
  }
  return null;
}

function buildEnv() {
  const env = { ...process.env };
  const jdk21 = findJdk21();
  if (jdk21) {
    env.JAVA_HOME = jdk21;
    env.PATH = `${path.join(jdk21, 'bin')}${path.delimiter}${env.PATH || ''}`;
  }
  return env;
}

function runCommand(command, args) {
  const env = buildEnv();
  const useCmd = isWin && command.endsWith('.cmd');
  const spawnBin = useCmd ? process.env.ComSpec || 'cmd.exe' : command;
  const spawnArgs = useCmd ? ['/d', '/s', '/c', command, ...args] : args;

  const child = spawn(spawnBin, spawnArgs, {
    cwd: rootDir,
    env,
    stdio: 'inherit',
    shell: false,
  });

  const forwardSignal = (signal) => {
    if (!child.killed) {
      child.kill(signal);
    }
  };

  process.on('SIGINT', () => forwardSignal('SIGINT'));
  process.on('SIGTERM', () => forwardSignal('SIGTERM'));

  child.on('exit', (code, signal) => {
    if (signal) {
      process.kill(process.pid, signal);
    }
    process.exit(code ?? 1);
  });
}

const task = process.argv[2];

switch (task) {
  case 'dev':
    runCommand(mvnw, [CLI_BUILD_PROP, 'compile', 'exec:java', '-q']);
    break;
  case 'build':
    runCommand(mvnw, [CLI_BUILD_PROP, 'package']);
    break;
  case 'start': {
    if (!fs.existsSync(jarPath)) {
      console.error('Artifact target-cli/javalin-template.jar not found. Run "npm run build" first.');
      process.exit(1);
    }
    const env = buildEnv();
    const javaBin = env.JAVA_HOME ? path.join(env.JAVA_HOME, 'bin', isWin ? 'java.exe' : 'java') : 'java';
    runCommand(javaBin, ['-jar', jarPath]);
    break;
  }
  case 'test':
    runCommand(mvnw, [CLI_BUILD_PROP, 'test']);
    break;
  case 'type-check':
    runCommand(mvnw, [CLI_BUILD_PROP, 'test-compile']);
    break;
  case 'lint':
    runCommand(mvnw, [CLI_BUILD_PROP, 'spotless:check', 'checkstyle:check']);
    break;
  case 'format':
    runCommand(mvnw, [CLI_BUILD_PROP, 'spotless:apply']);
    break;
  case 'format-check':
    runCommand(mvnw, [CLI_BUILD_PROP, 'spotless:check']);
    break;
  case 'checkstyle':
    runCommand(mvnw, [CLI_BUILD_PROP, 'checkstyle:check']);
    break;
  default:
    console.error(`Unknown task: ${task}`);
    process.exit(1);
}
