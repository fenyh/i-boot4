const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const test = require("node:test");

test("CLI 版本与框架 revision 保持一致", () => {
  const cliDir = path.join(__dirname, "..");
  const rootDir = path.resolve(cliDir, "..", "..");
  const cliPackage = JSON.parse(fs.readFileSync(path.join(cliDir, "package.json"), "utf-8"));
  const cliSource = fs.readFileSync(path.join(cliDir, "src", "index.ts"), "utf-8");
  const rootPom = fs.readFileSync(path.join(rootDir, "pom.xml"), "utf-8");

  const revision = rootPom.match(/<revision>([^<]+)<\/revision>/)?.[1];
  assert.ok(revision, "根 pom.xml 应声明 revision");
  assert.equal(cliPackage.version, revision);
  const ui = JSON.parse(fs.readFileSync(path.join(rootDir, "i-ui/package.json"), "utf-8"));
  assert.equal(ui.version, revision);
  assert.match(cliSource, new RegExp(`const I_BOOT4_VERSION = "${revision}";`));
});
