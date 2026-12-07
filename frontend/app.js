// Small helper: GET when no body, POST form data when a body is given
const api = (url, body) =>
  fetch(url, body ? { method: "POST", body: new URLSearchParams(body) } : undefined)
    .then(async r => { const d = await r.json(); if (!r.ok) throw new Error(d.error); return d; });

const msg = document.getElementById("msg");
let msgTimer;
function show(text, ok) {
  msg.textContent = text;
  msg.style.color = ok ? "#2b8a3e" : "#d33";
  clearTimeout(msgTimer);
  if (ok) msgTimer = setTimeout(() => (msg.textContent = ""), 4000); // errors stay until the next action
}
function esc(s) { const d = document.createElement("div"); d.textContent = s; return d.innerHTML; }

const exForm = document.getElementById("exercise-form");
const workoutSelect = document.getElementById("workout-select");
const typeSelect = document.getElementById("type");
let workouts = [];   // last list received from the backend
let editing = null;  // { workoutId, exerciseId } while an exercise is being edited

// Show only the form fields that match the chosen exercise type
function updateFields() {
  document.querySelectorAll("[data-for]").forEach(el => {
    const hide = !el.dataset.for.split(" ").includes(typeSelect.value);
    el.classList.toggle("hidden", hide);
    // disabled fields are not validated or sent, so hidden fields can't block the form
    el.querySelectorAll("input, select").forEach(i => i.disabled = hide);
  });
}
typeSelect.addEventListener("change", updateFields);

// ---------- Edit mode: the "Add an exercise" form is reused to edit one ----------
function startEdit(workoutId, exerciseId) {
  const w = workouts.find(w => w.id === workoutId);
  const e = w && w.exercises.find(e => e.id === exerciseId);
  if (!e) return;
  editing = { workoutId, exerciseId };
  const f = exForm.elements;
  workoutSelect.value = workoutId;
  workoutSelect.disabled = true;           // an exercise stays in its own workout
  typeSelect.value = e.type.toLowerCase();
  updateFields();
  f.name.value = e.name;
  f.intensity.value = e.intensity;
  if (e.timed) f.minutes.value = e.minutes;
  if (e.rounds != null) f.rounds.value = e.rounds;
  if (e.sets != null) { f.sets.value = e.sets; f.reps.value = e.reps; f.weightLifted.value = e.weightLifted; }
  if (e.style != null) f.style.value = e.style;
  f.exerciseId.value = exerciseId;
  f.exerciseId.disabled = false;
  document.getElementById("exercise-title").textContent = "Edit exercise";
  document.getElementById("exercise-submit").textContent = "Save changes";
  document.getElementById("edit-cancel").classList.remove("hidden");
  exForm.classList.add("editing");
  exForm.scrollIntoView({ behavior: "smooth", block: "nearest" });
  f.name.focus();
  markEditingRow();
}

function stopEdit() {
  editing = null;
  workoutSelect.disabled = false;
  exForm.elements.exerciseId.disabled = true;
  exForm.elements.name.value = "";
  document.getElementById("exercise-title").textContent = "2. Add an exercise";
  document.getElementById("exercise-submit").textContent = "Add exercise";
  document.getElementById("edit-cancel").classList.add("hidden");
  exForm.classList.remove("editing");
  markEditingRow();
}
document.getElementById("edit-cancel").addEventListener("click", stopEdit);
document.addEventListener("keydown", e => { if (e.key === "Escape" && editing) stopEdit(); });

function markEditingRow() {
  document.querySelectorAll("tr[data-row]").forEach(tr =>
    tr.classList.toggle("is-editing", !!editing && tr.dataset.row === `${editing.workoutId}-${editing.exerciseId}`));
}

// ---------- Drawing ----------
const TYPES = ["Cardio", "HIIT", "Strength", "Yoga"];

// One stacked bar: how much of the workout's calories each exercise type burns
function breakdown(w) {
  if (!w.totalCalories) return "";
  const parts = TYPES.map(t => ({
    t, kcal: w.exercises.filter(e => e.type === t).reduce((s, e) => s + e.calories, 0)
  })).filter(p => p.kcal > 0);
  const pct = p => Math.round(p.kcal * 100 / w.totalCalories);
  return `
    <div class="breakdown" aria-label="Calories by exercise type">
      <div class="bar">${parts.map(p =>
        `<span class="${p.t}" style="width:${p.kcal * 100 / w.totalCalories}%" title="${p.t}: ${p.kcal} kcal"></span>`).join("")}
      </div>
      <div class="legend">${parts.map(p =>
        `<span><i class="${p.t}"></i>${p.t} <b>${p.kcal}</b> kcal <span class="muted">(${pct(p)}%)</span></span>`).join("")}
      </div>
    </div>`;
}

// Load all workouts from the Java backend and draw them
async function refresh() {
  workouts = await api("/api/workouts");
  const keep = workoutSelect.value;
  workoutSelect.innerHTML = workouts.map(w => `<option value="${w.id}">${esc(w.name)}</option>`).join("");
  if (workouts.some(w => String(w.id) === keep)) workoutSelect.value = keep;

  // the exercise being edited was deleted -> leave edit mode
  if (editing && !workouts.some(w => w.id === editing.workoutId && w.exercises.some(e => e.id === editing.exerciseId))) stopEdit();

  const box = document.getElementById("workouts");
  if (!workouts.length) { box.innerHTML = `<div class="workout empty">No workouts yet. Create one on the left.</div>`; return; }
  box.innerHTML = workouts.map(w => `
    <div class="workout">
      <div class="workout-head">
        <h2>${esc(w.name)} <span class="muted">· ${w.weight} kg</span></h2>
        <button class="link" data-del-workout="${w.id}">Delete workout</button>
      </div>
      <div class="totals">
        <div class="total cal"><span>${w.totalCalories}</span><small>Total kcal</small></div>
        <div class="total"><span>${w.totalMinutes}</span><small>Total minutes</small></div>
        <div class="total"><span>${w.exercises.length}</span><small>Exercises (${w.timedCount} timed)</small></div>
      </div>
      ${breakdown(w)}
      ${w.exercises.length ? `
      <div class="table-wrap"><table>
        <tr><th>Type</th><th>Exercise</th><th class="hide-sm">Details</th><th>Min</th><th>kcal</th><th></th></tr>
        ${w.exercises.map(e => `
          <tr data-row="${w.id}-${e.id}">
            <td><span class="badge ${e.type}">${e.type}</span></td>
            <td>${esc(e.name)}<div class="show-sm muted">${esc(e.details)}</div></td>
            <td class="hide-sm muted">${esc(e.details)}</td>
            <td>${e.minutes}</td>
            <td><b>${e.calories}</b></td>
            <td class="actions">
              <button class="link" data-edit-ex="${e.id}" data-workout="${w.id}" title="Edit">Edit</button>
              <button class="link" data-del-ex="${e.id}" data-workout="${w.id}" title="Remove">✕</button>
            </td>
          </tr>`).join("")}
      </table></div>` : `<p class="muted">No exercises yet - add some from the form.</p>`}
    </div>`).join("");
  markEditingRow();
}

document.getElementById("workout-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    const w = await api("/api/workouts", new FormData(e.target));
    e.target.reset();
    if (editing) stopEdit();
    await refresh();
    workoutSelect.value = w.id;
    show(`Workout "${w.name}" created.`, true);
  } catch (err) { show(err.message, false); }
});

exForm.addEventListener("submit", async e => {
  e.preventDefault();
  const data = new FormData(exForm);
  try {
    if (editing) {
      data.set("workoutId", editing.workoutId);  // the select is disabled, so add it by hand
      await api("/api/exercises/update", data);
      stopEdit();
      show("Exercise updated.", true);
    } else {
      await api("/api/exercises", data);
      exForm.elements.name.value = "";
      show("Exercise added.", true);
    }
    refresh();
  } catch (err) { show(err.message, false); }
});

// Edit / delete buttons (workout or single exercise)
document.getElementById("workouts").addEventListener("click", async e => {
  const d = e.target.dataset;
  try {
    if (d.editEx) return startEdit(Number(d.workout), Number(d.editEx));
    if (d.delWorkout && confirm("Delete this workout?")) await api("/api/workouts/delete", { id: d.delWorkout });
    if (d.delEx) await api("/api/exercises/delete", { workoutId: d.workout, exerciseId: d.delEx });
    refresh();
  } catch (err) { show(err.message, false); }
});

updateFields();
refresh();
