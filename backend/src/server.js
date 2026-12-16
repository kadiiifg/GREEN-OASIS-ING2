import express from "express";
import { fileURLToPath } from "node:url";
import { dirname, join } from "node:path";
import { listSpaces, findSpace, totals } from "./spaces.js";

const app = express();
const port = process.env.PORT || 3000;
const host = process.env.HOST || "0.0.0.0";
const publicDir = join(dirname(fileURLToPath(import.meta.url)), "..", "public");

app.get("/api/health", (_req, res) => {
  res.json({ status: "ok", release: process.env.RELEASE || "dev" });
});

app.get("/api/spaces", (_req, res) => {
  res.json({ totals: totals(), items: listSpaces() });
});

app.get("/api/spaces/:id", (req, res) => {
  const space = findSpace(req.params.id);
  if (!space) return res.status(404).json({ error: "not found" });
  res.json(space);
});

app.use(express.static(publicDir));

app.listen(port, host, () => {
  console.log(`green-oasis backend sur http://${host}:${port}`);
});
