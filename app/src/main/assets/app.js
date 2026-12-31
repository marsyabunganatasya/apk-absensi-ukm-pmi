(function () {
  "use strict";

  const statuses = {
    PENDING: { label: "Belum diisi", css: "pending" },
    PRESENT: { label: "Hadir", css: "present" },
    PERMISSION: { label: "Izin", css: "permission" },
    SICK: { label: "Sakit", css: "sick" },
    ABSENT: { label: "Alpa", css: "absent" }
  };
  const elements = {
    date: document.getElementById("date-label"),
    total: document.getElementById("member-total"),
    pending: document.getElementById("pending-note"),
    list: document.getElementById("member-list"),
    search: document.getElementById("search-input"),
    clearSearch: document.getElementById("clear-search"),
    backdrop: document.getElementById("modal-backdrop"),
    memberModal: document.getElementById("member-modal"),
    statusModal: document.getElementById("status-modal"),
    memberForm: document.getElementById("member-form"),
    formError: document.getElementById("form-error"),
    statusTitle: document.getElementById("status-title"),
    statusMember: document.getElementById("status-member"),
    statusOptions: document.getElementById("status-options"),
    toast: document.getElementById("toast")
  };
  let members = [];
  let selectedMemberId = null;
  let toastTimer;

  function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, function (character) {
      return {
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        "\"": "&quot;",
        "'": "&#39;"
      }[character];
    });
  }

  function initials(name) {
    return name.trim().split(/\s+/).slice(0, 2).map(function (part) {
      return part.charAt(0);
    }).join("").toUpperCase();
  }

  function showToast(message) {
    elements.toast.textContent = message;
    elements.toast.classList.add("visible");
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(function () {
      elements.toast.classList.remove("visible");
    }, 2600);
  }

  function readResponse(raw) {
    const response = JSON.parse(raw);
    if (!response.ok) {
      throw new Error(response.error || "Terjadi kesalahan.");
    }
    return response;
  }

  function reloadData() {
    const response = readResponse(window.PMI.getData());
    members = response.members;
    elements.date.textContent = response.dateLabel;
    render();
  }

  function renderStats() {
    const counts = { PENDING: 0, PRESENT: 0, PERMISSION: 0, SICK: 0, ABSENT: 0 };
    members.forEach(function (member) {
      counts[member.status] = (counts[member.status] || 0) + 1;
    });
    document.getElementById("count-present").textContent = counts.PRESENT;
    document.getElementById("count-permission").textContent = counts.PERMISSION;
    document.getElementById("count-sick").textContent = counts.SICK;
    document.getElementById("count-absent").textContent = counts.ABSENT;
    elements.total.textContent = members.length + " anggota";
    elements.pending.textContent = counts.PENDING + " anggota belum diisi statusnya";
  }

  function renderMembers() {
    const query = elements.search.value.trim().toLocaleLowerCase("id-ID");
    const filtered = members.filter(function (member) {
      return (member.name + " " + member.number + " " + member.division)
        .toLocaleLowerCase("id-ID").includes(query);
    });
    elements.clearSearch.hidden = elements.search.value.length === 0;

    if (filtered.length === 0) {
      const message = members.length === 0
        ? "Belum ada anggota. Tambahkan anggota untuk mulai mencatat absensi."
        : "Nama atau NIM/NPM tidak ditemukan. Coba kata kunci lain.";
      elements.list.innerHTML = '<div class="empty-state"><span class="empty-icon">◎</span>'
        + escapeHtml(message) + "</div>";
      return;
    }

    elements.list.innerHTML = filtered.map(function (member) {
      const status = statuses[member.status] || statuses.PENDING;
      return '<button class="member-card" type="button" data-member-id="' + member.id + '">'
        + '<span class="avatar">' + escapeHtml(initials(member.name)) + "</span>"
        + '<span class="member-info"><span class="member-name">' + escapeHtml(member.name) + "</span>"
        + '<span class="member-meta">' + escapeHtml(member.number) + " &middot; "
        + escapeHtml(member.division) + "</span></span>"
        + '<span class="status-pill status-' + status.css + '">' + escapeHtml(status.label) + "</span>"
        + "</button>";
    }).join("");

    Array.prototype.forEach.call(elements.list.querySelectorAll(".member-card"), function (card) {
      card.addEventListener("click", function () {
        openStatusDialog(card.getAttribute("data-member-id"));
      });
    });
  }

  function render() {
    renderStats();
    renderMembers();
  }

  function openModal(modal) {
    elements.backdrop.hidden = false;
    elements.memberModal.hidden = modal !== elements.memberModal;
    elements.statusModal.hidden = modal !== elements.statusModal;
  }

  function closeModal() {
    elements.backdrop.hidden = true;
    elements.memberModal.hidden = true;
    elements.statusModal.hidden = true;
    selectedMemberId = null;
  }

  function openStatusDialog(memberId) {
    const member = members.find(function (item) {
      return String(item.id) === String(memberId);
    });
    if (!member) {
      showToast("Data anggota tidak ditemukan. Muat ulang aplikasi.");
      return;
    }
    selectedMemberId = member.id;
    elements.statusTitle.textContent = "Pilih status";
    elements.statusMember.textContent = member.name + " · " + member.number;
    elements.statusOptions.innerHTML = Object.keys(statuses).map(function (key) {
      const status = statuses[key];
      const selected = member.status === key;
      return '<button type="button" class="status-option' + (selected ? " selected" : "")
        + '" data-status="' + key + '"><span>' + escapeHtml(status.label) + "</span>"
        + (selected ? "<small>Dipilih</small>" : "") + "</button>";
    }).join("");

    Array.prototype.forEach.call(elements.statusOptions.querySelectorAll(".status-option"),
      function (button) {
        button.addEventListener("click", function () {
          saveStatus(button.getAttribute("data-status"));
        });
      });
    openModal(elements.statusModal);
  }

  function saveStatus(status) {
    try {
      readResponse(window.PMI.setAttendance(String(selectedMemberId), status));
      closeModal();
      reloadData();
      showToast("Status absensi berhasil diperbarui.");
    } catch (error) {
      showToast(error.message);
    }
  }

  document.getElementById("add-button").addEventListener("click", function () {
    elements.formError.textContent = "";
    elements.memberForm.reset();
    openModal(elements.memberModal);
  });

  document.getElementById("share-button").addEventListener("click", function () {
    if (members.length === 0) {
      showToast("Tambahkan anggota sebelum membagikan rekap.");
      return;
    }
    let report = "Rekap Absensi UKM PMI\n" + elements.date.textContent + "\n\n";
    members.forEach(function (member) {
      const status = statuses[member.status] || statuses.PENDING;
      report += member.name + " (" + member.number + "): " + status.label + "\n";
    });
    report += "\nDibuat dengan PMI Hadir (data lokal).";
    window.PMI.shareReport(report);
  });

  elements.memberForm.addEventListener("submit", function (event) {
    event.preventDefault();
    const formData = new FormData(elements.memberForm);
    try {
      readResponse(window.PMI.addMember(
        formData.get("name"),
        formData.get("number"),
        formData.get("division")
      ));
      closeModal();
      reloadData();
      showToast("Anggota berhasil ditambahkan.");
    } catch (error) {
      elements.formError.textContent = error.message;
    }
  });

  elements.search.addEventListener("input", renderMembers);
  elements.clearSearch.addEventListener("click", function () {
    elements.search.value = "";
    renderMembers();
    elements.search.focus();
  });

  Array.prototype.forEach.call(document.querySelectorAll("[data-close]"), function (button) {
    button.addEventListener("click", closeModal);
  });
  elements.backdrop.addEventListener("click", function (event) {
    if (event.target === elements.backdrop) {
      closeModal();
    }
  });
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && !elements.backdrop.hidden) {
      closeModal();
    }
  });

  try {
    reloadData();
  } catch (error) {
    elements.pending.textContent = "Data absensi gagal dimuat.";
    elements.list.innerHTML = '<div class="empty-state">' + escapeHtml(error.message) + "</div>";
    showToast(error.message);
  }
}());
