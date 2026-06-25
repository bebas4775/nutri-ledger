const http = require("http");
const fs = require("fs");
const path = require("path");

const port = process.env.PORT || 3000;
const publicDir = path.join(__dirname, "public");

let latestScan = null;
let patients = [
  { patient: "Siti A.", gestationalAge: "24 minggu", status: "Belum Terverifikasi", lastScan: "Belum ada" },
  { patient: "Dewi R.", gestationalAge: "28 minggu", status: "Terverifikasi", lastScan: "26 Juni 2026 08:10" },
  { patient: "Maya K.", gestationalAge: "20 minggu", status: "Belum Terverifikasi", lastScan: "25 Juni 2026 18:40" },
  { patient: "Rina L.", gestationalAge: "32 minggu", status: "Peringatan 3 hari", lastScan: "23 Juni 2026 12:11" }
];

function sendJson(res, statusCode, data) {
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET,POST,OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type"
  });
  res.end(JSON.stringify(data));
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    let body = "";
    req.on("data", chunk => {
      body += chunk;
      if (body.length > 1_000_000) req.destroy();
    });
    req.on("end", () => resolve(body));
    req.on("error", reject);
  });
}

function serveStatic(req, res) {
  const cleanUrl = req.url === "/" ? "/index.html" : req.url.split("?")[0];
  const filePath = path.normalize(path.join(publicDir, cleanUrl));
  if (!filePath.startsWith(publicDir)) {
    res.writeHead(403);
    res.end("Forbidden");
    return;
  }

  fs.readFile(filePath, (error, content) => {
    if (error) {
      res.writeHead(404);
      res.end("Not found");
      return;
    }
    const ext = path.extname(filePath).toLowerCase();
    const type = ext === ".css" ? "text/css" : ext === ".js" ? "text/javascript" : "text/html";
    res.writeHead(200, { "Content-Type": `${type}; charset=utf-8` });
    res.end(content);
  });
}

const server = http.createServer(async (req, res) => {
  if (req.method === "OPTIONS") {
    sendJson(res, 200, { ok: true });
    return;
  }

  if (req.url === "/api/health") {
    sendJson(res, 200, { ok: true });
    return;
  }

  if (req.url === "/api/patients" && req.method === "GET") {
    sendJson(res, 200, { patients, latestScan });
    return;
  }

  if (req.url === "/api/scan" && req.method === "POST") {
    try {
      const input = JSON.parse(await readBody(req));
      const now = new Date();
      const scan = {
        patient: input.patient || "Siti A.",
        gestationalAge: input.gestationalAge || "24 minggu",
        tokenId: input.tokenId || `NL-${Date.now()}`,
        patchId: input.patchId || "PCH-7F3A11",
        nutrients: Array.isArray(input.nutrients) ? input.nutrients : ["Zat Besi", "Zinc", "Asam Folat"],
        verifiedAt: now.toLocaleString("id-ID", {
          dateStyle: "long",
          timeStyle: "short",
          timeZone: "Asia/Jakarta"
        }),
        status: "Terverifikasi"
      };

      latestScan = scan;
      patients = patients.map(patient => patient.patient === scan.patient
        ? { ...patient, status: "Terverifikasi", lastScan: scan.verifiedAt }
        : patient);
      sendJson(res, 201, { ok: true, scan });
    } catch (error) {
      sendJson(res, 400, { ok: false, message: "Payload scan tidak valid" });
    }
    return;
  }

  serveStatic(req, res);
});

server.listen(port, () => {
  console.log(`Nutri Ledger dashboard running on port ${port}`);
});
