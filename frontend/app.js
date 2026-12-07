// Small helper: GET when no body, POST form data when a body is given
const api = (url, body) =>
  fetch(url, body ? { method: "POST", body: new URLSearchParams(body) } : undefined)
    .then(async r => { const d = await r.json(); if (!r.ok) throw new Error(d.error); return d; });

const msg = document.getElementById("msg");
function show(text, ok) { msg.textContent = text; msg.style.color = ok ? "#2b8a3e" : "#d33"; }
function esc(s) { const d = document.createElement("div"); d.textContent = s; return d.innerHTML; }

// Show only the form fields that match the chosen exercise type
const typeSelect = document.getElementById("type");
function updateFields() {
  document.querySelectorAll("[data-for]").forEach(el => {
    const hide = !el.dataset.for.split(" ").includes(typeSelect.value);
    el.classList.toggle("hidden", hide);
    // disabled fields are not validated or sent, so hidden fields can't block the form
    el.querySelectorAll("input, select").forEach(i => i.disabled = hide);
  });
}
typeSelect.addEventListener("change", updateFields);

// Load all workouts from the Java backend and draw them
async function refresh() {
  const workouts = await api("/api/workouts");
  const select = document.getElementById("workout-select");
  const keep = select.value;
  select.innerHTML = workouts.map(w => `<option value="${w.id}">${esc(w.name)}</option>`).join("");
  if (workouts.some(w => String(w.id) === keep)) select.value = keep;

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
      ${w.exercises.length ? `
      <table>
        <tr><th>Type</th><th>Exercise</th><th class="hide-sm">Details</th><th>Min</th><th>kcal</th><th></th></tr>
        ${w.exercises.map(e => `
          <tr>
            <td><span class="badge ${e.type}">${e.type}</span></td>
            <td>${esc(e.name)}</td>
            <td class="hide-sm muted">${esc(e.details)}</td>
            <td>${e.minutes}</td>
            <td><b>${e.calories}</b></td>
            <td><button class="link" data-del-ex="${e.id}" data-workout="${w.id}">✕</button></td>
          </tr>`).join("")}
      </table>` : `<p class="muted">No exercises yet - add some from the form.</p>`}
    </div>`).join("");
}

document.getElementById("workout-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    const w = await api("/api/workouts", new FormData(e.target));
    e.target.reset();
    await refresh();
    document.getElementById("workout-select").value = w.id;
    show(`Workout "${w.name}" created.`, true);
  } catch (err) { show(err.message, false); }
});

document.getElementById("exercise-form").addEventListener("submit", async e => {
  e.preventDefault();
  try {
    await api("/api/exercises", new FormData(e.target));
    e.target.querySelector("[name=name]").value = "";
    show("Exercise added.", true);
    refresh();
  } catch (err) { show(err.message, false); }
});

// Delete buttons (workout or single exercise)
document.getElementById("workouts").addEventListener("click", async e => {
  const d = e.target.dataset;
  try {
    if (d.delWorkout && confirm("Delete this workout?")) await api("/api/workouts/delete", { id: d.delWorkout });
    if (d.delEx) await api("/api/exercises/delete", { workoutId: d.workout, exerciseId: d.delEx });
    refresh();
  } catch (err) { show(err.message, false); }
});

updateFields();
refresh();
