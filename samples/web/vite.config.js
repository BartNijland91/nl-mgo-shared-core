import { execSync } from "node:child_process";
import { resolve } from "node:path";
import { defineConfig } from "vite";

const packageDir = resolve(import.meta.dirname, "../../dist/web");

/** Installs a rebuilt shared-core package while the dev server runs, and reloads the page. */
function reinstallSharedCore() {
  return {
    name: "reinstall-shared-core",
    apply: "serve",
    configureServer(server) {
      let timer;
      const onChange = (file) => {
        if (!file.startsWith(packageDir) || !file.endsWith(".tgz")) return;
        clearTimeout(timer);
        // Wait until the package is completely written.
        timer = setTimeout(async () => {
          try {
            server.config.logger.info("Installing the new shared-core package", { timestamp: true });
            execSync("npm run install-package", { cwd: import.meta.dirname, stdio: "pipe" });
            await server.restart(true);
          } catch (error) {
            server.config.logger.error(`Installing the package failed: ${error.stderr ?? error}`);
          }
        }, 500);
      };
      server.watcher.add(packageDir);
      server.watcher.on("add", onChange).on("change", onChange);
      server.httpServer?.once("close", () => clearTimeout(timer));
    },
  };
}

export default defineConfig({ plugins: [reinstallSharedCore()] });
