console.log("congrats script is running");

const viewContactModal = document.getElementById("view-contact-modal");


function openContactModal() {
  if (!viewContactModal) return;
  if (!viewContactModal.open) {
    viewContactModal.showModal();
  }
}


function closeContactModal() {
  if (!viewContactModal) return;
  if (viewContactModal.open) {
    viewContactModal.close();
  }
}

if (viewContactModal) {
  viewContactModal.addEventListener("click", (event) => {
    if (event.target === viewContactModal) {
      closeContactModal();
    }
  });
}

const DEFAULT_AVATAR_URL = "/images/defaultProfileImage.webp";

function trimValue(value) {
  return typeof value === "string" ? value.trim() : "";
}

function safeHttpUrl(url) {
  const trimmed = trimValue(url);
  return /^https?:\/\//i.test(trimmed) ? trimmed : null;
}

function buildTelHref(phone) {
  const cleaned = String(phone ?? "").replace(/[^\d+]/g, "");
  return cleaned ? `tel:${cleaned}` : null;
}

function setDetailRow(key, value, href = null) {
  const row = document.getElementById(`cm-${key}-row`);
  const valueEl = document.getElementById(`cm-${key}-value`);
  if (!row || !valueEl) return;

  if (!value) {
    row.classList.add("hidden");
    valueEl.textContent = "";
    valueEl.removeAttribute("href");
    return;
  }

  row.classList.remove("hidden");
  valueEl.textContent = value;
  if (href) {
    valueEl.href = href;
  } else {
    valueEl.removeAttribute("href");
  }
}

function setLinkPill(elementId, url) {
  const linkEl = document.getElementById(elementId);
  if (!linkEl) return false;

  const validUrl = safeHttpUrl(url);
  linkEl.classList.toggle("hidden", !validUrl);
  linkEl.classList.toggle("inline-flex", Boolean(validUrl));

  if (validUrl) {
    linkEl.href = validUrl;
  } else {
    linkEl.removeAttribute("href");
  }
  return Boolean(validUrl);
}

function setFooterAction(elementId, href) {
  const actionEl = document.getElementById(elementId);
  if (!actionEl) return;

  actionEl.classList.toggle("hidden", !href);
  if (href) {
    actionEl.href = href;
  } else {
    actionEl.removeAttribute("href");
  }
}

function populateContactModal(contact) {
  const name = trimValue(contact.name);
  const email = trimValue(contact.email);
  const phone = trimValue(contact.phoneNumber);
  const address = trimValue(contact.address);
  const description = trimValue(contact.description);
  const picture = trimValue(contact.picture);

  const pictureEl = document.getElementById("cm-picture");
  if (pictureEl) {
    pictureEl.onerror = () => {
      pictureEl.onerror = null;
      pictureEl.src = DEFAULT_AVATAR_URL;
    };
    pictureEl.src = picture || DEFAULT_AVATAR_URL;
    pictureEl.alt = name;
  }

  const nameEl = document.getElementById("cm-name");
  if (nameEl) {
    nameEl.textContent = name;
  }

  const favoriteIcon = document.getElementById("cm-favorite-icon");
  if (favoriteIcon) {
    favoriteIcon.classList.toggle("hidden", !contact.favorite);
  }

  const emailHeaderEl = document.getElementById("cm-email-header");
  if (emailHeaderEl) {
    if (email) {
      emailHeaderEl.textContent = email;
      emailHeaderEl.href = `mailto:${email}`;
      emailHeaderEl.classList.remove("hidden");
    } else {
      emailHeaderEl.textContent = "";
      emailHeaderEl.removeAttribute("href");
      emailHeaderEl.classList.add("hidden");
    }
  }

  const telHref = phone ? buildTelHref(phone) : null;
  const mailHref = email ? `mailto:${email}` : null;

  setDetailRow("phone", phone, telHref);
  setDetailRow("email", email, mailHref);
  setDetailRow("address", address);
  setDetailRow("description", description);

  const hasWebsite = setLinkPill("cm-website-link", contact.websiteLink);
  const hasLinkedIn = setLinkPill("cm-linkedin-link", contact.linkedInLink);
  const linksRow = document.getElementById("cm-links-row");
  if (linksRow) {
    linksRow.classList.toggle("hidden", !(hasWebsite || hasLinkedIn));
  }

  setFooterAction("cm-call-btn", telHref);
  setFooterAction("cm-mail-btn", mailHref);
}

async function showContactModal(id) {
  if (!id) return;

  try {
    const response = await fetch(`/api/contacts/${encodeURIComponent(id)}`);
    if (!response.ok) {
      throw new Error(`Failed to fetch contact (${response.status})`);
    }

    const data = await response.json();
    populateContactModal(data);
    openContactModal();
  } catch (error) {
    console.error(error);
    alert("Could not load contact.");
  }
}
