// js/dashboard.js
(() => {
  const SHORTEN_ENDPOINT = "/api/shorten";
  const LIST_ENDPOINT   = "/api/urls/all";   // return all URLs
  const token = localStorage.getItem("token") || ""; // JWT if you use one

  document.addEventListener("DOMContentLoaded", () => {
    const shortenForm = document.getElementById("shortenForm");
    const longUrlInput = document.getElementById("longUrl");
    const shortResult = document.getElementById("shortResult");
    const shortUrlLink = document.getElementById("shortUrlLink");
    const copyBtn = document.getElementById("copyBtn");
    const urlListEl = document.getElementById("urlList");
    const template = document.getElementById("urlCardTemplate");
    const logoutBtn = document.getElementById("logoutBtn");

    // Logout
    logoutBtn?.addEventListener("click", () => {
      localStorage.removeItem("token");
      window.location.href = "login.html";
    });

    // Helper for fetch with optional JWT
    async function apiFetch(url, opts = {}) {
      opts.headers = opts.headers || {};
      if (token) opts.headers["Authorization"] = "Bearer " + token;
      if (!opts.headers["Content-Type"] && opts.body) {
        opts.headers["Content-Type"] = "application/json";
      }
      try {
        const res = await fetch(url, opts);
        // return object with status + data/text for better debugging
        if (res.headers.get("content-type")?.includes("application/json")) {
          const data = await res.json();
          return { ok: res.ok, status: res.status, data };
        } else {
          const text = await res.text();
          return { ok: res.ok, status: res.status, data: text };
        }
      } catch (err) {
        console.error("API fetch error", err);
        return { ok: false, status: 0, data: null, error: err };
      }
    }

    // SHORTEN FORM
    shortenForm?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const longUrl = (longUrlInput.value || "").trim();
      if (!longUrl) return alert("Enter a valid URL");

      const payload = { url: longUrl };

      const r = await apiFetch(SHORTEN_ENDPOINT, {
        method: "POST",
        body: JSON.stringify(payload)
      });

      if (!r.ok) {
        const msg = (r.data && typeof r.data === "string") ? r.data : (r.data?.message || `Status ${r.status}`);
        alert("Shorten failed: " + msg);
        return;
      }

      // Backend maybe returns { originalUrl, shortUrl } or { originalUrl, shortUrl: "/api/r/abc" } or the ShortUrl entity
      const body = r.data;
      // try several shapes
      let final;
      if (body.shortUrl) final = body.shortUrl;
      else if (body.short_url) final = body.short_url;
      else if (body.code) final = `${location.origin}/api/r/${body.code}`;
      else if (body.shortCode) final = `${location.origin}/api/r/${body.shortCode}`;
      else if (typeof body === "string") final = body;
      else {
        // maybe backend returned { originalUrl, shortUrl } nested inside
        final = (body.data && (body.data.shortUrl || body.data.shortCode)) ? (body.data.shortUrl || `${location.origin}/api/r/${body.data.shortCode}`) : null;
      }

      if (!final) {
        // if not found, try to build from saved entity fields
        if (body.originalUrl && body.shortCode) final = `${location.origin}/api/r/${body.shortCode}`;
      }

      if (!final) {
        alert("Shortened but can't read response. Check network tab.");
        console.log("Shorten response:", body);
        return;
      }

      shortUrlLink.textContent = final;
      shortUrlLink.href = final;
      shortResult.style.display = "block";
      longUrlInput.value = "";
      await loadList(); // refresh list after shortening
    });

    // copy for short result
    copyBtn?.addEventListener("click", async () => {
      const txt = shortUrlLink.textContent || "";
      if (!txt) return alert("No short URL to copy");
      try { await navigator.clipboard.writeText(txt); alert("Copied"); }
      catch { alert("Copy failed"); }
    });

    // load all urls
    async function loadList() {
      urlListEl.innerHTML = `<p class="muted">Loading...</p>`;
      const r = await apiFetch(LIST_ENDPOINT, { method: "GET" });
      if (!r.ok) {
        // helpful debug info
        let msg = `Unable to load URLs (status ${r.status})`;
        if (r.status === 401) msg = "Unauthorized — token missing/expired. Please login again.";
        urlListEl.innerHTML = `<p class="muted">Error loading URLs. ${msg}</p>`;
        console.warn("Load list failed:", r);
        return;
      }

      const urls = Array.isArray(r.data) ? r.data : (r.data?.urls || r.data?.data || []);
      renderList(urls || []);
    }

    // render urls - expects array of objects with originalUrl, shortUrl/shortCode, visitCount
    function renderList(urls) {
      urlListEl.innerHTML = "";
      if (!urls.length) {
        urlListEl.innerHTML = `<p class="muted">No shortened URLs yet.</p>`;
        return;
      }

      urls.forEach(u => {
        const node = template.content.cloneNode(true);
        node.querySelector(".orig").textContent = u.originalUrl || u.original || u.url || "";
        const shortA = node.querySelector(".short");
        const fullShort = u.shortUrl || (u.shortCode ? `${location.origin}/api/r/${u.shortCode}` : null);
        if (fullShort) {
          shortA.href = fullShort; shortA.textContent = fullShort;
        } else {
          shortA.textContent = u.shortCode || "—";
        }
        node.querySelector(".visits").textContent = (u.visitCount ?? u.visits ?? 0);

        const copyBtn = node.querySelector(".copy");
        const deleteBtn = node.querySelector(".delete");

        copyBtn.addEventListener("click", () => {
          const text = shortA.href || shortA.textContent;
          navigator.clipboard.writeText(text).then(() => alert("Copied!"), () => alert("Copy failed"));
        });

        // Delete handler: call DELETE /api/dashboard/{id} and refresh list
        deleteBtn?.addEventListener("click", async () => {
          const id = u.id || uId || u._id || null;
          if (!id) return alert("Cannot determine URL id to delete");
          if (!confirm("Delete this short URL?")) return;
          const res = await apiFetch(`/api/dashboard/${id}`, { method: "DELETE" });
          if (res.ok) {
            alert("Deleted");
            await loadList();
          } else {
            alert("Delete failed: " + (res.data || `status ${res.status}`));
          }
        });

        urlListEl.appendChild(node);
      });
    }

    // initial
    loadList();
  });
})();
