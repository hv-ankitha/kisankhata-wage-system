const tokenStorageKey = "kisankhata.session";
let session = readSession();
const messageBox = document.getElementById("message");

function readSession() {
	try {
		return JSON.parse(sessionStorage.getItem(tokenStorageKey) || "null");
	} catch {
		sessionStorage.removeItem(tokenStorageKey);
		return null;
	}
}

function showMessage(message) {
	messageBox.textContent = message;
	messageBox.classList.add("visible");
}

function clearMessage() {
	messageBox.textContent = "";
	messageBox.classList.remove("visible");
}

function setupNavigation(layoutId) {
	const layout = document.getElementById(layoutId);
	const buttons = [...layout.querySelectorAll("[data-panel-target]")];
	const panels = [...layout.querySelectorAll("[data-panel]")];

	function activate(button) {
		panels.forEach(panel => {
			panel.hidden = panel.id !== button.dataset.panelTarget;
		});
		buttons.forEach(item => {
			const selected = item === button;
			item.classList.toggle("active", selected);
			if (selected) {
				item.setAttribute("aria-current", "page");
			} else {
				item.removeAttribute("aria-current");
			}
		});
	}

	buttons.forEach(button => {
		button.addEventListener("click", () => activate(button));
	});
	activate(buttons[0]);
}

function configureNavigation(layoutId, isOwner) {
	const layout = document.getElementById(layoutId);
	const buttons = [...layout.querySelectorAll("[data-panel-target]")];
	buttons.forEach(button => {
		if (button.hasAttribute("data-owner-only")) {
			button.hidden = !isOwner;
		}
	});

	const selected = buttons.find(button => button.classList.contains("active") && !button.hidden);
	const next = selected || buttons.find(button => !button.hidden);
	if (next) {
		next.click();
	}
}

async function request(path, options = {}) {
	const headers = new Headers(options.headers || {});
	if (options.body) {
		headers.set("Content-Type", "application/json");
	}
	if (session?.token) {
		headers.set("Authorization", `Bearer ${session.token}`);
	}

	const response = await fetch(path, { ...options, headers });
	const text = await response.text();
	let result = null;
	if (text) {
		try {
			result = JSON.parse(text);
		} catch {
			result = text;
		}
	}
	if (!response.ok) {
		throw new Error(result?.message || `Request failed (${response.status})`);
	}
	return result;
}

function formValues(form) {
	return Object.fromEntries(new FormData(form).entries());
}

function numberOrNull(value) {
	return value === "" || value == null ? null : Number(value);
}

function escapeCell(value) {
	return value == null ? "" : String(value);
}

function renderTable(container, columns, rows) {
	container.replaceChildren();
	if (!rows.length) {
		container.textContent = "No records for this period.";
		return;
	}

	const table = document.createElement("table");
	const head = document.createElement("thead");
	const headerRow = document.createElement("tr");
	for (const column of columns) {
		const cell = document.createElement("th");
		cell.textContent = column.label;
		headerRow.append(cell);
	}
	head.append(headerRow);
	table.append(head);

	const body = document.createElement("tbody");
	for (const row of rows) {
		const tableRow = document.createElement("tr");
		for (const column of columns) {
			const cell = document.createElement("td");
			cell.textContent = escapeCell(column.value(row));
			tableRow.append(cell);
		}
		body.append(tableRow);
	}
	table.append(body);
	container.append(table);
}

function renderList(container, rows, textForRow) {
	container.replaceChildren();
	if (!rows.length) {
		const item = document.createElement("li");
		item.textContent = "No records yet.";
		container.append(item);
		return;
	}
	for (const row of rows) {
		const item = document.createElement("li");
		item.textContent = textForRow(row);
		container.append(item);
	}
}

async function refreshHealth() {
	const health = document.getElementById("health");
	try {
		const status = await request("/api/health", { headers: {} });
		health.textContent = `Service ${status.status} · Database ${status.database}`;
		health.classList.toggle("down", status.database !== "UP");
	} catch {
		health.textContent = "Service unavailable";
		health.classList.add("down");
	}
}

async function refreshBootstrapStatus() {
	const setupCard = document.getElementById("bootstrap-form");
	if (session?.token) {
		setupCard.hidden = true;
		return;
	}
	try {
		const status = await request("/api/auth/bootstrap/status", { headers: {} });
		setupCard.hidden = status.ownerInitialized;
	} catch {
		setupCard.hidden = true;
	}
}

async function showSession() {
	clearMessage();
	if (!session?.token) {
		document.getElementById("authentication").hidden = false;
		document.getElementById("dashboard").hidden = true;
		return;
	}

	try {
		session.user = await request("/api/auth/me");
		sessionStorage.setItem(tokenStorageKey, JSON.stringify(session));
		document.getElementById("authentication").hidden = true;
		document.getElementById("dashboard").hidden = false;
		document.getElementById("user-name").textContent = session.user.username;
		document.getElementById("user-role").textContent = session.user.role;
		const isWorker = session.user.role === "WORKER";
		document.getElementById("management").hidden = isWorker;
		document.getElementById("worker-view").hidden = !isWorker;
		configureNavigation("management", session.user.role === "OWNER");
		configureNavigation("worker-view", true);
		if (isWorker) {
			await loadWorkerData(session.user.workerId);
		} else {
			await loadManagementData();
		}
	} catch (error) {
		sessionStorage.removeItem(tokenStorageKey);
		session = null;
		document.getElementById("authentication").hidden = false;
		document.getElementById("dashboard").hidden = true;
		showMessage(error.message);
	}
}

async function loadManagementData() {
	const [farms, fields, jobs, workers, advances, payouts, budgets] = await Promise.all([
		request("/api/farms"),
		request("/api/fields"),
		request("/api/jobs"),
		request("/api/workers"),
		request("/api/advances"),
		request("/api/payouts"),
		request("/api/budgets")
	]);

	renderList(document.getElementById("farms-list"), farms,
		farm => `#${farm.id} · ${farm.name}${farm.location ? ` · ${farm.location}` : ""}`);
	renderList(document.getElementById("fields-list"), fields,
		field => `#${field.id} · ${field.name} · farm ${field.farmId} · ${field.areaAcres} acres${field.cropName ? ` · ${field.cropName}` : ""}`);
	renderList(document.getElementById("jobs-list"), jobs,
		job => `#${job.id} · ${job.name} · farm ${job.farmId}`);
	renderList(document.getElementById("workers-list"), workers,
		worker => `#${worker.id} · ${worker.fullName} · ${worker.phone}`);
	renderList(document.getElementById("advances-list"), advances,
		advance => `Worker ${advance.workerId} · ${advance.amount} · outstanding ${advance.outstandingBalance}`);
	renderList(document.getElementById("payouts-list"), payouts,
		payout => `Worker ${payout.workerId} · paid ${payout.netPaid} · ${payout.paidDate}`);
	renderList(document.getElementById("budgets-list"), budgets,
		budget => `Farm ${budget.farmId} · spent ${budget.spentAmount} / ${budget.allocatedAmount} · ${budget.status}`);

	const logs = await request("/api/work-logs");
	renderWorkLogs(document.getElementById("work-logs-list"), logs);
	if (session.user.role === "OWNER") {
		const audit = await request("/api/audit-logs");
		renderTable(document.getElementById("audit-list"), [
			{ label: "When", value: row => row.occurredAt },
			{ label: "Actor", value: row => `${row.actorUsername} (${row.actorRole})` },
			{ label: "Action", value: row => `${row.httpMethod} ${row.requestPath}` },
			{ label: "Status", value: row => row.responseStatus }
		], audit);
	}
}

async function loadWorkerData(workerId) {
	if (!workerId) {
		throw new Error("This worker account is not linked to a worker record.");
	}
	const [logs, advances, payouts, notifications] = await Promise.all([
		request(`/api/work-logs?workerId=${workerId}`),
		request(`/api/advances?workerId=${workerId}`),
		request(`/api/payouts?workerId=${workerId}`),
		request(`/api/notifications?workerId=${workerId}`)
	]);
	renderWorkLogs(document.getElementById("my-work-logs"), logs);
	renderList(document.getElementById("my-advances"), advances,
		advance => `Advance ${advance.amount} · outstanding ${advance.outstandingBalance} · ${advance.grantedDate}`);
	renderList(document.getElementById("my-payouts"), payouts,
		payout => `Paid ${payout.netPaid} · ${payout.periodStart} to ${payout.periodEnd}`);
	renderList(document.getElementById("my-notifications"), notifications, notification => {
		const item = `${notification.title}: ${notification.message}${notification.readAt ? " · Read" : " · Unread"}`;
		return item;
	});
}

function renderWorkLogs(container, workLogs) {
	renderTable(container, [
		{ label: "Date", value: row => row.workDate },
		{ label: "Worker", value: row => row.workerId },
		{ label: "Field", value: row => row.fieldName || "—" },
		{ label: "Job", value: row => row.jobName || "—" },
		{ label: "Pay type", value: row => row.payType },
		{ label: "Gross", value: row => row.grossPay },
		{ label: "Net", value: row => row.netPay }
	], workLogs);
}

function bindForm(id, createRequest, onSuccess) {
	const form = document.getElementById(id);
	form.addEventListener("submit", async event => {
		event.preventDefault();
		clearMessage();
		try {
			await createRequest(formValues(form));
			form.reset();
			await onSuccess();
		} catch (error) {
			showMessage(error.message);
		}
	});
}

document.getElementById("login-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const form = event.currentTarget;
	const values = formValues(form);
	try {
		session = await request("/api/auth/login", {
			method: "POST",
			body: JSON.stringify(values)
		});
		sessionStorage.setItem(tokenStorageKey, JSON.stringify(session));
		form.reset();
		await showSession();
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("bootstrap-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const form = event.currentTarget;
	const values = formValues(form);
	try {
		session = await request("/api/auth/bootstrap", {
			method: "POST",
			headers: { "X-Bootstrap-Key": values.bootstrapKey },
			body: JSON.stringify({ username: values.username, password: values.password })
		});
		sessionStorage.setItem(tokenStorageKey, JSON.stringify(session));
		form.reset();
		await showSession();
		await refreshBootstrapStatus();
	} catch (error) {
		showMessage(error.message);
	}
});

bindForm("farm-form", values => request("/api/farms", {
	method: "POST",
	body: JSON.stringify(values)
}), loadManagementData);

bindForm("field-form", values => request("/api/fields", {
	method: "POST",
	body: JSON.stringify({
		farmId: Number(values.farmId),
		name: values.name,
		areaAcres: Number(values.areaAcres),
		cropName: values.cropName || null
	})
}), loadManagementData);

bindForm("job-form", values => request("/api/jobs", {
	method: "POST",
	body: JSON.stringify({
		farmId: Number(values.farmId),
		name: values.name,
		description: values.description || null
	})
}), loadManagementData);

bindForm("worker-form", values => request("/api/workers", {
	method: "POST",
	body: JSON.stringify(values)
}), loadManagementData);

const accountRole = document.querySelector("#account-form select[name='role']");
const accountWorkerLabel = document.getElementById("account-worker-label");

function updateAccountWorkerField() {
	const isWorker = accountRole.value === "WORKER";
	accountWorkerLabel.hidden = !isWorker;
	const workerInput = accountWorkerLabel.querySelector("input");
	workerInput.required = isWorker;
	if (!isWorker) {
		workerInput.value = "";
	}
}

accountRole.addEventListener("change", updateAccountWorkerField);
updateAccountWorkerField();

bindForm("account-form", values => request("/api/auth/users", {
	method: "POST",
	body: JSON.stringify({
		username: values.username,
		password: values.password,
		role: values.role,
		workerId: values.role === "WORKER" ? Number(values.workerId) : null
	})
}), loadManagementData);

bindForm("work-log-form", values => request("/api/work-logs", {
	method: "POST",
	body: JSON.stringify({
		workerId: Number(values.workerId),
		fieldId: numberOrNull(values.fieldId),
		jobId: numberOrNull(values.jobId),
		workDate: values.workDate,
		payType: values.payType,
		quantity: Number(values.quantity),
		ratePerUnit: Number(values.ratePerUnit),
		overtimeHours: Number(values.overtimeHours),
		overtimeRate: Number(values.overtimeRate),
		allowance: Number(values.allowance),
		deduction: Number(values.deduction),
		notes: values.notes || null
	})
}), loadManagementData);

bindForm("advance-form", values => request("/api/advances", {
	method: "POST",
	body: JSON.stringify({
		workerId: Number(values.workerId),
		grantedDate: values.grantedDate,
		amount: Number(values.amount),
		notes: values.notes || null
	})
}), loadManagementData);

bindForm("payout-form", values => request("/api/payouts", {
	method: "POST",
	body: JSON.stringify({
		workerId: Number(values.workerId),
		periodStart: values.periodStart,
		periodEnd: values.periodEnd,
		paidDate: values.paidDate
	})
}), loadManagementData);

bindForm("budget-form", values => request("/api/budgets", {
	method: "POST",
	body: JSON.stringify({
		farmId: Number(values.farmId),
		periodStart: values.periodStart,
		periodEnd: values.periodEnd,
		allocatedAmount: Number(values.allocatedAmount)
	})
}), loadManagementData);

document.getElementById("report-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const values = formValues(event.currentTarget);
	const params = new URLSearchParams({
		periodStart: values.periodStart,
		periodEnd: values.periodEnd
	});
	if (values.farmId) {
		params.set("farmId", values.farmId);
	}
	try {
		const report = await request(`/api/reports/payroll?${params}`);
		renderTable(document.getElementById("report-result"), [
			{ label: "Worker", value: row => `${row.workerName} (#${row.workerId})` },
			{ label: "Work logs", value: row => row.workLogCount },
			{ label: "Gross", value: row => row.grossPay },
			{ label: "Deductions", value: row => row.deductions },
			{ label: "Net", value: row => row.netPay }
		], report.workers);
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("refresh-button").addEventListener("click", async () => {
	clearMessage();
	try {
		if (session.user.role === "WORKER") {
			await loadWorkerData(session.user.workerId);
		} else {
			await loadManagementData();
		}
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("logout-button").addEventListener("click", async () => {
	clearMessage();
	try {
		await request("/api/auth/logout", { method: "POST" });
	} catch (error) {
		showMessage(error.message);
	}
	sessionStorage.removeItem(tokenStorageKey);
	session = null;
	await showSession();
});

setupNavigation("management");
setupNavigation("worker-view");
refreshHealth();
refreshBootstrapStatus();
showSession();
