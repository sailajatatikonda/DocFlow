
// ===============================
// SWITCH TO LOGIN FORM
// ===============================

function showLogin() {
    document.getElementById("loginForm").style.display = "block";
    document.getElementById("registerForm").style.display = "none";
    document.getElementById("loginTab").classList.add("active");
    document.getElementById("registerTab").classList.remove("active");
    document.getElementById("message").textContent = "";
}

// ===============================
// SWITCH TO REGISTRATION FORM
// ===============================

function showRegister() {
    document.getElementById("loginForm").style.display = "none";
    document.getElementById("registerForm").style.display = "block";
    document.getElementById("registerTab").classList.add("active");
    document.getElementById("loginTab").classList.remove("active");
    document.getElementById("message").textContent = "";
}

// ===============================
// USER REGISTRATION
// ===============================

document.getElementById("registerForm")?.addEventListener("submit", async function(event) {
    event.preventDefault();

    const fullName = document.getElementById("fullName").value;
    const email = document.getElementById("registerEmail").value;
    const password = document.getElementById("registerPassword").value;
    const message = document.getElementById("message");

    try {
        const response = await fetch("/api/users/register", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({fullName, email, password})
        });

        const result = await response.text();

        if (response.ok) {
            message.style.color = "green";
            message.textContent = result;
            document.getElementById("registerForm").reset();
        } else {
            message.style.color = "red";
            message.textContent = result;
        }

    } catch (error) {
        message.style.color = "red";
        message.textContent = "Unable to connect to server. Please try again.";
        console.error("Registration error:", error);
    }
});

// ===============================
// USER LOGIN
// ===============================


 // ===============================
 // USER LOGIN
 // ===============================

document.getElementById("loginForm")?.addEventListener("submit", async function(event) {
    event.preventDefault();

    const email = document.getElementById("loginEmail").value;
    const password = document.getElementById("loginPassword").value;
    const message = document.getElementById("message");

    try {
        const response = await fetch("/api/users/login", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            credentials: "same-origin",
            body: JSON.stringify({email, password})
        });

        const result = response.ok
            ? await response.json()
            : await response.text();

        if (response.ok) {
            message.style.color = "green";
            message.textContent = result.message;

            document.getElementById("loginForm").reset();

            setTimeout(function() {

                if (result.role === "REVIEWER") {
                    window.location.href = "/reviewer.html";
                } else {
                    window.location.href = "/dashboard.html";
                }

            }, 500);

        } else {
            message.style.color = "red";
            message.textContent = result;
        }

    } catch (error) {
        message.style.color = "red";
        message.textContent = "Unable to connect to server. Please try again.";
        console.error("Login error:", error);
    }
});




// ===============================
// DOCUMENT UPLOAD
// ===============================

document.getElementById("uploadForm")?.addEventListener("submit", async function(event) {
    event.preventDefault();

    const title = document.getElementById("documentTitle").value;
    const category = document.getElementById("documentCategory").value;
    const email = document.getElementById("uploadEmail").value.trim();
    const file = document.getElementById("documentFile").files[0];

    const message = document.getElementById("uploadMessage");
    const uploadButton = document.getElementById("uploadButton");

    if (!email) {
        message.style.color = "red";
        message.textContent = "Please enter your registered email.";
        return;
    }

    if (!file) {
        message.style.color = "red";
        message.textContent = "Please select a document.";
        return;
    }

    const formData = new FormData();
    formData.append("title", title);
    formData.append("category", category);
    formData.append("email", email);
    formData.append("file", file);

    try {
        uploadButton.disabled = true;
        message.style.color = "#2563eb";
        message.textContent = "Uploading document...";

        const response = await fetch("/api/documents/upload", {
            method: "POST",
            credentials: "same-origin",
            body: formData
        });

        const result = await response.text();

        if (response.ok) {
            message.style.color = "green";
            message.textContent = result;

            await loadUserDocuments(email);
            document.getElementById("uploadForm").reset();

        } else {
            message.style.color = "red";
            message.textContent = result;
        }

    } catch (error) {
        message.style.color = "red";
        message.textContent = "Unable to connect to server. Please try again.";
        console.error("Upload error:", error);

    } finally {
        uploadButton.disabled = false;
    }
});

// ===============================
// DISPLAY USER DOCUMENTS
// ===============================

async function loadUserDocuments(email) {
    if (!email) return;

    try {
        const response = await fetch(
            `/api/documents/user/${encodeURIComponent(email)}`,
            {
                credentials: "same-origin"
            }
        );

        if (!response.ok) {
            throw new Error("Unable to load documents");
        }

        const documents = await response.json();
        const table = document.getElementById("documentTable");

        if (!table) return;

        table.innerHTML = "";

        let pending = 0;
        let approved = 0;
        let rejected = 0;
        let correction = 0;

        if (documents.length === 0) {
            table.innerHTML =
                '<tr><td colspan="6">No documents uploaded yet.</td></tr>';
        }

        documents.forEach(doc => {

            if (doc.status === "PENDING") {
                pending++;
            } else if (doc.status === "APPROVED") {
                approved++;
            } else if (doc.status === "REJECTED") {
                rejected++;
            } else if (doc.status === "CORRECTION_REQUIRED") {
                correction++;
            }

            const row = document.createElement("tr");

            const titleCell = document.createElement("td");
            titleCell.textContent = doc.title;

            const categoryCell = document.createElement("td");
            categoryCell.textContent = doc.category;

            const dateCell = document.createElement("td");
            dateCell.textContent =
                new Date(doc.uploadedAt).toLocaleDateString();

            const statusCell = document.createElement("td");
            statusCell.textContent = doc.status;

            const remarksCell = document.createElement("td");
            remarksCell.textContent = doc.remarks || "—";

            const actionCell = document.createElement("td");

            if (doc.status === "CORRECTION_REQUIRED") {

                const resubmitButton = document.createElement("button");
                resubmitButton.textContent = "Resubmit";

                resubmitButton.addEventListener("click", function() {
                    resubmitDocument(doc);
                });

                actionCell.appendChild(resubmitButton);

            } else {
                actionCell.textContent = "—";
            }

            row.appendChild(titleCell);
            row.appendChild(categoryCell);
            row.appendChild(dateCell);
            row.appendChild(statusCell);
            row.appendChild(remarksCell);
            row.appendChild(actionCell);

            table.appendChild(row);
        });

        document.getElementById("totalDocuments").textContent =
            documents.length;

        document.getElementById("pendingDocuments").textContent = pending;
        document.getElementById("approvedDocuments").textContent = approved;
        document.getElementById("rejectedDocuments").textContent = rejected;
        document.getElementById("correctionDocuments").textContent = correction;

    } catch (error) {
        console.error("Document loading error:", error);
    }
}

// ===============================
// RESUBMIT CORRECTED DOCUMENT
// ===============================

function resubmitDocument(doc) {

    const email = document.getElementById("uploadEmail").value.trim();
    const message = document.getElementById("uploadMessage");

    if (!email) {
        message.style.color = "red";
        message.textContent = "Enter your registered email first.";
        return;
    }

    const fileInput = document.createElement("input");
    fileInput.type = "file";
    fileInput.accept = ".pdf,.jpg,.jpeg,.png";

    fileInput.addEventListener("change", async function() {

        const file = fileInput.files[0];

        if (!file) return;

        const formData = new FormData();

        formData.append("title", doc.title);
        formData.append("category", doc.category);
        formData.append("email", email);
        formData.append("file", file);

        try {
            message.style.color = "#2563eb";
            message.textContent = "Resubmitting corrected document...";

            const response = await fetch(
                `/api/documents/${doc.id}/resubmit`,
                {
                    method: "PUT",
                    credentials: "same-origin",
                    body: formData
                }
            );

            const result = await response.text();

            if (response.ok) {
                message.style.color = "green";
                message.textContent = result;

                await loadUserDocuments(email);

            } else {
                message.style.color = "red";
                message.textContent = result;
            }

        } catch (error) {
            message.style.color = "red";
            message.textContent = "Unable to resubmit document. Please try again.";
            console.error("Resubmission error:", error);
        }
    });

    fileInput.click();
}

// ===============================
// LOAD DOCUMENTS WHEN EMAIL CHANGES
// ===============================

document.addEventListener("DOMContentLoaded", function() {

    const emailInput = document.getElementById("uploadEmail");

    if (emailInput) {
        emailInput.addEventListener("change", function() {
            loadUserDocuments(emailInput.value.trim());
        });
    }
});

// ===============================
// USER LOGOUT
// ===============================

document.getElementById("logoutButton")?.addEventListener("click", async function() {

    try {
        const response = await fetch("/api/users/logout", {
            method: "POST",
            credentials: "same-origin"
        });

        const result = await response.text();

        if (response.ok) {
            alert("Logout successful!");
            window.location.href = "/";
        } else {
            alert("Logout failed: " + result);
        }

    } catch (error) {
        alert("Unable to logout. Please try again.");
        console.error("Logout error:", error);
    }
});
