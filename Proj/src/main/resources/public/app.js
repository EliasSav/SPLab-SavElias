// ---------- helpers ----------
const $ = (selector) => document.querySelector(selector);

async function api(method, url, body) {
    const response = await fetch(url, {
        method,
        headers: body ? {'Content-Type': 'application/json'} : {},
        body: body ? JSON.stringify(body) : undefined
    });
    if (!response.ok) {
        let message = 'Eroare ' + response.status;
        try {
            message = (await response.json()).error || message;
        } catch (e) { /* no JSON body */ }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[c]);
}

function money(value) {
    return (value ?? 0).toLocaleString('ro-RO', {minimumFractionDigits: 2, maximumFractionDigits: 2}) + ' lei';
}

function km(value) {
    return value == null ? '—' : value.toLocaleString('ro-RO') + ' km';
}

function toast(message, isError) {
    const t = $('#toast');
    t.textContent = message;
    t.className = 'toast show' + (isError ? ' error' : '');
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => t.className = 'toast', 2500);
}

function button(text, onClick, cssClass = 'link') {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = cssClass;
    b.textContent = text;
    b.onclick = onClick;
    return b;
}

// ---------- cars list ----------
let selectedCarId = null;

async function loadCars() {
    const cars = await api('GET', '/cars');
    if (!cars.some(c => c.id === selectedCarId)) {
        selectedCarId = cars.length ? cars[0].id : null;
    }
    const list = $('#cars');
    list.innerHTML = '';
    cars.forEach(car => {
        const li = document.createElement('li');
        li.innerHTML = `${esc(car.name)}<small>${esc(car.plate || '')} ${car.modelYear ? '· ' + car.modelYear : ''}</small>`;
        li.className = car.id === selectedCarId ? 'active' : '';
        li.onclick = () => {
            selectedCarId = car.id;
            loadCars();
        };
        list.append(li);
    });
    await loadCar();
}

$('#car-form').onsubmit = async (e) => {
    e.preventDefault();
    const form = e.target;
    const data = {
        name: form.name.value,
        plate: form.plate.value,
        modelYear: form.modelYear.value ? Number(form.modelYear.value) : null,
        serviceIntervalKm: form.serviceIntervalKm.value ? Number(form.serviceIntervalKm.value) : null
    };
    try {
        const car = await api('POST', '/cars', data);
        form.reset();
        selectedCarId = car.id;
        toast('Mașina a fost adăugată');
        await loadCars();
    } catch (err) {
        toast(err.message, true);
    }
};

$('#delete-car').onclick = () => removeElement(selectedCarId);

// ---------- tree (view + add) ----------
const ICONS = {Car: '🚗', CarSystem: '⚙️', Intervention: '🔧', Note: '📝', Photo: '📷', Part: '🔩', Mileage: '📍'};
const ADD_LABEL = {Car: '+ sistem', CarSystem: '+ intervenție', Intervention: '+ element'};
const KINDS = {SERVICE: 'Revizie', REPAIR: 'Reparație', INSPECTION: 'ITP / verificare', OTHER: 'Altele'};

// fields: [name, placeholder, input type, required]
const FORMS = {
    system: {url: id => `/cars/${id}/systems`, fields: [['name', 'Sistem (ex: Motor, Frane)', 'text', true]]},
    intervention: {
        url: id => `/systems/${id}/interventions`,
        fields: [['name', 'Titlu (ex: Schimb ulei)', 'text', true], ['performedOn', '', 'date'], ['kind', '', 'kind']]
    },
    part: {
        url: id => `/interventions/${id}/elements`,
        fields: [['partName', 'Piesă', 'text', true], ['quantity', 'Cantitate', 'number'], ['unitPrice', 'Preț unitar (lei)', 'number', true]]
    },
    mileage: {url: id => `/interventions/${id}/elements`, fields: [['km', 'Kilometraj', 'number', true]]},
    note: {url: id => `/interventions/${id}/elements`, fields: [['text', 'Notă', 'text', true]]},
    photo: {url: id => `/interventions/${id}/elements`, fields: [['url', 'URL poză', 'url', true], ['caption', 'Descriere', 'text']]}
};
const LEAF_TYPES = {part: '🔩 Piesă', mileage: '📍 Kilometraj', note: '📝 Notă', photo: '📷 Poză'};

function describe(el) {
    switch (el.type) {
        case 'Car':
            return `<b>${esc(el.name)}</b> <span class="muted">${esc(el.plate || '')}</span>`;
        case 'CarSystem':
            return `<b>${esc(el.name)}</b>`;
        case 'Intervention':
            return `<b>${esc(el.name)}</b> <span class="muted">${esc(el.performedOn || '')} · ${KINDS[el.kind] || el.kind}</span>`;
        case 'Note':
            return esc(el.text);
        case 'Photo':
            return `<a href="${esc(el.url)}" target="_blank"><img src="${esc(el.url)}" alt=""></a> ${esc(el.caption || '')}`;
        case 'Part':
            return `${esc(el.partName)} <span class="muted">${el.quantity} × ${money(el.unitPrice)} = <b>${money(el.cost)}</b></span>`;
        case 'Mileage':
            return km(el.km);
        default:
            return esc(el.type);
    }
}

function renderNode(el) {
    const li = document.createElement('li');
    const row = document.createElement('div');
    row.className = 'row';
    row.innerHTML = `<span>${ICONS[el.type] || '•'}</span><span class="label">${describe(el)}</span>`;

    const actions = document.createElement('span');
    actions.className = 'actions';
    if (ADD_LABEL[el.type]) {
        actions.append(button(ADD_LABEL[el.type], () => toggleForm(li, el)));
    }
    if (el.type !== 'Car') {
        actions.append(button('✕', () => removeElement(el.id), 'danger small'));
    }
    row.append(actions);
    li.append(row);

    if (el.children && el.children.length) {
        const ul = document.createElement('ul');
        el.children.forEach(child => ul.append(renderNode(child)));
        li.append(ul);
    }
    return li;
}

function toggleForm(li, parent) {
    const existing = li.querySelector(':scope > form');
    if (existing) {
        existing.remove();
        return;
    }
    const form = document.createElement('form');
    form.className = 'inline-form';
    let type = parent.type === 'Car' ? 'system' : parent.type === 'CarSystem' ? 'intervention' : 'part';

    const draw = () => {
        form.innerHTML = '';
        if (parent.type === 'Intervention') {
            const select = document.createElement('select');
            Object.entries(LEAF_TYPES).forEach(([value, label]) => select.add(new Option(label, value, false, value === type)));
            select.onchange = () => {
                type = select.value;
                draw();
            };
            form.append(select);
        }
        FORMS[type].fields.forEach(([name, placeholder, inputType, required]) => {
            let input;
            if (inputType === 'kind') {
                input = document.createElement('select');
                Object.entries(KINDS).forEach(([value, label]) => input.add(new Option(label, value)));
                input.value = 'REPAIR';
            } else {
                input = document.createElement('input');
                input.type = inputType;
                input.placeholder = placeholder;
                if (inputType === 'number') input.step = 'any';
                if (inputType === 'date') input.value = new Date().toISOString().slice(0, 10);
            }
            input.name = name;
            input.required = !!required;
            form.append(input);
        });
        const save = document.createElement('button');
        save.textContent = 'Salvează';
        form.append(save, button('Renunță', () => form.remove()));
        form.querySelector('input')?.focus();
    };
    draw();

    form.onsubmit = async (e) => {
        e.preventDefault();
        const data = {type};
        FORMS[type].fields.forEach(([name, , inputType]) => {
            const value = form.elements[name].value;
            if (value !== '') data[name] = inputType === 'number' ? Number(value) : value;
        });
        try {
            await api('POST', FORMS[type].url(parent.id), data);
            toast('Adăugat');
            await loadCar();
        } catch (err) {
            toast(err.message, true);
        }
    };
    li.querySelector(':scope > .row').after(form);
}

async function removeElement(id) {
    if (!confirm('Ștergi elementul și tot ce conține?')) return;
    try {
        await api('DELETE', `/elements/${id}`);
        toast('Șters');
        await loadCars();
    } catch (err) {
        toast(err.message, true);
    }
}

async function loadCar() {
    $('#empty').hidden = selectedCarId != null;
    $('#car-view').hidden = selectedCarId == null;
    if (selectedCarId == null) return;

    const car = await api('GET', `/cars/${selectedCarId}`);
    $('#car-title').textContent = [car.name, car.plate, car.modelYear].filter(Boolean).join(' · ');
    const tree = $('#tree');
    tree.innerHTML = '';
    tree.append(renderNode(car));
}

loadCars().catch(err => toast(err.message, true));
