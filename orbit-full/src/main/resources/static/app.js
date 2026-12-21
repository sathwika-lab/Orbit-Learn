// Shared code for every page: login guard, API helper, navbar, theme, starfield.
const PAGES = [["index.html","Home"],["missions.html","Missions"],["dsa.html","DSA Lab"],["ai.html","AI Mentor"],["mic.html","English Lab"]];
const here = location.pathname.split("/").pop() || "index.html";
const $ = id => document.getElementById(id);
const get = k => { try { return localStorage.getItem(k); } catch { return null; } };
const set = (k, v) => { try { localStorage.setItem(k, v); } catch {} };
const del = k => { try { localStorage.removeItem(k); } catch {} };
const TOKEN = get("ol-token");
document.body.dataset.page = here.replace(".html", "");

// Not logged in? Go to the login page first.
if (!TOKEN && here !== "login.html") location.replace("login.html");

// Talk to the backend. Returns {ok, status, data}.
async function api(path, opts = {}) {
  const headers = { "Content-Type": "application/json" };
  if (TOKEN) headers.Authorization = "Bearer " + TOKEN;
  const r = await fetch("/api" + path, { method: opts.method || "GET", headers, body: opts.body ? JSON.stringify(opts.body) : undefined });
  if (r.status === 401 && here !== "login.html") { del("ol-token"); location.replace("login.html"); }
  const data = await r.json().catch(() => ({}));
  return { ok: r.ok, status: r.status, data };
}

document.documentElement.setAttribute("data-theme", get("ol-theme") || "dark");
const on = !!TOKEN;
document.body.insertAdjacentHTML("afterbegin",
  `<canvas id="stars"></canvas><div class="neb"></div>
   <header class="wrap"><nav><a class="logo" href="${on ? "index.html" : "login.html"}">ORBIT<span>LEARN</span></a>
   <div class="links">${on ? PAGES.map(([h,n]) => `<a href="${h}" class="${h===here?"on":""}">${n}</a>`).join("") : ""}
   <button class="t" id="theme">◐</button>${on ? `<button class="btn" id="logout" style="padding:8px 16px"></button>` : ""}</div></nav></header>`);
document.body.insertAdjacentHTML("beforeend", `<footer>Orbit Learn · Built for students</footer>`);

$("theme").onclick = () => {
  const n = document.documentElement.getAttribute("data-theme") === "light" ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", n); set("ol-theme", n);
};
if (on) {
  $("logout").textContent = (get("ol-name") || "Account") + " · Logout";
  $("logout").onclick = async () => { await api("/auth/logout", { method: "POST" }); del("ol-token"); del("ol-name"); location.href = "login.html"; };
}

// Starfield
const cv = $("stars"), cx = cv.getContext("2d"); let S = [];
function resize() {
  cv.width = innerWidth; cv.height = innerHeight;
  S = Array.from({length: Math.min(220, innerWidth / 5)}, () => ({x: Math.random()*cv.width, y: Math.random()*cv.height, r: Math.random()*1.4+.2, s: Math.random()*.3+.05, t: Math.random()*6}));
}
function draw() {
  cx.clearRect(0, 0, cv.width, cv.height);
  for (const p of S) {
    p.t += .02; p.y += p.s; if (p.y > cv.height) { p.y = 0; p.x = Math.random()*cv.width; }
    cx.globalAlpha = .4 + .6*Math.abs(Math.sin(p.t)); cx.fillStyle = "#cfd8ff";
    cx.beginPath(); cx.arc(p.x, p.y, p.r, 0, 6.3); cx.fill();
  }
  requestAnimationFrame(draw);
}
resize(); addEventListener("resize", resize); draw();
