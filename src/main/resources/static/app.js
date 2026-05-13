const sessionKey = 'audioLabSession';

const state = {
    page: document.body.dataset.page,
    mode: 'login',
    user: null,
    credentials: restoreCredentials(),
    audioFiles: [],
    results: [],
    objectUrls: new Map(),
};

document.addEventListener('DOMContentLoaded', init);

function init() {
    bindCommonEvents();

    if (state.page === 'login') {
        bindAuthPage();
        if (state.credentials) {
            window.location.href = '/dashboard.html';
        }
        return;
    }

    if (!state.credentials) {
        window.location.href = '/login.html';
        return;
    }

    loadCurrentUser()
        .then(() => {
            renderSession();
            if (state.page === 'dashboard') {
                return loadDashboard();
            }
            if (state.page === 'audio') {
                bindAudioPage();
                return loadAudio();
            }
            if (state.page === 'results') {
                bindResultsPage();
                return loadResultsPage();
            }
            return null;
        })
        .catch(() => {
            logout(false);
        });
}

function bindCommonEvents() {
    const logoutButton = document.querySelector('#logoutButton');
    if (logoutButton) {
        logoutButton.addEventListener('click', () => logout(true));
    }

    const refreshButton = document.querySelector('#refreshButton');
    if (refreshButton) {
        refreshButton.addEventListener('click', loadAudio);
    }
}

function bindAuthPage() {
    const loginTab = document.querySelector('#loginTab');
    const registerTab = document.querySelector('#registerTab');
    const authForm = document.querySelector('#authForm');

    loginTab.addEventListener('click', () => setAuthMode('login'));
    registerTab.addEventListener('click', () => setAuthMode('register'));
    authForm.addEventListener('submit', handleAuth);
}

function bindAudioPage() {
    const uploadForm = document.querySelector('#uploadForm');
    uploadForm.addEventListener('submit', handleUpload);
}

function bindResultsPage() {
    const resultForm = document.querySelector('#resultForm');
    const rating = document.querySelector('#rating');
    const ratingValue = document.querySelector('#ratingValue');

    rating.addEventListener('input', () => {
        ratingValue.textContent = rating.value;
    });
    resultForm.addEventListener('submit', handleResult);
}

function setAuthMode(mode) {
    state.mode = mode;
    const loginTab = document.querySelector('#loginTab');
    const registerTab = document.querySelector('#registerTab');
    const authSubmit = document.querySelector('#authSubmit');
    const password = document.querySelector('#password');

    loginTab.classList.toggle('active', mode === 'login');
    registerTab.classList.toggle('active', mode === 'register');
    authSubmit.innerHTML = mode === 'login'
        ? '<i class="bi bi-box-arrow-in-right me-2"></i>Войти'
        : '<i class="bi bi-person-plus me-2"></i>Создать аккаунт';
    password.autocomplete = mode === 'login' ? 'current-password' : 'new-password';
}

async function handleAuth(event) {
    event.preventDefault();
    const username = document.querySelector('#username').value.trim();
    const password = document.querySelector('#password').value;

    try {
        if (state.mode === 'register') {
            await api('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify({ username, password }),
                publicRequest: true,
            });
        }

        const user = await api('/api/auth/login', {
            headers: authHeader(username, password),
        });

        state.user = user;
        state.credentials = { username, password };
        sessionStorage.setItem(sessionKey, JSON.stringify(state.credentials));
        window.location.href = '/dashboard.html';
    } catch (error) {
        showToast(error.message, true);
    }
}

async function handleUpload(event) {
    event.preventDefault();
    const audioFile = document.querySelector('#audioFile');
    const audioName = document.querySelector('#audioName');
    const formData = new FormData();

    formData.append('file', audioFile.files[0]);
    if (audioName.value.trim()) {
        formData.append('name', audioName.value.trim());
    }

    try {
        await api('/api/audio', {
            method: 'POST',
            body: formData,
        });
        event.target.reset();
        await loadAudio();
        showToast('Аудио загружено');
    } catch (error) {
        showToast(error.message, true);
    }
}

async function handleResult(event) {
    event.preventDefault();
    const resultAudio = document.querySelector('#resultAudio');
    const rating = document.querySelector('#rating');
    const equipmentConfig = document.querySelector('#equipmentConfig');

    try {
        await api('/api/results', {
            method: 'POST',
            body: JSON.stringify({
                audioFileId: Number(resultAudio.value),
                rating: Number(rating.value),
                equipmentConfig: equipmentConfig.value.trim(),
            }),
        });
        equipmentConfig.value = '';
        await loadResultsPage();
        showToast('Результат сохранен');
    } catch (error) {
        showToast(error.message, true);
    }
}

async function loadCurrentUser() {
    state.user = await api('/api/auth/login');
}

async function loadDashboard() {
    await Promise.all([loadAudio(false), loadResults(false)]);
    renderMetrics();
    renderAudioList(state.audioFiles.slice(0, 4));
    renderResultsList(state.results.slice(0, 5));
}

async function loadAudio(updateMetrics = true) {
    state.audioFiles = await api('/api/audio');
    if (updateMetrics) {
        renderMetrics();
    }
    renderAudioList(state.audioFiles);
}

async function loadResultsPage() {
    await Promise.all([loadAudio(false), loadResults(false)]);
    renderMetrics();
    renderAudioSelect();
    renderResultsList(state.results);
}

async function loadResults(updateMetrics = true) {
    state.results = await api('/api/results');
    if (updateMetrics) {
        renderMetrics();
    }
    renderResultsList(state.results);
}

function renderSession() {
    const sessionStatus = document.querySelector('#sessionStatus');
    if (sessionStatus && state.user) {
        sessionStatus.textContent = state.user.username;
        sessionStatus.className = 'badge text-bg-success-subtle text-success-emphasis';
    }
}

function renderMetrics() {
    const audioCount = document.querySelector('#audioCount');
    const resultCount = document.querySelector('#resultCount');

    if (audioCount) {
        audioCount.textContent = state.audioFiles.length;
    }
    if (resultCount) {
        resultCount.textContent = state.results.length;
    }
}

function renderAudioList(audioFiles) {
    const audioList = document.querySelector('#audioList');
    if (!audioList) {
        return;
    }

    revokeObjectUrls();
    if (!audioFiles || audioFiles.length === 0) {
        audioList.innerHTML = emptyState('bi-file-earmark-music', 'Аудиофайлы пока не добавлены');
        return;
    }

    audioList.innerHTML = audioFiles.map((audio) => `
        <article class="audio-row">
            <div class="row-head">
                <div>
                    <h3 class="item-title">${escapeHtml(audio.name)}</h3>
                    <div class="item-meta">
                        <span>${escapeHtml(audio.contentType)}</span>
                        <span>${formatBytes(audio.sizeBytes)}</span>
                        <span>${formatDate(audio.createdAt)}</span>
                    </div>
                </div>
                <span class="badge ${audio.synthetic ? 'text-bg-primary' : 'text-bg-success'}">
                    ${audio.synthetic ? 'Синтетика' : 'Загрузка'}
                </span>
            </div>
            <audio class="audio-player" controls preload="none" data-audio-id="${audio.id}"></audio>
        </article>
    `).join('');

    audioList.querySelectorAll('.audio-player').forEach((player) => {
        player.addEventListener('play', () => hydratePlayer(player), { once: true });
    });
}

function renderAudioSelect() {
    const resultAudio = document.querySelector('#resultAudio');
    if (!resultAudio) {
        return;
    }

    if (state.audioFiles.length === 0) {
        resultAudio.innerHTML = '<option value="">Нет доступных аудио</option>';
        resultAudio.disabled = true;
        return;
    }

    resultAudio.disabled = false;
    resultAudio.innerHTML = state.audioFiles
        .map((audio) => `<option value="${audio.id}">${escapeHtml(audio.name)}</option>`)
        .join('');
}

function renderResultsList(results) {
    const resultList = document.querySelector('#resultList');
    if (!resultList) {
        return;
    }

    if (!results || results.length === 0) {
        resultList.innerHTML = emptyState('bi-clipboard-data', 'Сохраненных результатов пока нет');
        return;
    }

    resultList.innerHTML = results.map((result) => `
        <article class="result-row">
            <div class="row-head">
                <div>
                    <h3 class="item-title">${escapeHtml(result.audioFileName)}</h3>
                    <div class="item-meta">
                        <span>${formatDate(result.testedAt)}</span>
                        <span>${escapeHtml(result.username)}</span>
                    </div>
                </div>
                <span class="rating-badge">${result.rating}/5</span>
            </div>
            <p class="equipment">${escapeHtml(result.equipmentConfig)}</p>
        </article>
    `).join('');
}

async function hydratePlayer(player) {
    const audioId = player.dataset.audioId;
    if (state.objectUrls.has(audioId)) {
        player.src = state.objectUrls.get(audioId);
        return;
    }

    try {
        const response = await fetch(`/api/audio/${audioId}/content`, {
            headers: authHeader(state.credentials.username, state.credentials.password),
        });
        if (!response.ok) {
            throw new Error('Не удалось загрузить аудио');
        }
        const objectUrl = URL.createObjectURL(await response.blob());
        state.objectUrls.set(audioId, objectUrl);
        player.src = objectUrl;
        await player.play();
    } catch (error) {
        showToast(error.message, true);
    }
}

async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    const isFormData = options.body instanceof FormData;

    if (!options.publicRequest && state.credentials) {
        Object.entries(authHeader(state.credentials.username, state.credentials.password))
            .forEach(([key, value]) => headers.set(key, value));
    }

    if (options.body && !isFormData && !headers.has('Content-Type')) {
        headers.set('Content-Type', 'application/json');
    }

    const response = await fetch(path, { ...options, headers });
    if (!response.ok) {
        throw new Error(await readError(response));
    }
    if (response.status === 204) {
        return null;
    }
    return response.json();
}

async function readError(response) {
    try {
        const data = await response.json();
        return data.detail || data.message || data.error || `Ошибка ${response.status}`;
    } catch {
        return `Ошибка ${response.status}`;
    }
}

function authHeader(username, password) {
    return {
        Authorization: `Basic ${btoa(unescape(encodeURIComponent(`${username}:${password}`)))}`,
    };
}

function restoreCredentials() {
    const rawSession = sessionStorage.getItem(sessionKey);
    if (!rawSession) {
        return null;
    }

    try {
        return JSON.parse(rawSession);
    } catch {
        sessionStorage.removeItem(sessionKey);
        return null;
    }
}

function logout(redirect) {
    state.user = null;
    state.credentials = null;
    sessionStorage.removeItem(sessionKey);
    revokeObjectUrls();
    if (redirect) {
        window.location.href = '/login.html';
    }
}

function revokeObjectUrls() {
    state.objectUrls.forEach((url) => URL.revokeObjectURL(url));
    state.objectUrls.clear();
}

function emptyState(icon, text) {
    return `<div class="empty-state"><i class="bi ${icon}"></i>${escapeHtml(text)}</div>`;
}

function formatBytes(bytes) {
    if (bytes < 1024) {
        return `${bytes} B`;
    }
    if (bytes < 1024 * 1024) {
        return `${(bytes / 1024).toFixed(1)} KB`;
    }
    return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}

function formatDate(value) {
    return new Intl.DateTimeFormat('ru-RU', {
        dateStyle: 'short',
        timeStyle: 'short',
    }).format(new Date(value));
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function showToast(message, error = false) {
    const toastHost = document.querySelector('#toastHost');
    const toastElement = document.createElement('div');
    toastElement.className = `toast align-items-center text-bg-${error ? 'danger' : 'dark'} border-0`;
    toastElement.setAttribute('role', 'status');
    toastElement.setAttribute('aria-live', 'polite');
    toastElement.innerHTML = `
        <div class="d-flex">
            <div class="toast-body">${escapeHtml(message)}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Закрыть"></button>
        </div>
    `;
    toastHost.append(toastElement);
    const toast = new bootstrap.Toast(toastElement, { delay: 3200 });
    toastElement.addEventListener('hidden.bs.toast', () => toastElement.remove());
    toast.show();
}
