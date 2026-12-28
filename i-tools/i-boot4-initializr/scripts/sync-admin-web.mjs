import * as fs from "node:fs";
import * as path from "node:path";
import { fileURLToPath } from "node:url";

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
const cliDir = path.resolve(scriptDir, "..");
const repoRoot = path.resolve(cliDir, "..", "..");
const sourceDir = path.join(repoRoot, "i-ui");
const targetDir = path.join(cliDir, "templates", "admin-web");
const ignoredEntries = new Set(["node_modules", "dist", ".git", ".DS_Store"]);
const ignoredSuffixes = [".timestamp-"];

function copyDirectory(source, target) {
  fs.mkdirSync(target, { recursive: true });
  for (const entry of fs.readdirSync(source, { withFileTypes: true })) {
    if (ignoredEntries.has(entry.name)) continue;
    if (entry.name.startsWith(".env") && entry.name.endsWith(".local")) continue;
    if (ignoredSuffixes.some((suffix) => entry.name.includes(suffix))) continue;
    const sourcePath = path.join(source, entry.name);
    const targetPath = path.join(target, entry.name);
    if (entry.isDirectory()) {
      copyDirectory(sourcePath, targetPath);
    } else if (entry.isFile()) {
      try {
        fs.copyFileSync(sourcePath, targetPath);
      } catch (error) {
        if (error?.code !== "ENOENT") throw error;
      }
    }
  }
}

const sourcePackage = path.join(sourceDir, "package.json");
const targetPackage = path.join(targetDir, "package.json");
if (!fs.existsSync(sourcePackage) && fs.existsSync(targetPackage)) {
  console.log(`[i-boot4] 未找到 i-ui 源目录，复用已同步模板: ${targetDir}`);
  process.exit(0);
}
if (!fs.existsSync(sourcePackage)) {
  throw new Error(`管理端前端源目录不存在: ${sourceDir}，且没有已同步模板`);
}

fs.rmSync(targetDir, { recursive: true, force: true });
copyDirectory(sourceDir, targetDir);
console.log(`[i-boot4] 管理端模板已同步: ${sourceDir} -> ${targetDir}`);

const areas = path.join(repoRoot, 'i-demo/i-demo-admin/src/main/resources/db/migration/init_area.sql')
fs.copyFileSync(areas, path.join(cliDir, 'templates/dev/areas.sql'))
