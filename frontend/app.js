// ===== Talking to the Java backend =====
// GET when no body is given, POST form data when one is
const api = (url, body) =>
  fetch(url, body ? { method: "POST", body: new URLSearchParams(body) } : undefined)
    .then(async r => { const d = await r.json(); if (!r.ok) throw new Error(d.error); return d; });

function esc(s) { const d = document.createElement("div"); d.textContent = s; return d.innerHTML; }
const $ = id => document.getElementById(id);

// ===== State =====
let workouts = [];     // from GET /api/workouts
let profile = null;    // the active profile, from GET /api/profile
let profiles = [];     // every profile on this browser, from GET /api/profiles
let profileMode = "edit"; // the profile form either edits the active profile or creates a "new" one
let selectedId = null; // workout shown in the middle panel
let editing = null;    // { workoutId, exerciseId } while editing an exercise

const TYPES = ["Cardio", "HIIT", "Strength", "Yoga"];
const TINT = { Cardio: "#1f6f66", HIIT: "#8f2a3a", Strength: "#2b4f96", Yoga: "#6a3f9e" };
const ICON = {
  plus: '<svg viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>',
  edit: '<svg viewBox="0 0 24 24"><path d="M4 20h4L19 9l-4-4L4 16v4z"/><path d="M13.5 6.5l4 4"/></svg>',
  remove: '<svg viewBox="0 0 24 24"><path d="M6 6l12 12M18 6L6 18"/></svg>',
  trash: '<svg viewBox="0 0 24 24"><path d="M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3"/></svg>',
  clock: '<svg viewBox="0 0 24 24" style="width:15px;height:15px"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>',
};

// ===== Toast message at the bottom =====
let toastTimer;
function toast(text, ok = true) {
  const t = $("toast");
  t.textContent = text;
  t.classList.toggle("error", !ok);
  t.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove("show"), ok ? 2600 : 4500);
}

// ===== Helpers for drawing =====
const selected = () => workouts.find(w => w.id === selectedId);

/** Calories per exercise type, biggest first. */
function split(w) {
  return TYPES.map(t => ({ t, kcal: w.exercises.filter(e => e.type === t).reduce((s, e) => s + e.calories, 0) }))
    .filter(p => p.kcal > 0).sort((a, b) => b.kcal - a.kcal);
}

/** Cover art: one band per exercise type, its height set by that type's share of the calories. */
function cover(w, big) {
  const parts = split(w);
  if (!parts.length) return `<div class="cover${big ? " big" : ""}">${ICON.plus.replace("<svg", '<svg class="empty-plus"')}</div>`;
  const bands = parts.map(p => `<i class="${p.t}" style="flex:${p.kcal}"></i>`).join("");
  const label = big ? `<span class="num">${w.totalCalories}<small>kcal</small></span>` : "";
  return `<div class="cover${big ? " big" : ""}">${bands}${label}</div>`;
}

function profileLine(p) {
  const bits = [`${p.weight} kg`];
  if (p.height) bits.push(`${p.height} cm`);
  if (p.age) bits.push(`${p.age} y`);
  return bits.join(" · ");
}

// Each profile gets its own avatar colour, so they are easy to tell apart
const AVATAR = ["#ff6b35", "#3fb6a8", "#5b8def", "#c38bff", "#ff5d73", "#e8b04a"];
const avatarColor = id => AVATAR[(id - 1) % AVATAR.length];
const initialOf = name => (name && name.trim() ? name.trim()[0].toUpperCase() : "?");
const activeProfile = () => profiles.find(x => x.active) || { id: 1 };

// ===== Left: profile chip, profile switcher and the workout library =====
function drawSidebar() {
  const p = profile;
  const initial = initialOf(p.name);
  $("profile-open").innerHTML = `
    <span class="avatar" style="background:${avatarColor(activeProfile().id)}">${esc(initial)}</span>
    <span>
      <b>${p.name ? esc(p.name) : "Set up your profile"}</b>
      <span class="sub">${profileLine(p)}</span><br>
      <span class="goal-tag">${esc(p.goalLabel)}</span>
    </span>`;

  // Row of every profile on this browser: click one to switch, + to add one
  $("switcher").innerHTML = profiles.map(x => `
    <button type="button" class="switch${x.active ? " active" : ""}" data-switch="${x.id}"
            title="${esc(x.name || "Unnamed")} · ${x.workouts} workout${x.workouts === 1 ? "" : "s"}">
      <span class="avatar" style="background:${avatarColor(x.id)}">${esc(initialOf(x.name))}</span>
      <span class="switch-name">${esc(x.name || "Unnamed")}</span>
    </button>`).join("") + (profiles.length < 10 ? `
    <button type="button" class="switch add" id="profile-add" title="Add a profile">
      <span class="avatar">${ICON.plus}</span>
      <span class="switch-name">Add</span>
    </button>` : "");

  $("library").innerHTML = workouts.map(w => `
    <li data-select="${w.id}" class="${w.id === selectedId ? "active" : ""}">
      ${cover(w, false)}
      <div>
        <div class="lib-name">${esc(w.name)}</div>
        <div class="lib-sub">Workout · ${w.exercises.length} exercise${w.exercises.length === 1 ? "" : "s"}</div>
      </div>
    </li>`).join("") || `<li class="lib-sub" style="cursor:default">No workouts yet. Press + to make one.</li>`;
}

// ===== Middle: the selected workout =====
function drawMain() {
  const main = $("main");
  const w = selected();
  if (!w) {
    main.style.removeProperty("--tint");
    main.innerHTML = `
      <div class="empty">
        <h2>Make your first workout</h2>
        <p>Give it a name, then add exercises to see calories and time add up.</p>
        <button class="pill" data-new-workout>Create workout</button>
      </div>`;
    return;
  }
  const parts = split(w);
  main.style.setProperty("--tint", parts.length ? TINT[parts[0].t] : "#4a3f36"); // colour of the biggest type
  const who = profile.name ? `<b>${esc(profile.name)}</b><span class="dot">•</span>` : "";

  main.innerHTML = `
    <header class="hero">
      ${cover(w, true)}
      <div class="hero-text">
        <div class="kicker">Workout</div>
        <h1>${esc(w.name)}</h1>
        <div class="meta">${who}${w.exercises.length} exercises, ${w.totalMinutes} min<span class="dot">•</span>${w.totalCalories} kcal at ${w.weight} kg</div>
      </div>
    </header>
    <div class="body">
      <div class="actions">
        <button class="fab" data-focus-add title="Add exercise" aria-label="Add exercise">${ICON.plus}</button>
        <div class="breakdown">${parts.length ? `
          <div class="bar">${parts.map(p => `<span class="${p.t}" style="flex:${p.kcal}" title="${p.t}: ${p.kcal} kcal"></span>`).join("")}</div>
          <div class="legend">${parts.map(p =>
            `<span><i class="${p.t}"></i>${p.t} <b>${p.kcal}</b> kcal · ${Math.round(p.kcal * 100 / w.totalCalories)}%</span>`).join("")}</div>` : ""}
        </div>
        <button class="icon-btn" data-del-workout="${w.id}" title="Delete workout" aria-label="Delete workout">${ICON.trash}</button>
      </div>
      ${w.exercises.length ? `
      <div class="tracks">
        <div class="track head">
          <span class="n h-n">#</span><span>Exercise</span><span class="h-type">Type</span>
          <span class="num h-min" title="Minutes">${ICON.clock}</span><span class="num">kcal</span><span class="h-act"></span>
        </div>
        ${w.exercises.map((e, i) => `
        <div class="track" data-row="${w.id}-${e.id}">
          <span class="n">${i + 1}</span>
          <div style="min-width:0">
            <div class="t-name">${esc(e.name)}</div>
            <div class="t-sub">${esc(e.details)}</div>
          </div>
          <span class="type"><i class="${e.type}"></i>${e.type}</span>
          <span class="num mins">${e.minutes} min</span>
          <span class="num kcal">${e.calories}</span>
          <span class="row-actions">
            <button class="icon-btn" data-edit-ex="${e.id}" data-workout="${w.id}" title="Edit" aria-label="Edit ${esc(e.name)}">${ICON.edit}</button>
            <button class="icon-btn" data-del-ex="${e.id}" data-workout="${w.id}" title="Remove" aria-label="Remove ${esc(e.name)}">${ICON.remove}</button>
          </span>
        </div>`).join("")}
      </div>` : `<p class="empty" style="padding:30px 0">Nothing here yet. Add your first exercise on the right.</p>`}
    </div>`;
  markEditingRow();
}

// ===== Right: exercise form (add / edit) and profile form =====
const exForm = $("exercise-form");
const profileForm = $("profile-form");
const typeValue = () => exForm.querySelector("[name=type]:checked").value;

// Show only the fields that belong to the chosen exercise type
function updateFields() {
  exForm.querySelectorAll("[data-for]").forEach(el => {
    const hide = !el.dataset.for.split(" ").includes(typeValue());
    el.classList.toggle("hidden", hide);
    // disabled fields are not validated or sent, so hidden fields can't block the form
    el.querySelectorAll("input, select").forEach(i => i.disabled = hide);
  });
}
exForm.querySelectorAll("[name=type]").forEach(r => r.addEventListener("change", updateFields));

function drawExerciseHead() {
  const w = editing ? workouts.find(w => w.id === editing.workoutId) : selected();
  $("exercise-kicker").textContent = editing ? "Editing exercise in" : "Add to";
  $("exercise-title").textContent = w ? w.name : "No workout yet";
  exForm.elements.workoutId.value = w ? w.id : "";
  $("exercise-submit").disabled = !w;
}

function showPanel(which) {          // "exercise" or "profile"
  exForm.classList.toggle("hidden", which !== "exercise");
  profileForm.classList.toggle("hidden", which !== "profile");
}

function startEdit(workoutId, exerciseId) {
  const w = workouts.find(w => w.id === workoutId);
  const e = w && w.exercises.find(e => e.id === exerciseId);
  if (!e) return;
  editing = { workoutId, exerciseId };
  const f = exForm.elements;
  exForm.querySelector(`[name=type][value=${e.type.toLowerCase()}]`).checked = true;
  updateFields();
  f.name.value = e.name;
  f.intensity.value = e.intensity;
  if (e.timed) f.minutes.value = e.minutes;
  if (e.rounds != null) f.rounds.value = e.rounds;
  if (e.sets != null) { f.sets.value = e.sets; f.reps.value = e.reps; f.weightLifted.value = e.weightLifted; }
  if (e.style != null) f.style.value = e.style;
  f.exerciseId.value = exerciseId;
  f.exerciseId.disabled = false;
  $("exercise-submit").textContent = "Save changes";
  $("edit-cancel").classList.remove("hidden");
  exForm.classList.add("editing");
  showPanel("exercise");
  drawExerciseHead();
  f.name.focus();
  markEditingRow();
}

function stopEdit() {
  editing = null;
  exForm.elements.exerciseId.disabled = true;
  exForm.elements.name.value = "";
  $("exercise-submit").textContent = "Add exercise";
  $("edit-cancel").classList.add("hidden");
  exForm.classList.remove("editing");
  drawExerciseHead();
  markEditingRow();
}

function markEditingRow() {
  document.querySelectorAll(".track[data-row]").forEach(tr =>
    tr.classList.toggle("is-editing", !!editing && tr.dataset.row === `${editing.workoutId}-${editing.exerciseId}`));
}

// Profile form, mode "edit": change the active profile
function openProfile() {
  if (editing) stopEdit();
  profileMode = "edit";
  const f = profileForm.elements, p = profile;
  f.name.value = p.name;
  f.age.value = p.age || "";
  f.gender.value = p.gender;
  f.height.value = p.height || "";
  f.weight.value = p.weight;
  profileForm.querySelector(`[name=goal][value=${p.goal}]`).checked = true;
  $("profile-kicker").textContent = "Profile";
  $("profile-title").textContent = "About you";
  $("profile-submit").textContent = "Save profile";
  $("profile-delete").classList.toggle("hidden", profiles.length < 2);
  drawTip();
  showPanel("profile");
  f.name.focus();
}

// Profile form, mode "new": an empty form that creates another profile
function openNewProfile() {
  if (editing) stopEdit();
  profileMode = "new";
  profileForm.reset();
  profileForm.elements.weight.value = 70;
  profileForm.querySelector("[name=goal][value=GENERAL_FITNESS]").checked = true;
  $("profile-kicker").textContent = "New profile";
  $("profile-title").textContent = "Who's training?";
  $("profile-submit").textContent = "Create profile";
  $("profile-delete").classList.add("hidden");
  const tip = profileForm.querySelector(".tip");
  if (tip) tip.remove();
  showPanel("profile");
  profileForm.elements.name.focus();
}

async function switchProfile(id) {
  if (editing) stopEdit();
  const list = await api("/api/profiles/switch", { id });
  selectedId = null;            // show the new profile's first workout
  closeProfile();
  await refresh();
  const now = list.find(x => x.active);
  toast(`Switched to ${now && now.name ? now.name : "profile"}`);
}

function closeProfile() { showPanel("exercise"); }

// BMI and the training tip for the chosen goal, under the profile form
function drawTip() {
  let tip = profileForm.querySelector(".tip");
  if (!tip) { tip = document.createElement("div"); tip.className = "tip"; profileForm.appendChild(tip); }
  const p = profile;
  tip.innerHTML = `
    ${p.bmi != null ? `<div class="bmi"><strong>${p.bmi}</strong> BMI · ${esc(p.bmiCategory)}</div>` : ""}
    <b>${esc(p.goalLabel)}</b>${esc(p.goalTip)}`;
}

// ===== Load everything and draw =====
async function refresh() {
  // One after the other, not in parallel: on a first visit the first request creates
  // this browser's user and its cookie, and the second one must already send that cookie.
  profile = await api("/api/profile");
  profiles = await api("/api/profiles");
  workouts = await api("/api/workouts");
  if (!workouts.some(w => w.id === selectedId)) selectedId = workouts.length ? workouts[0].id : null;
  // the exercise being edited was deleted -> leave edit mode
  if (editing && !workouts.some(w => w.id === editing.workoutId && w.exercises.some(e => e.id === editing.exerciseId))) stopEdit();
  drawSidebar();
  drawMain();
  drawExerciseHead();
}

// ===== Events =====
$("new-workout-toggle").addEventListener("click", () => {
  const f = $("workout-form");
  f.classList.toggle("hidden");
  if (!f.classList.contains("hidden")) f.elements.name.focus();
});

$("workout-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    const w = await api("/api/workouts", new FormData(e.target));
    e.target.reset();
    e.target.classList.add("hidden");
    selectedId = w.id;
    if (editing) stopEdit();
    await refresh();
    toast(`Created "${w.name}"`);
  } catch (err) { toast(err.message, false); }
});

$("library").addEventListener("click", e => {
  const li = e.target.closest("[data-select]");
  if (!li) return;
  selectedId = Number(li.dataset.select);
  if (editing && editing.workoutId !== selectedId) stopEdit();
  drawSidebar(); drawMain(); drawExerciseHead();
});

exForm.addEventListener("submit", async e => {
  e.preventDefault();
  try {
    if (editing) {
      await api("/api/exercises/update", new FormData(exForm));
      stopEdit();
      toast("Exercise updated");
    } else {
      await api("/api/exercises", new FormData(exForm));
      exForm.elements.name.value = "";
      toast("Exercise added");
    }
    refresh();
  } catch (err) { toast(err.message, false); }
});

$("edit-cancel").addEventListener("click", stopEdit);
$("profile-open").addEventListener("click", openProfile);
$("profile-close").addEventListener("click", closeProfile);

profileForm.addEventListener("submit", async e => {
  e.preventDefault();
  try {
    if (profileMode === "new") {
      await api("/api/profiles", new FormData(profileForm));   // creates it and switches to it
      selectedId = null;
      closeProfile();
      await refresh();
      toast(`Created ${profile.name}'s profile`);
    } else {
      profile = await api("/api/profile", new FormData(profileForm));
      drawTip();
      await refresh();
      toast("Profile saved");
    }
  } catch (err) { toast(err.message, false); }
});

$("profile-delete").addEventListener("click", async () => {
  const me = activeProfile();
  if (!confirm(`Delete ${me.name || "this profile"} and all of its workouts?`)) return;
  try {
    await api("/api/profiles/delete", { id: me.id });
    selectedId = null;
    closeProfile();
    await refresh();
    toast("Profile deleted");
  } catch (err) { toast(err.message, false); }
});

$("switcher").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  if (b.id === "profile-add") return openNewProfile();
  if (b.classList.contains("active")) return openProfile();
  switchProfile(Number(b.dataset.switch)).catch(err => toast(err.message, false));
});

// Buttons inside the workout page
$("main").addEventListener("click", async e => {
  const b = e.target.closest("button");
  if (!b) return;
  const d = b.dataset;
  try {
    if ("newWorkout" in d) return $("new-workout-toggle").click();
    if ("focusAdd" in d) { if (editing) stopEdit(); showPanel("exercise"); return exForm.elements.name.focus(); }
    if (d.editEx) return startEdit(Number(d.workout), Number(d.editEx));
    if (d.delWorkout && confirm("Delete this workout?")) await api("/api/workouts/delete", { id: d.delWorkout });
    if (d.delEx) await api("/api/exercises/delete", { workoutId: d.workout, exerciseId: d.delEx });
    refresh();
  } catch (err) { toast(err.message, false); }
});

document.addEventListener("keydown", e => {
  if (e.key !== "Escape") return;
  if (editing) stopEdit();
  else if (!profileForm.classList.contains("hidden")) closeProfile();
});

updateFields();
refresh().then(() => { if (!profile.name) openProfile(); });  // first visit: ask who you are
