
 // ===============================
// LOAD ALL SUBMITTED DOCUMENTS
// ===============================

async function loadReviewerDocuments() {

    const table = document.getElementById("reviewDocumentTable");
    const message = document.getElementById("reviewMessage");

    try {

        const response = await fetch("/api/reviewer/documents");

        if (!response.ok) {
            throw new Error("Unable to load documents");
        }

        const documents = await response.json();

        table.innerHTML = "";

        let pending = 0;
        let approved = 0;
        let rejected = 0;
        let correction = 0;

        if (documents.length === 0) {
            table.innerHTML =
                '<tr><td colspan="7">No documents submitted yet.</td></tr>';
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

            const idCell = document.createElement("td");
            idCell.textContent = doc.id;

            const titleCell = document.createElement("td");
            titleCell.textContent = doc.title;

            const categoryCell = document.createElement("td");
            categoryCell.textContent = doc.category;

            const fileCell = document.createElement("td");
            fileCell.textContent = doc.fileName;

            const statusCell = document.createElement("td");
            statusCell.textContent = doc.status;

            const remarksCell = document.createElement("td");
            remarksCell.textContent = doc.remarks || "—";

            const actionCell = document.createElement("td");

            // View Document Button
            const viewButton = document.createElement("button");
            viewButton.textContent = "View";
            viewButton.className = "submit-btn";

            viewButton.addEventListener("click", function() {
                window.open(`/api/documents/${doc.id}/view`, "_blank");
            });

            actionCell.appendChild(viewButton);

            // Actions for Pending Documents
            if (doc.status === "PENDING") {

                // Approve Button
                const approveButton = document.createElement("button");
                approveButton.textContent = "Approve";
                approveButton.className = "submit-btn";
                approveButton.style.marginTop = "5px";

                approveButton.addEventListener("click", function() {
                    approveDocument(doc.id);
                });

                // Reject Button
                const rejectButton = document.createElement("button");
                rejectButton.textContent = "Reject";
                rejectButton.className = "submit-btn";
                rejectButton.style.backgroundColor = "#dc2626";
                rejectButton.style.marginTop = "5px";

                rejectButton.addEventListener("click", function() {
                    rejectDocument(doc.id);
                });

                // Request Correction Button
                const correctionButton = document.createElement("button");
                correctionButton.textContent = "Request Correction";
                correctionButton.className = "submit-btn";
                correctionButton.style.backgroundColor = "#d97706";
                correctionButton.style.marginTop = "5px";

                correctionButton.addEventListener("click", function() {
                    requestCorrection(doc.id);
                });

                actionCell.appendChild(approveButton);
                actionCell.appendChild(rejectButton);
                actionCell.appendChild(correctionButton);

            } else {

                const reviewedText = document.createElement("div");
                reviewedText.textContent = "Reviewed";
                reviewedText.style.marginTop = "5px";

                actionCell.appendChild(reviewedText);
            }

            row.appendChild(idCell);
            row.appendChild(titleCell);
            row.appendChild(categoryCell);
            row.appendChild(fileCell);
            row.appendChild(statusCell);
            row.appendChild(remarksCell);
            row.appendChild(actionCell);

            table.appendChild(row);
        });

        // UPDATE REVIEWER DASHBOARD STATISTICS
        document.getElementById("reviewTotal").textContent =
            documents.length;

        document.getElementById("reviewPending").textContent = pending;
        document.getElementById("reviewApproved").textContent = approved;
        document.getElementById("reviewRejected").textContent = rejected;

        document.getElementById("reviewCorrection").textContent = correction;

    } catch (error) {

        message.style.color = "red";
        message.textContent = "Unable to load documents.";

        console.error("Reviewer loading error:", error);
    }
}


// ===============================
// APPROVE DOCUMENT
// ===============================

async function approveDocument(id) {

    if (!confirm("Are you sure you want to approve this document?")) {
        return;
    }

    try {

        const response = await fetch(`/api/reviewer/approve/${id}`, {
            method: "PUT"
        });

        const result = await response.text();

        const message = document.getElementById("reviewMessage");

        message.style.color = response.ok ? "green" : "red";
        message.textContent = result;

        if (response.ok) {
            loadReviewerDocuments();
        }

    } catch (error) {
        console.error("Approval error:", error);
    }
}


// ===============================
// REJECT DOCUMENT
// ===============================

async function rejectDocument(id) {

    const remarks = prompt("Enter the reason for rejecting this document:");

    if (remarks === null) {
        return;
    }

    if (remarks.trim() === "") {
        alert("Please enter a rejection reason.");
        return;
    }

    try {

        const response = await fetch(
            `/api/reviewer/reject/${id}?remarks=${encodeURIComponent(remarks)}`,
            {
                method: "PUT"
            }
        );

        const result = await response.text();

        const message = document.getElementById("reviewMessage");

        message.style.color = response.ok ? "green" : "red";
        message.textContent = result;

        if (response.ok) {
            loadReviewerDocuments();
        }

    } catch (error) {
        console.error("Rejection error:", error);
    }
}


// ===============================
// REQUEST DOCUMENT CORRECTION
// ===============================

async function requestCorrection(id) {

    const remarks = prompt(
        "Enter the instructions for correcting this document:"
    );

    if (remarks === null) {
        return;
    }

    if (remarks.trim() === "") {
        alert("Please enter correction instructions.");
        return;
    }

    try {

        const response = await fetch(
            `/api/reviewer/correction/${id}?remarks=${encodeURIComponent(remarks)}`,
            {
                method: "PUT"
            }
        );

        const result = await response.text();

        const message = document.getElementById("reviewMessage");

        message.style.color = response.ok ? "green" : "red";
        message.textContent = result;

        if (response.ok) {
            loadReviewerDocuments();
        }

    } catch (error) {

        console.error("Correction request error:", error);

        const message = document.getElementById("reviewMessage");
        message.style.color = "red";
        message.textContent = "Unable to request correction.";
    }
}


// ===============================
// LOAD DOCUMENTS WHEN PAGE OPENS
// ===============================

document.addEventListener("DOMContentLoaded", function() {
    loadReviewerDocuments();
});
