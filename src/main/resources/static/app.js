const tokenStorageKey = "kisankhata.session";
let session = readSession();
let managementWorkLogs = [];
let managementJobs = [];
let managementWorkers = [];
let managementFields = [];
let manualWorkPayType = "DAILY";
let currentWorkerStatement = null;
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
	const buttons = [...layout.querySelectorAll(".sidebar-link")];
	const panels = [...layout.querySelectorAll("[data-panel]")];

	function activate(button) {
		panels.forEach(panel => {
			panel.hidden = panel.id !== button.dataset.panelTarget;
		});

		document.getElementById("worker-statement-form").addEventListener("submit", async event => {
			event.preventDefault();
			clearMessage();
			const values = formValues(event.currentTarget);
			const params = new URLSearchParams({
				workerId: String(session.user.workerId),
				periodStart: values.periodStart,
				periodEnd: values.periodEnd
			});
			try {
				currentWorkerStatement = await request(`/api/reports/worker-statement?${params}`);
				const statement = currentWorkerStatement;
				renderTable(document.getElementById("worker-statement-result"), [
					{ label: "Date", value: row => row.workDate },
					{ label: "Job", value: row => row.jobName || "—" },
					{ label: "Field", value: row => row.fieldName || "—" },
					{ label: "Gross", value: row => row.grossPay },
					{ label: "Net", value: row => row.netPay }
				], statement.workLogs);
				document.getElementById("print-statement-button").hidden = false;
				document.getElementById("worker-statement-result").prepend(
					document.createTextNode(
						`${statement.periodStart} to ${statement.periodEnd} · Gross ${statement.grossPay} · ` +
						`Deductions ${statement.deductions} · Net wages ${statement.netWages} · ` +
						`Paid ${statement.paidAmount} · Pending ${statement.pendingAmount} · ` +
						`Outstanding advances ${statement.outstandingAdvances}`
					)
				);
			} catch (error) {
				showMessage(error.message);
			}
		});

		document.getElementById("print-statement-button").addEventListener("click", () => {
			if (!currentWorkerStatement) return;
			const statement = currentWorkerStatement;
			printTextDocument(
				`Wage statement · ${statement.workerName}`,
				workerStatementText(statement)
			);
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

	layout.querySelectorAll("[data-open-panel]").forEach(button => {
		button.addEventListener("click", () => {
			const target = buttons.find(item => item.dataset.panelTarget === button.dataset.openPanel);
			if (target && !target.hidden) {
				target.click();
			}
		});
	});
}

function configureNavigation(layoutId, isOwner) {
	const layout = document.getElementById(layoutId);
	const buttons = [...layout.querySelectorAll(".sidebar-link")];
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

function setOwnerActions(isOwner) {
	document.querySelectorAll("[data-owner-action]").forEach(form => {
		form.hidden = !isOwner;
	});
}

function todayString() {
	const today = new Date();
	return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
}

function setDateDefaults(root = document) {
	root.querySelectorAll('input[type="date"]').forEach(input => {
		if (!input.value) input.value = todayString();
	});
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

function renderTable(container, columns, rows, actionForRow) {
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
	if (actionForRow) {
		const cell = document.createElement("th");
		cell.textContent = "Actions";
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
		if (actionForRow) {
			const cell = document.createElement("td");
			actionForRow(row, cell);
			tableRow.append(cell);
		}
		body.append(tableRow);
	}
	table.append(body);
	container.append(table);
}

function addActionButton(container, label, action, className = "secondary") {
	const button = document.createElement("button");
	button.type = "button";
	button.className = className;
	button.textContent = label;
	button.addEventListener("click", async () => {
		clearMessage();
		try {
			await action();
		} catch (error) {
			showMessage(error.message);
		}
	});
	container.append(button);
}

function renderActionList(container, rows, textForRow, actionsForRow) {
	container.replaceChildren();
	if (!rows.length) {
		const item = document.createElement("li");
		item.textContent = "No records yet.";
		container.append(item);
		return;
	}
	for (const row of rows) {
		const item = document.createElement("li");
		const text = document.createElement("span");
		text.textContent = textForRow(row);
		item.append(text);
		actionsForRow(row, item);
		container.append(item);
	}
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

function setSelectOptions(id, items, labelForItem, optional = false) {
	const select = document.getElementById(id);
	if (!select) {
		throw new Error(`Select element #${id} was not found.`);
	}
	const selectedValues = select.multiple
		? [...select.selectedOptions].map(option => option.value)
		: [select.value];
	select.replaceChildren();
	if (!select.multiple) {
		const placeholder = document.createElement("option");
		placeholder.value = "";
		placeholder.textContent = optional ? "All" : items.length ? "Select..." : "Add a record first";
		select.append(placeholder);
	}

	for (const item of items) {
		const option = document.createElement("option");
		option.value = item.id;
		option.textContent = labelForItem(item);
		select.append(option);
	}

	for (const selectedValue of selectedValues) {
		if (items.some(item => String(item.id) === selectedValue)) {
			const option = [...select.options].find(item => item.value === selectedValue);
			if (option) option.selected = true;
		}
	}
}

function populateManagementSelects(farms, fields, jobs, workers) {
	managementJobs = jobs;
	managementWorkers = workers;
	managementFields = fields;
	const farmLabel = farm => `#${farm.id} · ${farm.name}`;
	const fieldLabel = field => `#${field.id} · ${field.name}${field.cropName ? ` · ${field.cropName}` : ""}`;
	const jobLabel = job => `#${job.id} · ${job.name}`;
	const workerLabel = worker => `#${worker.id} · ${worker.fullName}`;

	["field-farm-select", "job-farm-select", "budget-farm-select", "report-farm-select"]
		.forEach(id => setSelectOptions(id, farms, farmLabel, id === "report-farm-select"));
	setSelectOptions("work-field-select", fields, fieldLabel, true);
	setSelectOptions("filter-field-select", fields, fieldLabel, true);
	const activeJobs = jobs.filter(job => job.active);
	const activeWorkers = workers.filter(worker => worker.active);
	setSelectOptions("work-job-select", activeJobs.filter(job => job.payType !== "CONTRACT"),
		job => `${jobLabel(job)} · farm ${job.farmId}`, true);
	setSelectOptions("filter-job-select", activeJobs, jobLabel, true);
	["work-worker-select", "advance-worker-select", "account-worker-select"]
		.forEach(id => setSelectOptions(id, activeWorkers, workerLabel, id === "account-worker-select"));
	setSelectOptions("contract-worker-select", activeWorkers, workerLabel, true);
	setSelectOptions("contract-job-select", activeJobs.filter(job => job.payType === "CONTRACT"),
		job => `${jobLabel(job)} · farm ${job.farmId}`);
	setSelectOptions("contract-field-select", fields, fieldLabel, true);
	setSelectOptions("statement-worker-select", workers, workerLabel);
	setSelectOptions("filter-worker-select", workers, workerLabel, true);
	synchronizeWorkLogFarmSelection();
	synchronizeContractFarmSelection();
	configureWorkLogOvertimeFields();
}

function synchronizeWorkLogFarmSelection(changedSelect) {
	const fieldSelect = document.getElementById("work-field-select");
	const jobSelect = document.getElementById("work-job-select");
	let selectedField = managementFields.find(field => String(field.id) === fieldSelect.value);
	let selectedJob = managementJobs.find(job => String(job.id) === jobSelect.value);

	if (changedSelect === "field" && selectedField && selectedJob
			&& String(selectedField.farmId) !== String(selectedJob.farmId)) {
		jobSelect.value = "";
		selectedJob = null;
	}
	if (changedSelect === "job" && selectedField && selectedJob
			&& String(selectedField.farmId) !== String(selectedJob.farmId)) {
		fieldSelect.value = "";
		selectedField = null;
	}

	const availableJobs = managementJobs.filter(job => job.active && job.payType !== "CONTRACT"
			&& (!selectedField || String(job.farmId) === String(selectedField.farmId)));
	setSelectOptions("work-job-select", availableJobs,
		job => `#${job.id} · ${job.name} · farm ${job.farmId}`, true);

	selectedJob = managementJobs.find(job => String(job.id) === jobSelect.value);
	const availableFields = managementFields.filter(field =>
		!selectedJob || String(field.farmId) === String(selectedJob.farmId));
	setSelectOptions("work-field-select", availableFields,
		field => `#${field.id} · ${field.name}${field.cropName ? ` · ${field.cropName}` : ""}`, true);
}

function synchronizeContractFarmSelection(changedSelect) {
	const fieldSelect = document.getElementById("contract-field-select");
	const jobSelect = document.getElementById("contract-job-select");
	let selectedField = managementFields.find(field => String(field.id) === fieldSelect.value);
	let selectedJob = managementJobs.find(job => String(job.id) === jobSelect.value);

	if (changedSelect === "field" && selectedField && selectedJob
			&& String(selectedField.farmId) !== String(selectedJob.farmId)) {
		jobSelect.value = "";
		selectedJob = null;
	}
	if (changedSelect === "job" && selectedField && selectedJob
			&& String(selectedField.farmId) !== String(selectedJob.farmId)) {
		fieldSelect.value = "";
		selectedField = null;
	}

	const availableJobs = managementJobs.filter(job => job.active && job.payType === "CONTRACT"
			&& (!selectedField || String(job.farmId) === String(selectedField.farmId)));
	setSelectOptions("contract-job-select", availableJobs,
		job => `#${job.id} · ${job.name} · farm ${job.farmId}`);

	selectedJob = managementJobs.find(job => String(job.id) === jobSelect.value);
	const availableFields = managementFields.filter(field =>
		!selectedJob || String(field.farmId) === String(selectedJob.farmId));
	setSelectOptions("contract-field-select", availableFields,
		field => `#${field.id} · ${field.name}${field.cropName ? ` · ${field.cropName}` : ""}`, true);
}

function configureWorkLogOvertimeFields() {
	const form = document.getElementById("work-log-form");
	const jobId = form.elements.namedItem("jobId").value;
	const selectedJob = managementJobs.find(job => String(job.id) === jobId);
	const payTypeInput = form.elements.namedItem("payType");
	const rateInput = form.elements.namedItem("ratePerUnit");
	const rateCaption = document.getElementById("work-rate-caption");
	const jobHasRate = selectedJob && Number(selectedJob.ratePerUnit) > 0;
	if (selectedJob) {
		if (!payTypeInput.disabled) {
			manualWorkPayType = payTypeInput.value;
		}
		payTypeInput.value = selectedJob.payType;
		payTypeInput.disabled = true;
		payTypeInput.required = false;
	} else {
		if (payTypeInput.disabled) {
			payTypeInput.disabled = false;
			payTypeInput.value = manualWorkPayType;
		}
		payTypeInput.required = true;
	}
	if (jobHasRate) {
		rateInput.value = String(selectedJob.ratePerUnit);
		rateInput.readOnly = true;
		rateInput.required = false;
		rateInput.dataset.rateSource = "job";
		rateCaption.textContent = "Job rate per unit (applied)";
	} else {
		if (rateInput.dataset.rateSource === "job") {
			const workerId = form.elements.namedItem("workerId").value;
			const selectedWorker = managementWorkers.find(worker => String(worker.id) === workerId);
			rateInput.value = selectedWorker ? String(selectedWorker.defaultRate) : "";
		} else if (!rateInput.value) {
			const workerId = form.elements.namedItem("workerId").value;
			const selectedWorker = managementWorkers.find(worker => String(worker.id) === workerId);
			if (selectedWorker && Number(selectedWorker.defaultRate) > 0) {
				rateInput.value = String(selectedWorker.defaultRate);
			}
		}
		rateInput.readOnly = false;
		rateInput.required = true;
		rateInput.dataset.rateSource = "manual";
		rateCaption.textContent = selectedJob
			? "Rate per unit (job has no rate)"
			: "Rate per unit (no job selected)";
	}
	const payType = selectedJob ? selectedJob.payType : payTypeInput.value;
	const hourly = payType === "HOURLY";
	form.querySelectorAll("[data-manual-overtime]").forEach(label => {
		label.hidden = hourly;
	});
	document.getElementById("hourly-overtime-guidance").hidden = !hourly;
	if (hourly) {
		form.elements.namedItem("overtimeHours").value = "0";
		form.elements.namedItem("overtimeRate").value = "0";
	}
}

function renderDashboardOverview(farms, fields, workers, workLogs, advances, budgets, payouts, cycles) {
	document.getElementById("stat-farms").textContent = farms.length;
	document.getElementById("stat-fields").textContent = fields.length;
	document.getElementById("stat-workers").textContent = workers.length;
	const today = new Date();
	const todayText = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;
	document.getElementById("stat-today-attendance").textContent =
		workLogs.filter(log => log.workDate === todayText).length;
	const outstanding = advances.reduce((total, advance) => total + Number(advance.outstandingBalance || 0), 0);
	document.getElementById("stat-outstanding-advances").textContent = outstanding.toFixed(2);
	const paidWorkLogIds = new Set(payouts.flatMap(payout => payout.workLogIds || []).map(String));
	const unpaidLogs = workLogs.filter(log => !paidWorkLogIds.has(String(log.id)));
	document.getElementById("stat-pending-wages").textContent =
		unpaidLogs.reduce((total, log) => total + Number(log.netPay || 0), 0).toFixed(2);
	const openCycles = cycles.filter(cycle => cycle.status === "OPEN");
	document.getElementById("stat-open-cycles").textContent = openCycles.length;
	const allocated = budgets.reduce((total, budget) => total + Number(budget.allocatedAmount || 0), 0);
	const spent = budgets.reduce((total, budget) => total + Number(budget.spentAmount || 0), 0);
	const utilization = allocated > 0 ? Math.round((spent / allocated) * 100) : 0;
	document.getElementById("stat-budget-utilization").textContent = `${utilization}%`;
	const preview = [...workLogs].sort((a, b) =>
		b.workDate.localeCompare(a.workDate) || Number(b.id) - Number(a.id)).slice(0, 5);
	renderWorkLogs(document.getElementById("dashboard-work-logs"), preview);
	const alerts = [];
	const overdueDate = new Date();
	overdueDate.setDate(overdueDate.getDate() - 7);
	const overdueText = todayStringFromDate(overdueDate);
	const overdueCount = unpaidLogs.filter(log => log.workDate <= overdueText).length;
	if (overdueCount) alerts.push(`${overdueCount} work entries have remained unpaid for at least 7 days.`);
	const overBudgetCount = budgets.filter(budget =>
		Number(budget.spentAmount) > Number(budget.allocatedAmount)).length;
	if (overBudgetCount) alerts.push(`${overBudgetCount} farm budget(s) are over their allocation.`);
	if (openCycles.length) alerts.push(`${openCycles.length} pay cycle(s) are open and need review or closure.`);
	document.getElementById("system-alerts").textContent = alerts.length
		? alerts.join(" ")
		: "No overdue payments or budget alerts.";
}

function todayStringFromDate(date) {
	return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
}

function renderFilteredWorkLogs() {
	const values = formValues(document.getElementById("work-log-filter-form"));
	const filtered = managementWorkLogs.filter(log =>
		(!values.workDate || log.workDate === values.workDate)
		&& (!values.workerId || String(log.workerId) === values.workerId)
		&& (!values.fieldId || String(log.fieldId) === values.fieldId)
		&& (!values.jobId || String(log.jobId) === values.jobId));
	renderWorkLogs(document.getElementById("work-logs-list"), filtered);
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
	const hasSession = Boolean(session?.token);
	document.body.classList.toggle("auth-page", !hasSession);
	document.body.classList.toggle("dashboard-page", hasSession);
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
		setOwnerActions(session.user.role === "OWNER");
		setDateDefaults();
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
		document.body.classList.remove("dashboard-page");
		document.body.classList.add("auth-page");
		document.getElementById("authentication").hidden = false;
		document.getElementById("dashboard").hidden = true;
		showMessage(error.message);
	}
}

function renderAdvances(advances) {
	const isOwner = session.user.role === "OWNER";
	renderActionList(document.getElementById("advances-list"), advances,
		advance => `#${advance.id} · Worker ${advance.workerId} · ${advance.amount} · ${advance.status} · outstanding ${advance.outstandingBalance}${advance.decisionNote ? ` · ${advance.decisionNote}` : ""}`,
		(advance, item) => {
			if (!isOwner || advance.status !== "PENDING") return;
			addActionButton(item, "Approve", async () => {
				await request(`/api/advances/${advance.id}/decision`, {
					method: "PATCH", body: JSON.stringify({ approved: true, note: null })
				});
				await loadManagementData();
			});
			addActionButton(item, "Reject", async () => {
				const note = prompt("Reason for rejection", "");
				if (note == null) return;
				await request(`/api/advances/${advance.id}/decision`, {
					method: "PATCH", body: JSON.stringify({ approved: false, note })
				});
				await loadManagementData();
			});
		});
}

function renderPayouts(payouts) {
	renderActionList(document.getElementById("payouts-list"), payouts,
		payout => `Receipt ${payout.receiptCode} · Worker ${payout.workerId} · ${payout.paymentMode} · paid ${payout.netPaid} on ${payout.paidDate}`,
		(payout, item) => addActionButton(item, "Print receipt", () => printTextDocument(
			`KisanKhata receipt ${payout.receiptCode}`,
			[
				`Receipt: ${payout.receiptCode}`,
				`Worker: ${payout.workerId}`,
				`Period: ${payout.periodStart} to ${payout.periodEnd}`,
				`Gross pay: ${payout.grossPay}`,
				`Work-log deductions: ${payout.workLogDeductions}`,
				`Advance recovery: ${payout.advanceRecovery}`,
				`Paid: ${payout.netPaid}`,
				`Payment mode: ${payout.paymentMode}`,
				`Paid date: ${payout.paidDate}`
			].join("\n")
		)));
}

function printTextDocument(title, text) {
	const printWindow = window.open("", "_blank");
	if (!printWindow) throw new Error("Allow pop-ups to print this document.");
	printWindow.document.title = title;
	const heading = printWindow.document.createElement("h1");
	heading.textContent = title;
	const content = printWindow.document.createElement("pre");
	content.textContent = text;
	printWindow.document.body.replaceChildren(heading, content);
	printWindow.focus();
	printWindow.print();
}

function workerStatementText(statement) {
	return [
		`Worker: ${statement.workerName} (#${statement.workerId})`,
		`Period: ${statement.periodStart} to ${statement.periodEnd}`,
		`Work entries: ${statement.workLogCount}`,
		`Gross pay: ${statement.grossPay}`,
		`Deductions: ${statement.deductions}`,
		`Net wages: ${statement.netWages}`,
		`Paid: ${statement.paidAmount}`,
		`Pending: ${statement.pendingAmount}`,
		`Outstanding advances: ${statement.outstandingAdvances}`,
		"",
		"Work details:",
		...statement.workLogs.map(log =>
			`${log.workDate} · ${log.jobName || "No job"} · ${log.fieldName || "No field"} · ` +
			`${log.payType} ${log.quantity} × ${log.ratePerUnit} · gross ${log.grossPay} · net ${log.netPay}`)
	].join("\n");
}

function renderWageRules(rules) {
	const container = document.getElementById("wage-rules-list");
	renderActionList(container, rules,
		rule => `${rule.payType} · current minimum ${rule.minimumRate}`,
		(rule, item) => {
			if (session.user.role !== "OWNER") return;
			const input = document.createElement("input");
			input.type = "number";
			input.min = "0";
			input.step = "0.01";
			input.value = rule.minimumRate;
			input.setAttribute("aria-label", `Minimum rate for ${rule.payType}`);
			item.append(input);
			addActionButton(item, "Save", async () => {
				await request("/api/wage-rules", {
					method: "PUT",
					body: JSON.stringify({ payType: rule.payType, minimumRate: Number(input.value) })
				});
				await loadManagementData();
			});
		});
}

function renderAccounts(accounts) {
	renderActionList(document.getElementById("accounts-list"), accounts,
		account => `#${account.id} · ${account.username} · ${account.role}${account.workerId ? ` · worker ${account.workerId}` : ""}${account.active ? "" : " · inactive"}`,
		(account, item) => {
			if (!account.active) return;
			addActionButton(item, "Edit credentials", async () => {
				const username = prompt("Username", account.username);
				if (username == null) return;
				const password = prompt("New password (at least 12 characters)", "");
				if (password == null) return;
				await request(`/api/auth/users/${account.id}`, {
					method: "PUT",
					body: JSON.stringify({ username, password })
				});
				await loadManagementData();
			});
			addActionButton(item, "Deactivate", async () => {
				if (!confirm(`Deactivate ${account.username}?`)) return;
				await request(`/api/auth/users/${account.id}/deactivate`, { method: "PATCH" });
				await loadManagementData();
			});
		});
}

async function renderPayCycles(cycles) {
	const container = document.getElementById("pay-cycles-list");
	container.replaceChildren();
	if (!cycles.length) {
		container.textContent = "No pay cycles yet.";
		return;
	}
	for (const cycle of cycles) {
		const section = document.createElement("section");
		section.className = "cycle-card";
		const heading = document.createElement("h3");
		heading.textContent = `${cycle.name} · ${cycle.type} · ${cycle.periodStart} to ${cycle.periodEnd} · ${cycle.status}`;
		section.append(heading);
		try {
			const summary = await request(`/api/pay-cycles/${cycle.id}/summary`);
			const total = document.createElement("p");
			total.textContent = `${summary.unpaidWorkLogCount} unpaid work entries`;
			const tableContainer = document.createElement("div");
			section.append(total, tableContainer);
			const rows = summary.workers.map(worker => ({
				...worker,
				paymentMode: "CASH"
			}));
			renderTable(tableContainer, [
				{ label: "Worker", value: row => `${row.workerName} (#${row.workerId})` },
				{ label: "Entries", value: row => row.workLogCount },
				{ label: "Gross", value: row => row.grossPay },
				{ label: "Deductions", value: row => row.deductions },
				{ label: "Net", value: row => row.netPay }
			], rows, cycle.status === "OPEN" && session.user.role === "OWNER"
				? (row, cell) => {
					const mode = document.createElement("select");
					for (const value of ["CASH", "UPI", "BANK"]) {
						const option = document.createElement("option");
						option.value = value;
						option.textContent = value;
						mode.append(option);
					}
					const actions = document.createElement("div");
					actions.className = "payout-actions";
					actions.append(mode);
					addActionButton(actions, "Pay", async () => {
						await request(`/api/payouts/cycles/${cycle.id}`, {
							method: "POST",
							body: JSON.stringify({ workerId: row.workerId, paymentMode: mode.value })
						});
						await loadManagementData();
					});
					cell.append(actions);
				}
				: null);
			if (cycle.status === "OPEN" && session.user.role === "OWNER") {
				addActionButton(section, "Close cycle", async () => {
					if (!confirm(`Close ${cycle.name}?`)) return;
					await request(`/api/pay-cycles/${cycle.id}/close`, { method: "PATCH" });
					await loadManagementData();
				});
			}
		} catch (error) {
			const message = document.createElement("p");
			message.textContent = error.message;
			section.append(message);
		}
		container.append(section);
	}
}

async function loadManagementData() {
	const [farms, fields, jobs, workers, advances, payouts, budgets, cycles, wageRules] = await Promise.all([
		request("/api/farms"),
		request("/api/fields"),
		request("/api/jobs"),
		request("/api/workers"),
		request("/api/advances"),
		request("/api/payouts"),
		request("/api/budgets"),
		request("/api/pay-cycles"),
		request("/api/wage-rules")
	]);

	renderActionList(document.getElementById("farms-list"), farms,
		farm => `#${farm.id} · ${farm.name}${farm.location ? ` · ${farm.location}` : ""}`,
		(farm, item) => {
			if (session.user.role !== "OWNER") return;
			addActionButton(item, "Edit", async () => {
				const name = prompt("Farm name", farm.name);
				if (name == null) return;
				const location = prompt("Location", farm.location || "");
				if (location == null) return;
				await request(`/api/farms/${farm.id}`, {
					method: "PUT", body: JSON.stringify({ name, location })
				});
				await loadManagementData();
			});
		});
	renderActionList(document.getElementById("fields-list"), fields,
		field => `#${field.id} · ${field.name} · farm ${field.farmId} · ${field.areaAcres} acres${field.cropName ? ` · ${field.cropName}` : ""}`,
		(field, item) => {
			if (session.user.role !== "OWNER") return;
			addActionButton(item, "Edit", async () => {
				const name = prompt("Field name", field.name);
				if (name == null) return;
				const areaAcres = prompt("Area in acres", field.areaAcres);
				if (areaAcres == null) return;
				const cropName = prompt("Crop", field.cropName || "");
				if (cropName == null) return;
				await request(`/api/fields/${field.id}`, {
					method: "PUT",
					body: JSON.stringify({ farmId: field.farmId, name, areaAcres: Number(areaAcres), cropName })
				});
				await loadManagementData();
			});
		});
	renderActionList(document.getElementById("jobs-list"), jobs,
		job => `#${job.id} · ${job.name} · ${job.payType} ${job.ratePerUnit} · farm ${job.farmId}${job.active ? "" : " · inactive"}`,
		(job, item) => {
			if (session.user.role !== "OWNER" || !job.active) return;
			addActionButton(item, "Edit", async () => {
				const name = prompt("Job name", job.name);
				if (name == null) return;
				const description = prompt("Description", job.description || "");
				if (description == null) return;
				const rate = prompt("Rate per unit", job.ratePerUnit);
				if (rate == null) return;
				const payType = prompt("Pay type (DAILY, HOURLY, PIECE_RATE, CONTRACT)", job.payType);
				if (payType == null) return;
				const hazardousValue = prompt("Hazardous work? (true/false)", job.hazardous);
				if (hazardousValue == null) return;
				const hazardAllowance = prompt("Hazard allowance", job.hazardAllowance);
				if (hazardAllowance == null) return;
				await request(`/api/jobs/${job.id}`, {
					method: "PUT",
					body: JSON.stringify({ farmId: job.farmId, name, description, payType: payType.toUpperCase(),
						ratePerUnit: Number(rate), hazardous: hazardousValue.toLowerCase() === "true",
						hazardAllowance: Number(hazardAllowance) })
				});
				await loadManagementData();
			});
			addActionButton(item, "Deactivate", async () => {
				if (!confirm(`Deactivate ${job.name}?`)) return;
				await request(`/api/jobs/${job.id}/deactivate`, { method: "PATCH" });
				await loadManagementData();
			});
		});
	renderActionList(document.getElementById("workers-list"), workers,
		worker => `#${worker.id} · ${worker.fullName} · ${worker.phone} · ${worker.defaultPayType} ${worker.defaultRate} · advance limit ${worker.advanceLimit == null ? "not set" : worker.advanceLimit}${worker.active ? "" : " · inactive"}`,
		(worker, item) => {
			if (session.user.role !== "OWNER" || !worker.active) return;
			addActionButton(item, "Edit", async () => {
				const fullName = prompt("Worker name", worker.fullName);
				if (fullName == null) return;
				const phone = prompt("Phone", worker.phone);
				if (phone == null) return;
				const village = prompt("Village", worker.village || "");
				if (village == null) return;
				const joiningDate = prompt("Joining date (YYYY-MM-DD)", worker.joiningDate || "");
				if (joiningDate == null) return;
				const defaultPayType = prompt("Default pay type (DAILY, HOURLY, PIECE_RATE, CONTRACT)", worker.defaultPayType);
				if (defaultPayType == null) return;
				const rate = prompt("Default rate", worker.defaultRate);
				if (rate == null) return;
				const advanceLimit = prompt("Maximum outstanding advances", worker.advanceLimit ?? "");
				if (advanceLimit == null) return;
				await request(`/api/workers/${worker.id}`, {
					method: "PUT",
					body: JSON.stringify({ fullName, phone, village, joiningDate: joiningDate || null,
						defaultPayType: defaultPayType.toUpperCase(), defaultRate: Number(rate),
						advanceLimit: numberOrNull(advanceLimit) })
				});
				await loadManagementData();
			});
			addActionButton(item, "Deactivate", async () => {
				if (!confirm(`Deactivate ${worker.fullName}?`)) return;
				await request(`/api/workers/${worker.id}/deactivate`, { method: "PATCH" });
				await loadManagementData();
			});
		});
	renderAdvances(advances);
	renderPayouts(payouts);
	renderWageRules(wageRules);
	renderActionList(document.getElementById("budgets-list"), budgets,
		budget => `Farm ${budget.farmId} · ${budget.periodStart} to ${budget.periodEnd} · spent ${budget.spentAmount} / ${budget.allocatedAmount} · ${budget.status}`,
		(budget, item) => {
			if (session.user.role !== "OWNER") return;
			addActionButton(item, "Edit allocation", async () => {
				const allocatedAmount = prompt("Allocated budget amount", budget.allocatedAmount);
				if (allocatedAmount == null) return;
				await request(`/api/budgets/${budget.id}`, {
					method: "PUT",
					body: JSON.stringify({ allocatedAmount: Number(allocatedAmount) })
				});
				await loadManagementData();
			});
		});
	populateManagementSelects(farms, fields, jobs, workers);
	await renderPayCycles(cycles);

	const logs = await request("/api/work-logs");
	managementWorkLogs = logs;
	renderFilteredWorkLogs();
	renderDashboardOverview(farms, fields, workers, logs, advances, budgets, payouts, cycles);
	if (session.user.role === "OWNER") {
		const [audit, accounts] = await Promise.all([
			request("/api/audit-logs"),
			request("/api/auth/users")
		]);
		renderTable(document.getElementById("audit-list"), [
			{ label: "When", value: row => row.occurredAt },
			{ label: "Actor", value: row => `${row.actorUsername} (${row.actorRole})` },
			{ label: "Action", value: row => `${row.httpMethod} ${row.requestPath}` },
			{ label: "Status", value: row => row.responseStatus }
		], audit);
		renderAccounts(accounts);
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
	advance => `Advance ${advance.amount} · ${advance.status} · outstanding ${advance.outstandingBalance} · ${advance.grantedDate}`);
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
	], workLogs, container.id === "work-logs-list" && session?.user?.role !== "WORKER"
		? (row, cell) => {
			addActionButton(cell, "Edit", async () => editWorkLog(row));
			addActionButton(cell, "Cancel", async () => {
				if (!confirm("Cancel this work entry?")) return;
				await request(`/api/work-logs/${row.id}`, { method: "DELETE" });
				await loadManagementData();
			});
		}
		: null);
}

async function editWorkLog(row) {
	const promptValue = (label, current) => prompt(label, current == null ? "" : current);
	const workDate = promptValue("Work date (YYYY-MM-DD)", row.workDate);
	if (workDate == null) return;
	const fieldId = promptValue("Field ID (leave blank for none)", row.fieldId);
	if (fieldId == null) return;
	const jobId = promptValue("Job ID (leave blank for none)", row.jobId);
	if (jobId == null) return;
	const payType = promptValue("Pay type (DAILY, HOURLY, PIECE_RATE, CONTRACT)", row.payType);
	if (payType == null) return;
	const selectedJob = managementJobs.find(job => String(job.id) === String(jobId));
	const actualPayType = selectedJob ? selectedJob.payType
		: jobId && String(jobId) === String(row.jobId) ? row.payType : payType.toUpperCase();
	const quantity = promptValue("Quantity", row.quantity);
	if (quantity == null) return;
	const ratePerUnit = promptValue("Rate per unit", row.ratePerUnit);
	if (ratePerUnit == null) return;
	let overtimeHours = "0";
	let overtimeRate = "0";
	if (actualPayType !== "HOURLY") {
		overtimeHours = promptValue("Overtime hours", row.overtimeHours);
		if (overtimeHours == null) return;
		overtimeRate = promptValue("Overtime rate", row.overtimeRate);
		if (overtimeRate == null) return;
	}
	const allowance = promptValue("Allowance", row.allowance);
	if (allowance == null) return;
	const deduction = promptValue("Deduction", row.deduction);
	if (deduction == null) return;
	const deductionReason = promptValue("Deduction reason", row.deductionReason);
	if (deductionReason == null) return;
	const notes = promptValue("Notes", row.notes);
	if (notes == null) return;
	await request(`/api/work-logs/${row.id}`, {
		method: "PUT",
		body: JSON.stringify({
			workerId: row.workerId,
			fieldId: numberOrNull(fieldId),
			jobId: numberOrNull(jobId),
			workDate,
			payType: payType.toUpperCase(),
			quantity: Number(quantity),
			ratePerUnit: Number(ratePerUnit),
			overtimeHours: Number(overtimeHours),
			overtimeRate: Number(overtimeRate),
			allowance: Number(allowance),
			deduction: Number(deduction),
			deductionReason: deductionReason || null,
			notes: notes || null
		})
	});
	await loadManagementData();
}

function bindForm(id, createRequest, onSuccess) {
	const form = document.getElementById(id);
	form.addEventListener("submit", async event => {
		event.preventDefault();
		clearMessage();
		try {
			await createRequest(formValues(form));
			form.reset();
			setDateDefaults(form);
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

bindForm("contract-form", values => request("/api/work-logs/contracts", {
		method: "POST",
		body: JSON.stringify({
			workerIds: [...document.getElementById("contract-worker-select").selectedOptions]
				.map(option => Number(option.value)),
			fieldId: numberOrNull(values.fieldId),
			jobId: Number(values.jobId),
			workDate: values.workDate,
			totalAmount: Number(values.totalAmount),
			notes: values.notes || null
		})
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
		description: values.description || null,
		payType: values.payType,
		ratePerUnit: Number(values.ratePerUnit),
		hazardous: document.querySelector("#job-form input[name='hazardous']").checked,
		hazardAllowance: Number(values.hazardAllowance)
	})
}), loadManagementData);

bindForm("worker-form", values => request("/api/workers", {
	method: "POST",
	body: JSON.stringify({
		fullName: values.fullName,
		phone: values.phone,
		village: values.village || null,
		joiningDate: values.joiningDate || null,
		defaultPayType: values.defaultPayType,
		defaultRate: Number(values.defaultRate),
		advanceLimit: numberOrNull(values.advanceLimit)
	})
}), loadManagementData);

const accountRole = document.querySelector("#account-form select[name='role']");
const accountWorkerLabel = document.getElementById("account-worker-label");

function updateAccountWorkerField() {
	const isWorker = accountRole.value === "WORKER";
	accountWorkerLabel.hidden = !isWorker;
	const workerInput = accountWorkerLabel.querySelector("select");
	workerInput.required = isWorker;
	if (!isWorker) {
		workerInput.value = "";
	}
}

accountRole.addEventListener("change", updateAccountWorkerField);
updateAccountWorkerField();

const workLogFilterForm = document.getElementById("work-log-filter-form");
workLogFilterForm.addEventListener("input", renderFilteredWorkLogs);
workLogFilterForm.addEventListener("change", renderFilteredWorkLogs);
workLogFilterForm.addEventListener("reset", () => {
	setTimeout(renderFilteredWorkLogs, 0);
});

bindForm("account-form", values => request("/api/auth/users", {
	method: "POST",
	body: JSON.stringify({
		username: values.username,
		password: values.password,
		role: values.role,
		workerId: values.role === "WORKER" ? Number(values.workerId) : null
	})
}), loadManagementData);

const workLogForm = document.getElementById("work-log-form");
workLogForm.elements.namedItem("payType").addEventListener("change", event => {
	manualWorkPayType = event.currentTarget.value;
	configureWorkLogOvertimeFields();
});
workLogForm.elements.namedItem("jobId").addEventListener("change", () => {
	synchronizeWorkLogFarmSelection("job");
	configureWorkLogOvertimeFields();
});
workLogForm.elements.namedItem("fieldId").addEventListener("change", () => {
	synchronizeWorkLogFarmSelection("field");
	configureWorkLogOvertimeFields();
});
workLogForm.elements.namedItem("workerId").addEventListener("change", configureWorkLogOvertimeFields);
configureWorkLogOvertimeFields();

const contractJobSelect = document.getElementById("contract-job-select");
const contractFieldSelect = document.getElementById("contract-field-select");
contractJobSelect.addEventListener("change", () => synchronizeContractFarmSelection("job"));
contractFieldSelect.addEventListener("change", () => synchronizeContractFarmSelection("field"));

bindForm("work-log-form", values => request("/api/work-logs", {
	method: "POST",
	body: JSON.stringify({
		workerId: Number(values.workerId),
		fieldId: numberOrNull(values.fieldId),
		jobId: numberOrNull(values.jobId),
		workDate: values.workDate,
		payType: managementJobs.find(job => String(job.id) === String(values.jobId))?.payType || values.payType,
		quantity: Number(values.quantity),
		ratePerUnit: Number(values.ratePerUnit),
		overtimeHours: Number(values.overtimeHours),
		overtimeRate: Number(values.overtimeRate),
		allowance: Number(values.allowance),
		deduction: Number(values.deduction),
		notes: values.notes || null,
		deductionReason: values.deductionReason || null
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

bindForm("pay-cycle-form", values => request("/api/pay-cycles", {
	method: "POST",
	body: JSON.stringify({
		name: values.name,
		type: values.type,
		periodStart: values.periodStart,
		periodEnd: values.periodEnd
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

document.getElementById("cost-report-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const values = formValues(event.currentTarget);
	const params = new URLSearchParams({
		dimension: values.dimension,
		periodStart: values.periodStart,
		periodEnd: values.periodEnd
	});
	try {
		const report = await request(`/api/reports/costs?${params}`);
		renderTable(document.getElementById("cost-report-result"), [
			{ label: values.dimension, value: row => row.name },
			{ label: "Work logs", value: row => row.workLogCount },
			{ label: "Gross cost", value: row => row.grossPay },
			{ label: "Deductions", value: row => row.deductions },
			{ label: "Net", value: row => row.netPay }
		], report.rows);
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("productivity-report-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const values = formValues(event.currentTarget);
	const params = new URLSearchParams({
		dimension: values.dimension,
		periodStart: values.periodStart,
		periodEnd: values.periodEnd
	});
	try {
		const report = await request(`/api/reports/productivity?${params}`);
		renderTable(document.getElementById("productivity-report-result"), [
			{ label: values.dimension, value: row => row.name },
			{ label: "Work logs", value: row => row.workLogCount },
			{ label: "Workers", value: row => row.workerCount },
			{ label: "Daily days", value: row => row.dailyWorkDays },
			{ label: "Hourly hours", value: row => row.hourlyHours },
			{ label: "Piece-rate units", value: row => row.pieceRateUnits },
			{ label: "Contract tasks", value: row => row.contractTasks }
		], report.rows);
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("statement-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const values = formValues(event.currentTarget);
	const params = new URLSearchParams({
		workerId: values.workerId,
		periodStart: values.periodStart,
		periodEnd: values.periodEnd
	});
	try {
		const statement = await request(`/api/reports/worker-statement?${params}`);
		const output = document.getElementById("statement-result");
		output.replaceChildren();
		const heading = document.createElement("p");
		heading.textContent = `${statement.workerName} · ${statement.periodStart} to ${statement.periodEnd} · Gross ${statement.grossPay} · Deductions ${statement.deductions} · Net wages ${statement.netWages} · Paid wages ${statement.paidAmount} · Unpaid wages ${statement.pendingAmount} · Outstanding advances ${statement.outstandingAdvances}`;
		const printButton = document.createElement("button");
		printButton.type = "button";
		printButton.textContent = "Print statement";
		printButton.addEventListener("click", () => printTextDocument(
			`Wage statement · ${statement.workerName}`,
			workerStatementText(statement)
		));
		output.append(heading, printButton);
		const tableContainer = document.createElement("div");
		output.append(tableContainer);
		renderTable(tableContainer, [
			{ label: "Date", value: row => row.workDate },
			{ label: "Job", value: row => row.jobName || "—" },
			{ label: "Field", value: row => row.fieldName || "—" },
			{ label: "Gross", value: row => row.grossPay },
			{ label: "Net", value: row => row.netPay }
		], statement.workLogs);
	} catch (error) {
		showMessage(error.message);
	}
});

document.getElementById("worker-advance-form").addEventListener("submit", async event => {
	event.preventDefault();
	clearMessage();
	const form = event.currentTarget;
	const values = formValues(form);
	try {
		await request("/api/advances", {
			method: "POST",
			body: JSON.stringify({
				workerId: session.user.workerId,
				grantedDate: values.grantedDate,
				amount: Number(values.amount),
				notes: values.notes || null
			})
		});
		form.reset();
		setDateDefaults(form);
		await loadWorkerData(session.user.workerId);
	} catch (error) {
		showMessage(error.message);
	}
});

const payCycleForm = document.getElementById("pay-cycle-form");
const payCycleTypeSelect = payCycleForm.querySelector("select[name='type']");
const payCycleStartInput = payCycleForm.querySelector("input[name='periodStart']");
const payCycleEndInput = payCycleForm.querySelector("input[name='periodEnd']");
function updateCycleEndDate() {
	if (!payCycleStartInput.value) return;
	const endDate = new Date(`${payCycleStartInput.value}T00:00:00`);
	if (payCycleTypeSelect.value === "WEEKLY") {
		endDate.setDate(endDate.getDate() + 6);
	} else if (payCycleTypeSelect.value !== "DAILY") {
		return;
	}
	payCycleEndInput.value = `${endDate.getFullYear()}-${String(endDate.getMonth() + 1).padStart(2, "0")}-${String(endDate.getDate()).padStart(2, "0")}`;
}
payCycleTypeSelect.addEventListener("change", updateCycleEndDate);
payCycleStartInput.addEventListener("change", updateCycleEndDate);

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
refreshBootstrapStatus();
showSession();
