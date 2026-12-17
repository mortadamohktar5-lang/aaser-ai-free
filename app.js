(() => {
  "use strict";
  const API = "https://api.github.com";
  const API_VERSION = "2022-11-28";
  let token = "";
  let currentUser = null;
  let spaces = [];
  const $ = (id) => document.getElementById(id);
  const els = {
    token: $("token-input"), connect: $("connect-button"), disconnect: $("disconnect-button"),
    authMessage: $("auth-message"), indicator: $("connection-indicator"), user: $("user-label"),
    count: $("spaces-count"), running: $("running-count"), list: $("spaces-list"),
    create: $("create-button"), refresh: $("refresh-button"), repo: $("repo-input"),
    branch: $("branch-input"), createMessage: $("create-message"), toast: $("toast")
  };
  let toastTimer;
  function toast(message) {
    els.toast.textContent = message;
    els.toast.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => els.toast.classList.remove("show"), 3200);
  }
  function setMessage(element, message, type) {
    element.textContent = message || "";
    element.className = element === els.authMessage ? "inline-message" : "notice";
    if (type) element.classList.add(type);
    if (!message && element === els.createMessage) element.classList.add("hidden");
    else element.classList.remove("hidden");
  }
  function setBusy(button, busy, label) {
    if (busy) {
      button.dataset.oldText = button.innerHTML;
      button.disabled = true;
      button.textContent = label || "جارٍ التنفيذ…";
    } else {
      button.disabled = !token;
      if (button.dataset.oldText) button.innerHTML = button.dataset.oldText;
    }
  }
  async function api(path, options = {}) {
    const response = await fetch(API + path, {
      ...options,
      headers: {
        Accept: "application/vnd.github+json",
        Authorization: "Bearer " + token,
        "X-GitHub-Api-Version": API_VERSION,
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...(options.headers || {})
      }
    });
    const raw = await response.text();
    let data = null;
    try { data = raw ? JSON.parse(raw) : null; } catch { data = { message: raw }; }
    if (!response.ok) {
      const detail = data && data.message ? data.message : "GitHub API request failed";
      const error = new Error(detail);
      error.status = response.status;
      error.data = data;
      throw error;
    }
    return data;
  }
  function friendlyError(error) {
    if (error.status === 401) return "الرمز غير صالح أو منتهي الصلاحية. تحقق منه وأنشئ رمزاً جديداً عند الحاجة.";
    if (error.status === 403) return "رفض GitHub الطلب. تحقق من صلاحيات Codespaces وCodespaces lifecycle admin وحدود الاستخدام.";
    if (error.status === 404) return "لم يعثر GitHub على المستودع أو مساحة العمل. تحقق من الاسم وصلاحية الرمز.";
    if (error.status === 422) return "تعذر تنفيذ الطلب. قد يكون الفرع أو إعدادات Codespaces غير صالحة، أو توجد مساحة عمل مماثلة.";
    if (error.status === 402) return "تعذر بدء البيئة بسبب حدود الفوترة أو الحصة المتاحة في حساب GitHub.";
    return error.message || "حدث خطأ غير متوقع.";
  }
  function connected(user) {
    currentUser = user;
    els.indicator.classList.add("connected");
    els.indicator.querySelector("span").textContent = "متصل";
    els.user.textContent = user.login;
    els.connect.classList.add("hidden");
    els.disconnect.classList.remove("hidden");
    els.create.disabled = false;
    els.refresh.disabled = false;
  }
  function disconnected() {
    token = "";
    currentUser = null;
    spaces = [];
    els.token.value = "";
    els.indicator.classList.remove("connected");
    els.indicator.querySelector("span").textContent = "غير متصل";
    els.user.textContent = "لم يتم الربط";
    els.count.textContent = "—";
    els.running.textContent = "—";
    els.connect.classList.remove("hidden");
    els.disconnect.classList.add("hidden");
    els.create.disabled = true;
    els.refresh.disabled = true;
    renderSpaces();
    setMessage(els.authMessage, "تم قطع الاتصال ومسح الرمز من الذاكرة.", "success");
  }
  async function connect() {
    const value = els.token.value.trim();
    if (!value) {
      setMessage(els.authMessage, "أدخل Fine-grained token أولاً.", "error");
      return;
    }
    token = value;
    setBusy(els.connect, true, "جارٍ التحقق…");
    setMessage(els.authMessage, "يتم التحقق من حساب GitHub…");
    try {
      const user = await api("/user");
      connected(user);
      setMessage(els.authMessage, "تم الاتصال بنجاح باسم " + user.login, "success");
      await loadSpaces();
    } catch (error) {
      token = "";
      setMessage(els.authMessage, friendlyError(error), "error");
    } finally {
      els.connect.disabled = false;
      els.connect.innerHTML = "<span>ربط الحساب</span><b>←</b>";
    }
  }
  async function loadSpaces() {
    if (!token) return;
    setBusy(els.refresh, true, "تحديث…");
    try {
      const result = await api("/user/codespaces?per_page=100");
      spaces = Array.isArray(result.codespaces) ? result.codespaces : [];
      renderSpaces();
    } catch (error) {
      toast(friendlyError(error));
    } finally {
      els.refresh.disabled = !token;
      els.refresh.textContent = "↻ تحديث";
    }
  }
  function escapeText(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, (char) => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[char]);
  }
  function renderSpaces() {
    els.count.textContent = token ? String(spaces.length) : "—";
    els.running.textContent = token ? String(spaces.filter((s) => s.state === "Available").length) : "—";
    if (!token) {
      els.list.innerHTML = '<div class="empty-state"><span class="empty-icon">☁</span><strong>لا توجد بيانات بعد</strong><p>اربط حساب GitHub لعرض مساحات العمل.</p></div>';
      return;
    }
    if (!spaces.length) {
      els.list.innerHTML = '<div class="empty-state"><span class="empty-icon">⌁</span><strong>لا توجد Codespaces</strong><p>أنشئ مساحة عمل جديدة من القسم أعلاه.</p></div>';
      return;
    }
    els.list.innerHTML = spaces.map((space, index) => {
      const running = space.state === "Available";
      const repo = space.repository ? space.repository.full_name : "مستودع غير معروف";
      const machine = space.machine ? space.machine.display_name || space.machine.name : "نوع الجهاز الافتراضي";
      const stateLabel = running ? "قيد التشغيل" : (space.state === "Shutdown" ? "متوقفة" : space.state || "غير معروفة");
      const open = space.web_url ? '<button class="open-action" data-action="open" data-index="' + index + '">فتح البيئة ↗</button>' : "";
      const power = running
        ? '<button data-action="stop" data-index="' + index + '">إيقاف</button>'
        : '<button data-action="start" data-index="' + index + '">تشغيل</button>';
      return '<article class="space-card"><div class="space-main"><span class="space-icon">⌘</span><div class="space-info"><strong>' + escapeText(space.display_name || space.name) + '</strong><small>' + escapeText(repo) + ' · ' + escapeText(machine) + '</small><div class="space-meta"><span class="state-pill ' + (running ? "running" : "stopped") + '">' + escapeText(stateLabel) + '</span></div></div></div><div class="space-actions">' + power + open + '</div></article>';
    }).join("");
  }
  async function createSpace() {
    if (!token) return toast("اربط حساب GitHub أولاً.");
    const repo = els.repo.value.trim();
    const branch = els.branch.value.trim() || "main";
    if (!/^[^/\s]+\/[^/\s]+$/.test(repo)) {
      setMessage(els.createMessage, "اكتب المستودع بصيغة owner/repository.", "error");
      return;
    }
    setBusy(els.create, true, "جارٍ إنشاء البيئة…");
    setMessage(els.createMessage, "يتم إرسال طلب الإنشاء إلى GitHub. قد يستغرق تجهيز البيئة عدة دقائق.");
    try {
      const created = await api("/repos/" + repo.split("/").map(encodeURIComponent).join("/") + "/codespaces", {
        method: "POST",
        body: JSON.stringify({
          ref: branch,
          devcontainer_path: ".devcontainer/devcontainer.json",
          idle_timeout_minutes: 30,
          display_name: "AASER AI Studio"
        })
      });
      setMessage(els.createMessage, "استقبل GitHub طلب الإنشاء. الحالة: " + (created.state || "قيد التجهيز") + ". يمكنك فتح البيئة عند ظهور رابطها.", "success");
      toast("تم إرسال طلب إنشاء Codespace.");
      await loadSpaces();
      if (created.web_url) {
        const openNow = window.confirm("تم إنشاء Codespace. هل تريد فتح بيئة العمل الآن؟");
        if (openNow) window.open(created.web_url, "_blank", "noopener,noreferrer");
      }
    } catch (error) {
      setMessage(els.createMessage, friendlyError(error), "error");
    } finally {
      els.create.disabled = !token;
      els.create.innerHTML = "<span>إنشاء Codespace</span><b>＋</b>";
    }
  }
  async function changeState(space, action, button) {
    if (!space || !space.name) return;
    setBusy(button, true, action === "start" ? "جارٍ التشغيل…" : "جارٍ الإيقاف…");
    try {
      await api("/user/codespaces/" + encodeURIComponent(space.name) + "/" + action, { method: "POST" });
      toast(action === "start" ? "أُرسل طلب تشغيل البيئة." : "أُرسل طلب إيقاف البيئة.");
      await loadSpaces();
    } catch (error) {
      toast(friendlyError(error));
      button.disabled = false;
    }
  }
  els.connect.addEventListener("click", connect);
  els.disconnect.addEventListener("click", disconnected);
  els.refresh.addEventListener("click", loadSpaces);
  els.create.addEventListener("click", createSpace);
  $("toggle-token").addEventListener("click", () => {
    const show = els.token.type === "password";
    els.token.type = show ? "text" : "password";
    $("toggle-token").textContent = show ? "إخفاء" : "إظهار";
  });
  $("theme-button").addEventListener("click", () => document.body.classList.toggle("light"));
  els.list.addEventListener("click", (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    const space = spaces[Number(button.dataset.index)];
    if (!space) return;
    if (button.dataset.action === "open") {
      if (space.web_url) window.open(space.web_url, "_blank", "noopener,noreferrer");
      else toast("رابط البيئة غير متاح حتى تكتمل عملية الإنشاء.");
    } else {
      changeState(space, button.dataset.action, button);
    }
  });
  if ("serviceWorker" in navigator && location.protocol === "https:") {
    window.addEventListener("load", () => navigator.serviceWorker.register("./sw.js").catch(() => {}));
  }
})();