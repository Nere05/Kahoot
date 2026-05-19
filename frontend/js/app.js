const API = 'http://localhost:8080/api';
let currentGameId = null;
let currentSessionId = null;
let currentSelectedOption = null;
let currentQuestionId = null;

// Navigation
document.querySelectorAll('.nav-btn, .card[data-view]').forEach(el => {
    el.addEventListener('click', () => {
        const view = el.dataset.view;
        document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
        document.getElementById('view-' + view).classList.add('active');
        if (view === 'games') loadGames();
        if (view === 'groups') loadGroups();
        if (view === 'play') loadPlaySelects();
        if (view === 'scores') loadScoresSessions();
    });
});

// ==================== GAMES ====================
document.getElementById('btn-new-game').addEventListener('click', () => {
    document.getElementById('new-game-form').style.display = 'block';
});

document.getElementById('btn-cancel-game').addEventListener('click', () => {
    document.getElementById('new-game-form').style.display = 'none';
    document.getElementById('game-title').value = '';
    document.getElementById('game-desc').value = '';
});

document.getElementById('btn-save-game').addEventListener('click', async () => {
    const title = document.getElementById('game-title').value.trim();
    const description = document.getElementById('game-desc').value.trim();
    if (!title) return alert('El titulo es obligatorio');
    const res = await fetch(API + '/games', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title, description })
    });
    if (res.ok) {
        document.getElementById('btn-cancel-game').click();
        loadGames();
    } else {
        alert('Error al crear el juego');
    }
});

async function loadGames() {
    const res = await fetch(API + '/games');
    const games = await res.json();
    const container = document.getElementById('games-list');
    container.innerHTML = '<h3>Juegos disponibles</h3>';
    if (games.length === 0) {
        container.innerHTML += '<p>No hay juegos aun.</p>';
        return;
    }
    games.forEach(game => {
        const div = document.createElement('div');
        div.className = 'game-item';
        div.innerHTML = `
            <div>
                <h4>${game.title}</h4>
                <small>${game.description || 'Sin descripcion'} | ${game.questions ? game.questions.length : 0} preguntas</small>
            </div>
            <div class="game-item-actions">
                <button class="btn primary view-game-btn" data-id="${game.id}">Ver</button>
                <button class="btn danger delete-game-btn" data-id="${game.id}">Eliminar</button>
            </div>
        `;
        container.appendChild(div);
    });

    document.querySelectorAll('.view-game-btn').forEach(btn => {
        btn.addEventListener('click', () => showGameDetail(btn.dataset.id));
    });
    document.querySelectorAll('.delete-game-btn').forEach(btn => {
        btn.addEventListener('click', async (e) => {
            e.stopPropagation();
            if (confirm('Eliminar este juego?')) {
                await fetch(API + '/games/' + btn.dataset.id, { method: 'DELETE' });
                loadGames();
                document.getElementById('game-detail').style.display = 'none';
            }
        });
    });
}

async function showGameDetail(gameId) {
    currentGameId = gameId;
    const res = await fetch(API + '/games/' + gameId);
    const game = await res.json();
    document.getElementById('detail-title').textContent = game.title;
    document.getElementById('detail-desc').textContent = game.description || 'Sin descripcion';
    document.getElementById('game-detail').style.display = 'block';

    const questionsContainer = document.getElementById('questions-list');
    questionsContainer.innerHTML = '';
    if (!game.questions || game.questions.length === 0) {
        questionsContainer.innerHTML = '<p>No hay preguntas en este juego.</p>';
    } else {
        game.questions.forEach(q => {
            const div = document.createElement('div');
            div.className = 'question-item';
            const correctLabel = q.options[q.correctAnswer] || 'Opcion ' + (q.correctAnswer + 1);
            div.innerHTML = `
                <div>
                    <div class="question-text">${q.text}</div>
                    <div class="question-options">${q.options.join(' | ')}</div>
                    <div class="question-correct">Correcta: ${correctLabel}</div>
                </div>
                <button class="btn danger delete-q-btn" data-qid="${q.id}">Eliminar</button>
            `;
            questionsContainer.appendChild(div);
        });
        document.querySelectorAll('.delete-q-btn').forEach(btn => {
            btn.addEventListener('click', async () => {
                if (confirm('Eliminar esta pregunta?')) {
                    await fetch(API + '/games/' + gameId + '/questions/' + btn.dataset.qid, { method: 'DELETE' });
                    showGameDetail(gameId);
                }
            });
        });
    }
}

// Add question
document.getElementById('btn-new-question').addEventListener('click', () => {
    document.getElementById('new-question-form').style.display = 'block';
});

document.getElementById('btn-cancel-question').addEventListener('click', () => {
    document.getElementById('new-question-form').style.display = 'none';
    document.getElementById('q-text').value = '';
    for (let i = 0; i < 4; i++) document.getElementById('q-opt-' + i).value = '';
});

document.getElementById('btn-save-question').addEventListener('click', async () => {
    const text = document.getElementById('q-text').value.trim();
    const options = [];
    for (let i = 0; i < 4; i++) {
        const val = document.getElementById('q-opt-' + i).value.trim();
        if (val) options.push(val);
    }
    const correctAnswer = parseInt(document.getElementById('q-correct').value);
    if (!text || options.length < 2) return alert('Completa la pregunta y al menos 2 opciones');

    const res = await fetch(API + '/games/' + currentGameId + '/questions', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text, options, correctAnswer })
    });
    if (res.ok) {
        document.getElementById('btn-cancel-question').click();
        showGameDetail(currentGameId);
    } else {
        alert('Error al anadir pregunta');
    }
});

// ==================== GROUPS ====================
document.getElementById('btn-new-group').addEventListener('click', () => {
    document.getElementById('new-group-form').style.display = 'block';
});

document.getElementById('btn-cancel-group').addEventListener('click', () => {
    document.getElementById('new-group-form').style.display = 'none';
    document.getElementById('group-name').value = '';
    document.getElementById('group-players').value = '';
});

document.getElementById('btn-save-group').addEventListener('click', async () => {
    const name = document.getElementById('group-name').value.trim();
    const playersText = document.getElementById('group-players').value.trim();
    const players = playersText.split('\n').map(s => s.trim()).filter(s => s);
    if (!name || players.length === 0) return alert('Nombre y al menos un jugador son obligatorios');

    const res = await fetch(API + '/groups', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, players })
    });
    if (res.ok) {
        document.getElementById('btn-cancel-group').click();
        loadGroups();
    } else {
        alert('Error al crear grupo');
    }
});

async function loadGroups() {
    const res = await fetch(API + '/groups');
    const groups = await res.json();
    const container = document.getElementById('groups-list');
    container.innerHTML = '<h3>Grupos disponibles</h3>';
    if (groups.length === 0) {
        container.innerHTML += '<p>No hay grupos aun.</p>';
        return;
    }
    groups.forEach(g => {
        const div = document.createElement('div');
        div.className = 'group-item';
        div.innerHTML = `
            <div>
                <h4>${g.name}</h4>
                <small>${g.players ? g.players.length : 0} jugadores: ${g.players ? g.players.join(', ') : ''}</small>
            </div>
        `;
        container.appendChild(div);
    });
}

// ==================== PLAY ====================
async function loadPlaySelects() {
    const [gamesRes, groupsRes] = await Promise.all([
        fetch(API + '/games'),
        fetch(API + '/groups')
    ]);
    const games = await gamesRes.json();
    const groups = await groupsRes.json();

    const gameSelect = document.getElementById('play-game-select');
    const groupSelect = document.getElementById('play-group-select');

    gameSelect.innerHTML = '<option value="">-- Seleccionar juego --</option>' +
        games.map(g => `<option value="${g.id}">${g.title} (${g.questions ? g.questions.length : 0} preguntas)</option>`).join('');

    groupSelect.innerHTML = '<option value="">-- Seleccionar grupo --</option>' +
        groups.map(g => `<option value="${g.id}">${g.name} (${g.players ? g.players.length : 0} jugadores)</option>`).join('');
}

document.getElementById('btn-start-game').addEventListener('click', async () => {
    const gameId = document.getElementById('play-game-select').value;
    const groupId = document.getElementById('play-group-select').value;
    if (!gameId || !groupId) return alert('Selecciona un juego y un grupo');

    const res = await fetch(API + '/sessions', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ gameId, groupId })
    });
    if (!res.ok) {
        const err = await res.text();
        return alert(err);
    }
    const session = await res.json();
    currentSessionId = session.id;

    const gameRes = await fetch(API + '/games/' + gameId);
    const game = await gameRes.json();
    document.getElementById('play-game-title').textContent = game.title;

    const groupRes = await fetch(API + '/groups/' + groupId);
    const group = await groupRes.json();

    document.getElementById('play-setup').style.display = 'none';
    document.getElementById('play-area').style.display = 'block';
    document.getElementById('play-scores-area').style.display = 'none';

    const playerSelect = document.getElementById('play-player-select');
    playerSelect.innerHTML = group.players.map(p => `<option value="${p}">${p}</option>`).join('');

    loadCurrentQuestion();
});

async function loadCurrentQuestion() {
    const res = await fetch(API + '/sessions/' + currentSessionId + '/current-question');
    const data = await res.json();

    if (data.finished) {
        document.getElementById('play-question-card').style.display = 'none';
        document.getElementById('play-scores-area').style.display = 'block';
        loadPlayScores();
        return;
    }

    document.getElementById('play-question-card').style.display = 'block';
    currentQuestionId = data.id;
    document.getElementById('play-question-text').textContent = data.text;

    const optionsContainer = document.getElementById('play-options');
    optionsContainer.innerHTML = '';
    currentSelectedOption = null;

    data.options.forEach((opt, idx) => {
        const btn = document.createElement('button');
        btn.className = 'option-btn';
        btn.textContent = (idx + 1) + '. ' + opt;
        btn.dataset.index = idx;
        btn.addEventListener('click', () => {
            document.querySelectorAll('.option-btn').forEach(b => b.classList.remove('selected'));
            btn.classList.add('selected');
            currentSelectedOption = idx;
        });
        optionsContainer.appendChild(btn);
    });

    const sessionRes = await fetch(API + '/sessions/' + currentSessionId);
    const session = await sessionRes.json();
    const gameRes = await fetch(API + '/games/' + session.gameId);
    const game = await gameRes.json();
    document.getElementById('play-question-counter').textContent =
        'Pregunta ' + (session.currentQuestionIndex + 1) + ' de ' + game.questions.length;

    document.getElementById('play-feedback').textContent = '';
    document.getElementById('btn-submit-answer').style.display = 'inline-block';
    document.getElementById('btn-next-question').style.display = 'none';
}

document.getElementById('btn-submit-answer').addEventListener('click', async () => {
    const playerName = document.getElementById('play-player-select').value;
    if (currentSelectedOption === null) return alert('Selecciona una respuesta');

    const res = await fetch(API + '/sessions/' + currentSessionId + '/answers', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerName, selectedAnswer: currentSelectedOption })
    });

    if (!res.ok) {
        const err = await res.text();
        document.getElementById('play-feedback').textContent = err;
        return;
    }

    const answer = await res.json();
    const feedback = document.getElementById('play-feedback');

    const resGame = await fetch(API + '/sessions/' + currentSessionId + '/current-question');
    const questionData = await resGame.json();

    document.querySelectorAll('.option-btn').forEach((btn, idx) => {
        btn.style.pointerEvents = 'none';
        if (idx === questionData.correctAnswer) {
            btn.classList.add('correct');
        } else if (idx === currentSelectedOption && !answer.correct) {
            btn.classList.add('wrong');
        }
    });

    if (answer.correct) {
        feedback.textContent = 'Correcto!';
        feedback.style.color = '#00b894';
    } else {
        feedback.textContent = 'Incorrecto. La respuesta correcta era la opcion ' + (questionData.correctAnswer + 1);
        feedback.style.color = '#e17055';
    }

    document.getElementById('btn-submit-answer').style.display = 'none';

    // Check if all players answered
    const groupSelect = document.getElementById('play-group-select');
    const groupRes = await fetch(API + '/groups/' + groupSelect.value);
    const group = await groupRes.json();

    const allAnswersRes = await fetch(API + '/sessions/' + currentSessionId + '/answers');
    const allAnswers = await allAnswersRes.json();

    const answeredPlayers = new Set(
        allAnswers.filter(a => a.questionId === currentQuestionId).map(a => a.playerName)
    );
    const allAnswered = group.players.every(p => answeredPlayers.has(p));

    if (allAnswered) {
        document.getElementById('btn-next-question').style.display = 'inline-block';
    } else {
        document.getElementById('play-feedback').textContent += ' | Esperando respuestas de los demas jugadores...';
    }
});

document.getElementById('btn-next-question').addEventListener('click', async () => {
    await fetch(API + '/sessions/' + currentSessionId + '/next', { method: 'POST' });
    loadCurrentQuestion();
});

async function loadPlayScores() {
    const scoresRes = await fetch(API + '/sessions/' + currentSessionId + '/scores');
    const scores = await scoresRes.json();
    document.getElementById('play-scores-table').innerHTML = renderScoresTable(scores);
}

// ==================== SCORES ====================
async function loadScoresSessions() {
    const gamesRes = await fetch(API + '/games');
    const games = await gamesRes.json();
    const allSessions = [];

    // Get all sessions from all games by querying the sessions endpoint
    // Since we don't have a list endpoint, we'll let the user select by session ID or list
    // Let's add a simpler approach: list all sessions by scanning stored session IDs in localStorage idea
    // Or better: just show a manual entry or fetch from a known list

    // For simplicity, populate from answers endpoint demo - let user enter session ID manually
    // Actually, let's just add a text input option
    const select = document.getElementById('scores-session-select');
    // Keep existing options if any, add a default
    select.innerHTML = '<option value="">-- Seleccionar o ingresa ID manual --</option>';
    // We can't easily list all sessions, so add manual input
    // Instead, let's show recently used from a data attribute
    const sessionsRes = await fetch(API + '/sessions');
    // This doesn't exist. Instead ask user to type session ID
    // Or better: let's show a button to load scores from the current session if any
}

document.getElementById('btn-view-scores').addEventListener('click', async () => {
    const sessionId = document.getElementById('scores-session-select').value.trim();
    if (!sessionId) return alert('Ingresa o selecciona un ID de sesion');
    await loadSessionScores(sessionId);
});

async function loadSessionScores(sessionId) {
    try {
        const [scoresRes, sessionRes] = await Promise.all([
            fetch(API + '/sessions/' + sessionId + '/scores'),
            fetch(API + '/sessions/' + sessionId)
        ]);
        if (!scoresRes.ok || !sessionRes.ok) return alert('Sesion no encontrada');

        const scores = await scoresRes.json();
        const session = await sessionRes.json();

        let gameTitle = 'Desconocido';
        let groupName = 'Desconocido';
        try {
            const gameRes = await fetch(API + '/games/' + session.gameId);
            const game = await gameRes.json();
            gameTitle = game.title;
        } catch (e) {}

        document.getElementById('scores-result').innerHTML = `
            <h3>Juego: ${gameTitle}</h3>
            <p>Estado: ${session.status} | Iniciado: ${new Date(session.startedAt).toLocaleString()}</p>
            ${renderScoresTable(scores)}
        `;
    } catch (e) {
        alert('Error al cargar puntuaciones');
    }
}

function renderScoresTable(scores) {
    if (!scores || scores.length === 0) return '<p>No hay puntuaciones aun.</p>';

    const medals = ['🥇', '🥈', '🥉'];
    let html = '<table class="scores-table"><thead><tr><th>#</th><th>Jugador</th><th>Aciertos</th><th>Total Preguntas</th><th>Puntuacion</th></tr></thead><tbody>';
    scores.forEach((s, idx) => {
        const rank = idx + 1;
        const prefix = rank <= 3 ? medals[idx] : rank;
        const pct = s.totalQuestions > 0 ? Math.round((s.score / s.totalQuestions) * 100) : 0;
        html += `<tr class="${rank === 1 ? 'rank-1' : ''}">
            <td><span class="medal">${prefix}</span></td>
            <td><strong>${s.playerName}</strong></td>
            <td>${s.score}</td>
            <td>${s.totalQuestions}</td>
            <td>${pct}%</td>
        </tr>`;
    });
    html += '</tbody></table>';
    return html;
}

// Add manual session ID input in scores
document.addEventListener('DOMContentLoaded', () => {
    const select = document.getElementById('scores-session-select');
    const input = document.createElement('input');
    input.type = 'text';
    input.id = 'scores-session-input';
    input.placeholder = 'O ingresa ID de sesion manualmente';
    input.style.marginTop = '0.5rem';
    select.parentNode.insertBefore(input, select.nextSibling);

    input.addEventListener('input', () => {
        if (input.value.trim()) {
            // Add as option
            const existing = select.querySelector(`option[value="${input.value.trim()}"]`);
            if (!existing) {
                const opt = document.createElement('option');
                opt.value = input.value.trim();
                opt.textContent = input.value.trim();
                select.appendChild(opt);
            }
            select.value = input.value.trim();
        }
    });
});

// Init
loadGames();
